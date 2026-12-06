package com.fastfood.filter;

import com.fastfood.model.Role;
import com.fastfood.service.AuthService;

import javax.servlet.Filter;
import javax.servlet.FilterChain;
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
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        var http = (HttpServletRequest) request;
        var output = (HttpServletResponse) response;
        String path = http.getServletPath();
        var session = http.getSession(false);
        Long userId = session == null ? null : (Long) session.getAttribute("userId");
        boolean read = http.getMethod().equals("GET") || http.getMethod().equals("HEAD");
        Role required = requiredRole(path);
        boolean protectedRoute = required != null || path.equals("/logout");

        if (protectedRoute || userId != null && (path.isEmpty() || path.equals("/login")
                || path.equals("/register") || path.equals("/menu") || path.equals("/products/detail"))) {
            output.setHeader("Cache-Control", "no-store");
            if (userId != null) {
                var auth = (AuthService) http.getServletContext().getAttribute(AuthService.class.getName());
                Role role;
                try {
                    role = auth == null ? null : auth.activeRole(userId).orElse(null);
                } catch (SQLException exception) {
                    http.getServletContext().log("Could not verify account status. SQLState=" + exception.getSQLState());
                    output.sendError(HttpServletResponse.SC_SERVICE_UNAVAILABLE);
                    return;
                }
                if (role == null) {
                    session.invalidate();
                    session = null;
                    userId = null;
                } else if (required != null && role != required) {
                    output.sendError(HttpServletResponse.SC_FORBIDDEN);
                    return;
                } else {
                    request.setAttribute("currentRole", role);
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
        if (under(path, "/account") || under(path, "/cart") || under(path, "/checkout") || under(path, "/orders")) {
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
