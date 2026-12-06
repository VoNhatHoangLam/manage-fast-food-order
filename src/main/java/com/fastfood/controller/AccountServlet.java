package com.fastfood.controller;

import com.fastfood.dao.UserDao.SessionAccount;
import com.fastfood.service.AuthService;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;

@WebServlet({"/account/profile", "/account/password"})
public final class AccountServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        handle(request, response, false);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        handle(request, response, true);
    }

    private void handle(HttpServletRequest request, HttpServletResponse response, boolean submit)
            throws ServletException, IOException {
        var auth = (AuthService) getServletContext().getAttribute(AuthService.class.getName());
        var actor = (SessionAccount) request.getAttribute("currentAccount");
        boolean password = request.getServletPath().equals("/account/password");
        request.setAttribute("passwordPage", password);
        request.setAttribute("mustChangePassword", actor.mustChangePassword());
        try {
            if (submit && password) {
                if (auth.changePassword(actor, request.getParameter("currentPassword"),
                        request.getParameter("password"), request.getParameter("confirmation"))) {
                    request.getSession(false).invalidate();
                    response.sendRedirect(request.getContextPath() + "/login?passwordChanged=1");
                    return;
                }
                response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                request.setAttribute("error", "Kiểm tra mật khẩu hiện tại và xác nhận một mật khẩu mới hợp lệ, khác mật khẩu hiện tại.");
            } else if (submit) {
                if (auth.updateProfile(actor, request.getParameter("fullName"), request.getParameter("phone"))) {
                    response.sendRedirect(request.getContextPath() + "/account/profile?saved=1");
                    return;
                }
                response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                request.setAttribute("error", "Nhập họ tên hợp lệ và số điện thoại từ 9 đến 15 chữ số.");
            }
            if (!password) {
                request.setAttribute("profile", auth.profile(actor));
            }
            request.getRequestDispatcher("/WEB-INF/views/account-profile.jsp").forward(request, response);
        } catch (SecurityException exception) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
        } catch (SQLException exception) {
            log("Account operation failed. SQLState=" + exception.getSQLState());
            response.sendError(HttpServletResponse.SC_SERVICE_UNAVAILABLE);
        }
    }
}
