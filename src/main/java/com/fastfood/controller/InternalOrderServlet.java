package com.fastfood.controller;

import com.fastfood.model.Role;
import com.fastfood.service.OrderService;
import com.fastfood.service.OrderService.Preparation;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.util.Locale;

@WebServlet({"/staff/orders", "/staff/orders/detail", "/staff/orders/start", "/staff/orders/ready",
        "/staff/orders/complete", "/staff/orders/cancel",
        "/admin/orders", "/admin/orders/detail", "/admin/orders/start", "/admin/orders/ready",
        "/admin/orders/complete", "/admin/orders/cancel"})
public final class InternalOrderServlet extends HttpServlet {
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
        boolean staff = request.getAttribute("currentRole") == Role.STAFF;
        String root = staff ? "/staff/orders" : "/admin/orders";
        String action = request.getServletPath().substring(root.length());
        boolean write = !action.isEmpty() && !action.equals("/detail");
        if (submit != write) {
            response.setHeader("Allow", write ? "POST" : "GET, HEAD");
            response.sendError(HttpServletResponse.SC_METHOD_NOT_ALLOWED);
            return;
        }
        var orders = (OrderService) getServletContext().getAttribute(OrderService.class.getName());
        if (orders == null) {
            response.sendError(HttpServletResponse.SC_SERVICE_UNAVAILABLE);
            return;
        }
        request.setAttribute("staffWorkspace", staff);
        request.setAttribute("listPath", root);
        try {
            if (action.isEmpty()) {
                showList(request, response, orders);
                return;
            }
            long id = parseId(request.getParameter("id"));
            if (id <= 0) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND);
                return;
            }
            if (submit) {
                long actorId = (Long) request.getSession(false).getAttribute("userId");
                String error = "Trạng thái hiện tại không cho phép thao tác này.";
                int status = HttpServletResponse.SC_CONFLICT;
                boolean changed;
                switch (action) {
                    case "/cancel" -> {
                        var result = orders.cancelInternal(actorId, id, request.getParameter("reason"));
                        changed = result == OrderService.Cancellation.CANCELLED;
                        if (result == OrderService.Cancellation.INVALID_REASON) {
                            status = HttpServletResponse.SC_BAD_REQUEST;
                            error = "Nhập lý do hủy từ 1 đến " + OrderService.MAX_CANCEL_REASON + " ký tự.";
                        }
                    }
                    case "/complete" -> {
                        changed = orders.complete(actorId, id);
                        error = "Chỉ có thể bàn giao đơn sẵn sàng nhận khi đã thanh toán đủ.";
                    }
                    case "/start" -> changed = orders.prepare(actorId, id, Preparation.START);
                    case "/ready" -> changed = orders.prepare(actorId, id, Preparation.READY);
                    default -> throw new IllegalStateException("Unknown order action: " + action);
                }
                if (changed) {
                    response.sendRedirect(request.getContextPath() + root + "/detail?id=" + id);
                    return;
                }
                response.setStatus(status);
                request.setAttribute("error", error);
            }
            var detail = orders.internalDetail(id);
            if (detail.isEmpty()) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND);
                return;
            }
            request.setAttribute("order", detail.get());
            request.setAttribute("maxCancelReason", OrderService.MAX_CANCEL_REASON);
            request.getRequestDispatcher("/WEB-INF/views/internal-order-detail.jsp").forward(request, response);
        } catch (SecurityException exception) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
        } catch (SQLException exception) {
            log("Internal order database operation failed. SQLState=" + exception.getSQLState());
            response.sendError(HttpServletResponse.SC_SERVICE_UNAVAILABLE);
        }
    }

    private static void showList(HttpServletRequest request, HttpServletResponse response, OrderService orders)
            throws SQLException, ServletException, IOException {
        String code = request.getParameter("q");
        code = code == null ? "" : code.strip().toUpperCase(Locale.ROOT);
        String status = request.getParameter("status");
        status = status == null ? "" : status;
        int page;
        try {
            page = Math.max(1, Integer.parseInt(request.getParameter("page")));
        } catch (NumberFormatException exception) {
            page = 1;
        }
        var results = orders.listInternal(code, status, page);
        int size = OrderService.INTERNAL_PAGE_SIZE;
        request.setAttribute("orders", results.subList(0, Math.min(size, results.size())));
        request.setAttribute("hasNext", results.size() > size && page < Integer.MAX_VALUE);
        request.setAttribute("pageNumber", page);
        request.setAttribute("code", code);
        request.setAttribute("selectedStatus", status);
        request.getRequestDispatcher("/WEB-INF/views/internal-orders.jsp").forward(request, response);
    }

    private static long parseId(String input) {
        try {
            return Long.parseLong(input);
        } catch (NumberFormatException exception) {
            return 0;
        }
    }
}
