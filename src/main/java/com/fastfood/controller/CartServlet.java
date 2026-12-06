package com.fastfood.controller;

import com.fastfood.service.Cart;
import com.fastfood.service.CatalogService;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;

@WebServlet({"/cart", "/cart/add", "/cart/update", "/cart/remove", "/checkout", "/checkout/confirm-price"})
public final class CartServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String path = request.getServletPath();
        if (path.equals("/cart") || path.equals("/checkout")) {
            handle(request, response, path);
        } else {
            response.setHeader("Allow", "POST");
            response.sendError(HttpServletResponse.SC_METHOD_NOT_ALLOWED);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String path = request.getServletPath();
        if (path.equals("/cart") || path.equals("/checkout")) {
            response.setHeader("Allow", "GET, HEAD");
            response.sendError(HttpServletResponse.SC_METHOD_NOT_ALLOWED);
        } else {
            handle(request, response, path);
        }
    }

    private void handle(HttpServletRequest request, HttpServletResponse response, String path)
            throws ServletException, IOException {
        var session = request.getSession(false);
        Cart cart;
        synchronized (session) {
            cart = (Cart) session.getAttribute(Cart.class.getName());
            if (cart == null) {
                cart = new Cart();
                session.setAttribute(Cart.class.getName(), cart);
            }
        }
        var catalog = (CatalogService) getServletContext().getAttribute(CatalogService.class.getName());
        boolean checkout = path.startsWith("/checkout");
        if (catalog == null && !path.equals("/cart") && !path.equals("/cart/remove")) {
            response.sendError(HttpServletResponse.SC_SERVICE_UNAVAILABLE);
            return;
        }

        try {
            // Keep catalog reads and cart changes in order across concurrent requests from the same session.
            synchronized (cart) {
                if (checkout) {
                    var ids = cart.lines().stream().map(Cart.Line::productId).distinct().toList();
                    var products = catalog.availableProducts(ids);
                    if (path.equals("/checkout/confirm-price")) {
                        if (cart.confirm(request.getParameter("quoteToken"), products)) {
                            response.sendRedirect(request.getContextPath() + "/checkout");
                            return;
                        }
                        response.setStatus(HttpServletResponse.SC_CONFLICT);
                        request.setAttribute("error", "Giỏ hàng hoặc giá đã thay đổi. Hãy kiểm tra lại.");
                    }
                    request.setAttribute("review", cart.review(products));
                } else {
                    if (!path.equals("/cart")) {
                        try {
                            if (changeCart(request, cart, catalog, path)) {
                                response.sendRedirect(request.getContextPath() + "/cart");
                                return;
                            }
                            response.setStatus(HttpServletResponse.SC_CONFLICT);
                            request.setAttribute("error", "Món này hiện không bán. Vui lòng chọn món khác hoặc xóa dòng khỏi giỏ.");
                        } catch (IllegalArgumentException exception) {
                            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                            request.setAttribute("error", exception.getMessage());
                        }
                    }
                    request.setAttribute("lines", cart.lines());
                    request.setAttribute("total", cart.total());
                    request.setAttribute("maxQuantity", Cart.MAX_QUANTITY);
                    request.setAttribute("maxNoteLength", Cart.MAX_NOTE_LENGTH);
                }
            }
        } catch (SQLException exception) {
            log("Cart catalog lookup failed. SQLState=" + exception.getSQLState());
            response.sendError(HttpServletResponse.SC_SERVICE_UNAVAILABLE);
            return;
        }
        request.getRequestDispatcher(checkout ? "/WEB-INF/views/checkout.jsp" : "/WEB-INF/views/cart.jsp")
                .forward(request, response);
    }

    private static boolean changeCart(HttpServletRequest request, Cart cart, CatalogService catalog, String path)
            throws SQLException {
        if (path.equals("/cart/remove")) {
            cart.remove(id(request.getParameter("lineId")));
            return true;
        }
        String input = request.getParameter("quantity");
        if (input == null || !input.matches("[0-9]{1,2}")) {
            throw new IllegalArgumentException("Nhập số lượng nguyên từ 1 đến " + Cart.MAX_QUANTITY + ".");
        }
        int quantity = Integer.parseInt(input);
        String note = request.getParameter("note");
        if (path.equals("/cart/add")) {
            var product = catalog.product(true, id(request.getParameter("productId"))).orElse(null);
            return cart.add(product, quantity, note);
        }
        long lineId = id(request.getParameter("lineId"));
        var product = catalog.product(true, cart.line(lineId).productId()).orElse(null);
        return cart.update(lineId, product, quantity, note);
    }

    private static long id(String input) {
        try {
            long id = Long.parseLong(input);
            if (id > 0) {
                return id;
            }
        } catch (NumberFormatException ignored) {
            // A missing or malformed identifier has the same response as a non-positive one.
        }
        throw new IllegalArgumentException("Mã món hoặc dòng giỏ hàng không hợp lệ.");
    }
}
