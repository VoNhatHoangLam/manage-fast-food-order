package com.fastfood.controller;

import com.fastfood.model.Role;
import com.fastfood.service.AuthService;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.util.UUID;

@WebServlet({"/login", "/register", "/logout", "/account", "/staff", "/admin"})
public final class AuthServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setHeader("Cache-Control", "no-store");
        String path = request.getServletPath();
        if (path.equals("/logout")) {
            response.setHeader("Allow", "POST");
            response.sendError(HttpServletResponse.SC_METHOD_NOT_ALLOWED);
        } else if (path.equals("/login") || path.equals("/register")) {
            var role = (Role) request.getAttribute("currentRole");
            if (role == null) {
                showForm(request, response);
            } else {
                response.sendRedirect(request.getContextPath() + role.homePath());
            }
        } else if (path.equals("/admin")) {
            request.getRequestDispatcher("/WEB-INF/views/admin-home.jsp").forward(request, response);
        } else if (path.equals("/staff")) {
            response.sendRedirect(request.getContextPath() + "/staff/orders");
        } else {
            request.getRequestDispatcher("/WEB-INF/views/account.jsp").forward(request, response);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setHeader("Cache-Control", "no-store");
        String path = request.getServletPath();
        if (path.equals("/logout")) {
            request.getSession(false).invalidate();
            response.sendRedirect(request.getContextPath() + "/");
            return;
        }
        if (!path.equals("/login") && !path.equals("/register")) {
            response.setHeader("Allow", "GET, HEAD");
            response.sendError(HttpServletResponse.SC_METHOD_NOT_ALLOWED);
            return;
        }
        var role = (Role) request.getAttribute("currentRole");
        if (role != null) {
            response.sendRedirect(request.getContextPath() + role.homePath());
            return;
        }
        var auth = (AuthService) getServletContext().getAttribute(AuthService.class.getName());
        if (auth == null) {
            response.sendError(HttpServletResponse.SC_SERVICE_UNAVAILABLE);
            return;
        }

        String username = request.getParameter("username");
        String password = request.getParameter("password");
        try {
            if (path.equals("/register")) {
                var result = auth.register(username, password, request.getParameter("confirmation"),
                        request.getParameter("fullName"), request.getParameter("phone"));
                if (result == AuthService.Registration.CREATED) {
                    response.sendRedirect(request.getContextPath() + "/login?registered=1");
                    return;
                }
                response.setStatus(result == AuthService.Registration.DUPLICATE
                        ? HttpServletResponse.SC_CONFLICT : HttpServletResponse.SC_BAD_REQUEST);
                request.setAttribute("error", result == AuthService.Registration.DUPLICATE
                        ? "Tên đăng nhập đã được dùng." : "Kiểm tra thông tin đăng ký và mật khẩu xác nhận.");
            } else {
                var identity = auth.login(username, password);
                if (identity.isPresent()) {
                    var account = identity.get();
                    request.getSession().invalidate();
                    var session = request.getSession(true);
                    session.setAttribute("userId", account.id());
                    session.setAttribute("authVersion", account.version());
                    session.setAttribute("csrfToken", UUID.randomUUID().toString());
                    response.sendRedirect(request.getContextPath() + (account.mustChangePassword()
                            ? "/account/password" : account.role().homePath()));
                    return;
                }
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                request.setAttribute("error", "Thông tin đăng nhập không hợp lệ hoặc tài khoản đã bị khóa.");
            }
            showForm(request, response);
        } catch (SQLException exception) {
            log("Authentication database operation failed. SQLState=" + exception.getSQLState());
            response.sendError(HttpServletResponse.SC_SERVICE_UNAVAILABLE);
        }
    }

    private void showForm(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        var session = request.getSession();
        var token = (String) session.getAttribute("csrfToken");
        if (token == null) {
            token = UUID.randomUUID().toString();
            session.setAttribute("csrfToken", token);
        }
        request.setAttribute("csrfToken", token);
        request.setAttribute("registration", request.getServletPath().equals("/register"));
        request.getRequestDispatcher("/WEB-INF/views/auth.jsp").forward(request, response);
    }
}
