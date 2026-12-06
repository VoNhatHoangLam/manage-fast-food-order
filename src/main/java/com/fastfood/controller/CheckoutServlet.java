package com.fastfood.controller;

import com.fastfood.model.PaymentMethod;
import com.fastfood.service.CatalogService;
import com.fastfood.service.CheckoutService;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;

@WebServlet({"/checkout", "/checkout/confirm-price", "/checkout/qr", "/checkout/qr/confirm", "/checkout/confirmation"})
public final class CheckoutServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        switch (request.getServletPath()) {
            case "/checkout", "/checkout/qr", "/checkout/confirmation" -> handle(request, response);
            default -> methodNotAllowed(response, "POST");
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        switch (request.getServletPath()) {
            case "/checkout", "/checkout/confirm-price", "/checkout/qr/confirm" -> handle(request, response);
            default -> methodNotAllowed(response, "GET, HEAD");
        }
    }

    private void handle(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        var checkout = (CheckoutService) getServletContext().getAttribute(CheckoutService.class.getName());
        var catalog = (CatalogService) getServletContext().getAttribute(CatalogService.class.getName());
        if (checkout == null || catalog == null) {
            response.sendError(HttpServletResponse.SC_SERVICE_UNAVAILABLE);
            return;
        }
        var session = request.getSession(false);
        long customerId = (Long) session.getAttribute("userId");
        String path = request.getServletPath();
        String view = "checkout.jsp";
        try {
            if (path.equals("/checkout/confirmation")) {
                var receipt = checkout.receipt(customerId, request.getParameter("code"));
                if (receipt.isEmpty()) {
                    response.sendError(HttpServletResponse.SC_NOT_FOUND);
                    return;
                }
                request.setAttribute("receipt", receipt.get());
                view = "order-confirmation.jsp";
            } else {
                var cart = CartServlet.sessionCart(session);
                if (path.equals("/checkout/qr/confirm") || path.equals("/checkout") && request.getMethod().equals("POST")) {
                    var method = path.equals("/checkout/qr/confirm") ? PaymentMethod.MOCK_QR : PaymentMethod.CASH;
                    var receipt = checkout.place(customerId, request.getParameter("checkoutToken"), cart, method);
                    if (receipt.isPresent()) {
                        response.sendRedirect(request.getContextPath() + "/checkout/confirmation?code=" + receipt.get().code());
                        return;
                    }
                    response.setStatus(HttpServletResponse.SC_CONFLICT);
                    request.setAttribute("error", "Không thể đặt đơn với giỏ hàng vừa gửi. Hãy kiểm tra lại giỏ và giá hiện tại.");
                }
                synchronized (cart) {
                    var products = catalog.availableProducts(cart.productIds());
                    if (path.equals("/checkout/confirm-price")) {
                        if (cart.confirm(request.getParameter("quoteToken"), products)) {
                            response.sendRedirect(request.getContextPath() + "/checkout");
                            return;
                        }
                        response.setStatus(HttpServletResponse.SC_CONFLICT);
                        request.setAttribute("error", "Giỏ hàng hoặc giá đã thay đổi. Hãy kiểm tra lại.");
                    }
                    var review = cart.review(products);
                    request.setAttribute("review", review);
                    if (review.isReady()) {
                        request.setAttribute("checkoutToken", cart.checkoutToken());
                        if (path.equals("/checkout/qr")) {
                            view = "checkout-qr.jsp";
                        }
                    }
                }
            }
        } catch (SecurityException exception) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        } catch (SQLException exception) {
            log("Checkout database operation failed. SQLState=" + exception.getSQLState());
            response.sendError(HttpServletResponse.SC_SERVICE_UNAVAILABLE);
            return;
        }
        request.getRequestDispatcher("/WEB-INF/views/" + view).forward(request, response);
    }

    private static void methodNotAllowed(HttpServletResponse response, String allowed) throws IOException {
        response.setHeader("Allow", allowed);
        response.sendError(HttpServletResponse.SC_METHOD_NOT_ALLOWED);
    }
}
