package com.fastfood.service;

import com.fastfood.dao.CatalogDao;
import com.fastfood.dao.OrderDao;
import com.fastfood.dao.UserDao;
import com.fastfood.model.OrderReceipt;
import com.fastfood.model.PaymentMethod;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Locale;
import java.util.Optional;
import java.util.UUID;

public final class CheckoutService {
    private final DataSource dataSource;
    private final CatalogDao catalog;
    private final UserDao users;
    private final OrderDao orders;

    public CheckoutService(DataSource dataSource, CatalogDao catalog, UserDao users, OrderDao orders) {
        this.dataSource = dataSource;
        this.catalog = catalog;
        this.users = users;
        this.orders = orders;
    }

    public Optional<OrderReceipt> place(long customerId, String token, Cart cart, PaymentMethod method)
            throws SQLException {
        if (token == null || !token.matches("[0-9a-f]{8}(?:-[0-9a-f]{4}){3}-[0-9a-f]{12}")) {
            return Optional.empty();
        }
        synchronized (cart) {
            try (var connection = dataSource.getConnection()) {
                connection.setAutoCommit(false);
                Optional<OrderReceipt> receipt;
                try {
                    receipt = place(connection, customerId, token, cart, method);
                    connection.commit();
                } catch (SQLException | RuntimeException exception) {
                    try {
                        connection.rollback();
                    } catch (SQLException rollbackFailure) {
                        exception.addSuppressed(rollbackFailure);
                    }
                    throw exception;
                }
                if (receipt.isPresent()) {
                    cart.completeCheckout(token);
                }
                return receipt;
            }
        }
    }

    private Optional<OrderReceipt> place(Connection connection, long customerId, String token, Cart cart,
                                         PaymentMethod method) throws SQLException {
        // The customer row serializes retries even when they reach different sessions or workers.
        var customer = users.lockActiveCustomer(connection, customerId).orElseThrow(SecurityException::new);
        var existing = orders.findByToken(connection, customerId, token);
        if (existing.isPresent() || !cart.matchesCheckout(token)) {
            return existing;
        }
        var products = catalog.lockAvailableProducts(connection, cart.productIds());
        var review = cart.review(products);
        if (!review.isReady()) {
            return Optional.empty();
        }

        var items = review.lines().stream().map(row -> new OrderDao.Item(products.get(row.line().productId()),
                row.line().quantity(), row.line().note(), row.getSubtotal())).toList();
        String code = "FF-" + UUID.randomUUID().toString().replace("-", "").substring(0, 16).toUpperCase(Locale.ROOT);
        return Optional.of(orders.insert(connection, customerId, customer, code, token, method, items));
    }

    public Optional<OrderReceipt> receipt(long customerId, String code) throws SQLException {
        if (code == null || !code.matches("FF-[0-9A-F]{16}")) {
            return Optional.empty();
        }
        try (var connection = dataSource.getConnection()) {
            return orders.findByCode(connection, customerId, code);
        }
    }
}
