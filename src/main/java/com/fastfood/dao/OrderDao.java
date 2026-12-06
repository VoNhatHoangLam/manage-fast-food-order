package com.fastfood.dao;

import com.fastfood.model.OrderReceipt;
import com.fastfood.model.PaymentMethod;
import com.fastfood.model.Product;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;
import java.util.Optional;

public final class OrderDao {
    public Optional<OrderReceipt> findByCode(Connection connection, long customerId, String code) throws SQLException {
        return findReceipt(connection, customerId, "o.order_code", code);
    }

    public Optional<OrderReceipt> findByToken(Connection connection, long customerId, String token) throws SQLException {
        return findReceipt(connection, customerId, "o.checkout_token", token);
    }

    private static Optional<OrderReceipt> findReceipt(Connection connection, long customerId, String field, String value)
            throws SQLException {
        String sql = """
                SELECT o.order_code, o.status, o.total_amount, p.method, p.status AS payment_status
                FROM orders o JOIN payments p ON p.order_id = o.id
                WHERE o.customer_id = ? AND
                """ + field + " = ?";
        try (var statement = connection.prepareStatement(sql)) {
            statement.setLong(1, customerId);
            statement.setString(2, value);
            try (var rows = statement.executeQuery()) {
                return rows.next() ? Optional.of(new OrderReceipt(rows.getString("order_code"), rows.getString("status"),
                        rows.getBigDecimal("total_amount"), PaymentMethod.valueOf(rows.getString("method")),
                        rows.getString("payment_status"))) : Optional.empty();
            }
        }
    }

    public OrderReceipt insert(Connection connection, long customerId, UserDao.CustomerContact customer,
                               String code, String token, PaymentMethod method, List<Item> items) throws SQLException {
        BigDecimal total = items.stream().map(Item::subtotal).reduce(BigDecimal.ZERO, BigDecimal::add);
        long orderId = insertOrder(connection, customerId, customer, code, token, total);
        insertItems(connection, orderId, items);
        String paymentStatus = method == PaymentMethod.MOCK_QR ? "PAID" : "UNPAID";
        String paymentSql = """
                INSERT INTO payments (order_id, method, status, amount, paid_at)
                VALUES (?, ?, ?, ?, CASE WHEN ? = 'PAID' THEN CURRENT_TIMESTAMP ELSE NULL END)
                """;
        try (var statement = connection.prepareStatement(paymentSql)) {
            statement.setLong(1, orderId);
            statement.setString(2, method.name());
            statement.setString(3, paymentStatus);
            statement.setBigDecimal(4, total);
            statement.setString(5, paymentStatus);
            statement.executeUpdate();
        }
        String historySql = "INSERT INTO order_status_history (order_id, to_status, changed_by) VALUES (?, 'ORDERED', ?)";
        try (var statement = connection.prepareStatement(historySql)) {
            statement.setLong(1, orderId);
            statement.setLong(2, customerId);
            statement.executeUpdate();
        }
        return new OrderReceipt(code, "ORDERED", total, method, paymentStatus);
    }

    private static long insertOrder(Connection connection, long customerId, UserDao.CustomerContact customer,
                                    String code, String token, BigDecimal total) throws SQLException {
        String sql = """
                INSERT INTO orders (order_code, customer_id, customer_name_snapshot, customer_phone_snapshot,
                                    status, total_amount, checkout_token)
                VALUES (?, ?, ?, ?, 'ORDERED', ?, ?)
                """;
        try (var statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setString(1, code);
            statement.setLong(2, customerId);
            statement.setString(3, customer.name());
            statement.setString(4, customer.phone());
            statement.setBigDecimal(5, total);
            statement.setString(6, token);
            statement.executeUpdate();
            try (var keys = statement.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getLong(1);
                }
                throw new SQLException("Order insert did not return an ID.");
            }
        }
    }

    private static void insertItems(Connection connection, long orderId, List<Item> items) throws SQLException {
        String sql = """
                INSERT INTO order_items (order_id, product_id, product_name_snapshot, category_id_at_order,
                                         category_name_snapshot, unit_price, quantity, note, line_total)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;
        try (var statement = connection.prepareStatement(sql)) {
            for (Item item : items) {
                Product product = item.product();
                statement.setLong(1, orderId);
                statement.setLong(2, product.id());
                statement.setString(3, product.name());
                statement.setLong(4, product.categoryId());
                statement.setString(5, product.categoryName());
                statement.setBigDecimal(6, product.price());
                statement.setInt(7, item.quantity());
                statement.setString(8, item.note());
                statement.setBigDecimal(9, item.subtotal());
                statement.addBatch();
            }
            statement.executeBatch();
        }
    }

    public record Item(Product product, int quantity, String note, BigDecimal subtotal) {
    }
}
