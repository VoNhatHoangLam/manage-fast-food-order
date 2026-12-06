package com.fastfood.controller;

import com.fastfood.service.OrderService;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;

@WebServlet({"/orders", "/orders/detail", "/orders/cancel"})
public final class OrderServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        if (request.getServletPath().equals("/orders/cancel")) {
            methodNotAllowed(response, "POST");
            return;
        }
        handle(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        if (!request.getServletPath().equals("/orders/cancel")) {
            methodNotAllowed(response, "GET, HEAD");
            return;
        }
        handle(request, response);
    }

    private void handle(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        var orders = (OrderService) getServletContext().getAttribute(OrderService.class.getName());
        if (orders == null) {
            response.sendError(HttpServletResponse.SC_SERVICE_UNAVAILABLE);
            return;
        }
        long customerId = (Long) request.getSession(false).getAttribute("userId");
        String path = request.getServletPath();
        try {
            if (path.equals("/orders")) {
                request.setAttribute("orders", orders.list(customerId));
                request.getRequestDispatcher("/WEB-INF/views/orders.jsp").forward(request, response);
                return;
            }
            long id = orderId(request.getParameter("id"));
            if (id <= 0) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND);
                return;
            }
            if (path.equals("/orders/cancel")) {
                switch (orders.cancel(customerId, id, request.getParameter("reason"))) {
                    case CANCELLED -> {
                        response.sendRedirect(request.getContextPath() + "/orders/detail?id=" + id);
                        return;
                    }
                    case NOT_FOUND -> {
                        response.sendError(HttpServletResponse.SC_NOT_FOUND);
                        return;
                    }
                    case CONFLICT -> {
                        response.setStatus(HttpServletResponse.SC_CONFLICT);
                        request.setAttribute("error", "Chỉ có thể hủy đơn khi đơn đang ở trạng thái Đã đặt.");
                    }
                    case INVALID_REASON -> {
                        response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                        request.setAttribute("error", "Lý do hủy tối đa " + OrderService.MAX_CANCEL_REASON + " ký tự.");
                    }
                }
            }
            var detail = orders.detail(customerId, id);
            if (detail.isEmpty()) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND);
                return;
            }
            request.setAttribute("order", detail.get());
            request.setAttribute("maxCancelReason", OrderService.MAX_CANCEL_REASON);
            request.getRequestDispatcher("/WEB-INF/views/order-detail.jsp").forward(request, response);
        } catch (SecurityException exception) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
        } catch (SQLException exception) {
            log("Order database operation failed. SQLState=" + exception.getSQLState());
            response.sendError(HttpServletResponse.SC_SERVICE_UNAVAILABLE);
        }
    }

    private static long orderId(String input) {
        try {
            return Long.parseLong(input);
        } catch (NumberFormatException exception) {
            return 0;
        }
    }

    private static void methodNotAllowed(HttpServletResponse response, String allowed) throws IOException {
        response.setHeader("Allow", allowed);
        response.sendError(HttpServletResponse.SC_METHOD_NOT_ALLOWED);
    }
}
