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
        "/admin/orders", "/admin/orders/detail", "/admin/orders/start", "/admin/orders/ready"})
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
        Preparation step = switch (action) {
            case "/start" -> Preparation.START;
            case "/ready" -> Preparation.READY;
            default -> null;
        };
        if (submit != (step != null)) {
            response.setHeader("Allow", step == null ? "GET, HEAD" : "POST");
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
                if (orders.prepare(actorId, id, step)) {
                    response.sendRedirect(request.getContextPath() + root + "/detail?id=" + id);
                    return;
                }
            }
            var detail = orders.internalDetail(id);
            if (detail.isEmpty()) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND);
                return;
            }
            if (submit) {
                response.setStatus(HttpServletResponse.SC_CONFLICT);
                request.setAttribute("error", "Trạng thái hiện tại không cho phép thao tác này.");
            }
            request.setAttribute("order", detail.get());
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
