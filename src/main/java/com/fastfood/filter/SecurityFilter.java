package com.fastfood.filter;

import com.fastfood.model.Role;
import com.fastfood.dao.UserDao.SessionAccount;
import com.fastfood.service.AuthService;

import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.FilterConfig;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.annotation.WebFilter;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.sql.SQLException;

@WebFilter("/*")
public final class SecurityFilter implements Filter {
    @Override
    public void init(FilterConfig config) {
    }

    @Override
    public void destroy() {
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        request.setCharacterEncoding(StandardCharsets.UTF_8.name());
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        var http = (HttpServletRequest) request;
        var output = (HttpServletResponse) response;
        String path = http.getServletPath();
        var session = http.getSession(false);
        Long userId = session == null ? null : (Long) session.getAttribute("userId");
        boolean read = http.getMethod().equals("GET") || http.getMethod().equals("HEAD");
        boolean passwordRoute = path.equals("/account/password");
        boolean ownAccount = passwordRoute || path.equals("/account/profile");
        Role required = requiredRole(path);
        boolean protectedRoute = required != null || ownAccount || path.equals("/logout");

        if (protectedRoute || userId != null && (path.isEmpty() || path.equals("/login")
                || path.equals("/register") || path.equals("/menu") || path.equals("/products/detail"))) {
            output.setHeader("Cache-Control", "no-store");
            if (userId != null) {
                var auth = (AuthService) http.getServletContext().getAttribute(AuthService.class.getName());
                SessionAccount account;
                try {
                    account = auth == null ? null : auth.activeAccount(userId).orElse(null);
                } catch (SQLException exception) {
                    http.getServletContext().log("Could not verify account status. SQLState=" + exception.getSQLState());
                    output.sendError(HttpServletResponse.SC_SERVICE_UNAVAILABLE);
                    return;
                }
                if (account == null || !Long.valueOf(account.version()).equals(session.getAttribute("authVersion"))) {
                    session.invalidate();
                    session = null;
                    userId = null;
                } else if (account.mustChangePassword() && !passwordRoute && !path.equals("/logout")) {
                    if (read) {
                        output.sendRedirect(http.getContextPath() + "/account/password");
                    } else {
                        output.sendError(HttpServletResponse.SC_FORBIDDEN);
                    }
                    return;
                } else if (required != null && account.role() != required) {
                    output.sendError(HttpServletResponse.SC_FORBIDDEN);
                    return;
                } else {
                    request.setAttribute("currentRole", account.role());
                    request.setAttribute("currentAccount", account);
                }
            }
            if (protectedRoute && userId == null) {
                if (read) {
                    output.sendRedirect(http.getContextPath() + "/login");
                } else {
                    output.sendError(HttpServletResponse.SC_FORBIDDEN);
                }
                return;
            }
        }

        String token = session == null ? null : (String) session.getAttribute("csrfToken");
        if (!read) {
            String supplied;
            try {
                supplied = http.getParameter("csrfToken");
            } catch (IllegalStateException exception) {
                output.sendError(HttpServletResponse.SC_REQUEST_ENTITY_TOO_LARGE);
                return;
            }
            if (!matchesToken(token, supplied)) {
                output.sendError(HttpServletResponse.SC_FORBIDDEN);
                return;
            }
        }
        request.setAttribute("csrfToken", token);
        chain.doFilter(request, response);
    }

    private static Role requiredRole(String path) {
        if (under(path, "/staff")) {
            return Role.STAFF;
        }
        if (under(path, "/admin")) {
            return Role.ADMIN;
        }
        if (path.equals("/account") || under(path, "/cart") || under(path, "/checkout") || under(path, "/orders")) {
            return Role.CUSTOMER;
        }
        return null;
    }

    private static boolean under(String path, String root) {
        return path.equals(root) || path.startsWith(root + "/");
    }

    private static boolean matchesToken(String expected, String supplied) {
        return expected != null && supplied != null && supplied.length() == expected.length()
                && MessageDigest.isEqual(expected.getBytes(StandardCharsets.UTF_8),
                        supplied.getBytes(StandardCharsets.UTF_8));
    }
}
