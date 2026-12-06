package com.fastfood.controller;

import com.fastfood.dao.UserDao.SessionAccount;
import com.fastfood.service.AuthService;
import com.fastfood.service.OrderService;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;

@WebServlet({"/admin/customers", "/admin/customers/detail", "/admin/employees", "/admin/employees/detail"})
public final class AdminAccountServlet extends HttpServlet {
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
        String path = request.getServletPath();
        boolean employees = path.startsWith("/admin/employees");
        boolean detail = path.endsWith("/detail");
        String root = employees ? "/admin/employees" : "/admin/customers";
        request.setAttribute("employees", employees);
        request.setAttribute("listPath", root);
        request.setAttribute("actorId", actor.id());
        try {
            if (detail) {
                showDetail(request, response, auth, actor, root, employees, submit);
            } else if (submit && !employees) {
                response.setHeader("Allow", "GET, HEAD");
                response.sendError(HttpServletResponse.SC_METHOD_NOT_ALLOWED);
            } else {
                if (submit) {
                    var result = auth.createEmployee(actor, request.getParameter("username"),
                            request.getParameter("password"), request.getParameter("confirmation"),
                            request.getParameter("fullName"), request.getParameter("phone"));
                    if (result == AuthService.Registration.CREATED) {
                        response.sendRedirect(request.getContextPath() + root + "?saved=1");
                        return;
                    }
                    boolean duplicate = result == AuthService.Registration.DUPLICATE;
                    response.setStatus(duplicate ? HttpServletResponse.SC_CONFLICT : HttpServletResponse.SC_BAD_REQUEST);
                    request.setAttribute("error", duplicate
                            ? "Tên đăng nhập đã được dùng." : "Kiểm tra thông tin nhân viên và mật khẩu xác nhận.");
                }
                showList(request, response, auth, employees);
            }
        } catch (SecurityException exception) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
        } catch (SQLException exception) {
            log("Admin account operation failed. SQLState=" + exception.getSQLState());
            response.sendError(HttpServletResponse.SC_SERVICE_UNAVAILABLE);
        }
    }

    private void showDetail(HttpServletRequest request, HttpServletResponse response, AuthService auth,
                            SessionAccount actor, String root, boolean employees, boolean submit)
            throws SQLException, ServletException, IOException {
        long id;
        try {
            id = Long.parseLong(request.getParameter("id"));
        } catch (NumberFormatException exception) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        if (submit) {
            AuthService.Action action;
            try {
                String input = request.getParameter("action");
                action = AuthService.Action.valueOf(input == null ? "" : input);
            } catch (IllegalArgumentException exception) {
                response.sendError(HttpServletResponse.SC_BAD_REQUEST);
                return;
            }
            var result = auth.manageAccount(actor, employees, id, action, request.getParameter("fullName"),
                    request.getParameter("phone"), request.getParameter("password"), request.getParameter("confirmation"));
            switch (result) {
                case UPDATED -> {
                    response.sendRedirect(request.getContextPath() + root + "/detail?id=" + id + "&saved=1");
                    return;
                }
                case NOT_FOUND -> {
                    response.sendError(HttpServletResponse.SC_NOT_FOUND);
                    return;
                }
                case INVALID -> {
                    response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                    request.setAttribute("error", action == AuthService.Action.RESET
                            ? "Nhập và xác nhận mật khẩu tạm hợp lệ, khác mật khẩu hiện tại."
                            : "Nhập họ tên hợp lệ và số điện thoại từ 9 đến 15 chữ số.");
                }
                case PROTECTED -> {
                    response.setStatus(HttpServletResponse.SC_CONFLICT);
                    request.setAttribute("error", "Không thể tự khóa, tự hạ quyền hoặc loại bỏ Admin hoạt động cuối cùng.");
                }
            }
        }
        var account = auth.managedAccount(employees, id);
        if (account.isEmpty()) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        request.setAttribute("managed", account.get());
        if (!employees) {
            var orders = (OrderService) getServletContext().getAttribute(OrderService.class.getName());
            if (orders == null) {
                response.sendError(HttpServletResponse.SC_SERVICE_UNAVAILABLE);
                return;
            }
            request.setAttribute("orders", orders.list(id));
        }
        request.getRequestDispatcher("/WEB-INF/views/admin-account-detail.jsp").forward(request, response);
    }

    private static void showList(HttpServletRequest request, HttpServletResponse response, AuthService auth,
                                 boolean employees) throws SQLException, ServletException, IOException {
        String query = request.getParameter("q");
        query = query == null ? "" : query.strip();
        if (query.length() > 100) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST);
            return;
        }
        int page;
        try {
            page = Math.max(1, Integer.parseInt(request.getParameter("page")));
        } catch (NumberFormatException exception) {
            page = 1;
        }
        var matches = auth.searchAccounts(employees, query, page);
        int size = AuthService.ACCOUNT_PAGE_SIZE;
        request.setAttribute("accounts", matches.subList(0, Math.min(size, matches.size())));
        request.setAttribute("hasNext", matches.size() > size && page < Integer.MAX_VALUE);
        request.setAttribute("pageNumber", page);
        request.setAttribute("query", query);
        request.getRequestDispatcher("/WEB-INF/views/admin-accounts.jsp").forward(request, response);
    }
}
