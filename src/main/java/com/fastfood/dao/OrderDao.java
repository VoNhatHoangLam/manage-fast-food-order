package com.fastfood.dao;

import com.fastfood.model.CustomerOrder;
import com.fastfood.model.OrderReceipt;
import com.fastfood.model.PaymentMethod;
import com.fastfood.model.Product;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public final class OrderDao {
    private static final String RECEIPT_FIELDS = "o.order_code, o.status, o.total_amount, p.method, p.status AS payment_status";
    private static final String SUMMARY_FIELDS = RECEIPT_FIELDS + ", o.id, o.created_at";
    private static final String WITH_PAYMENT = " FROM orders o JOIN payments p ON p.order_id = o.id ";

    public Optional<OrderReceipt> findByCode(Connection connection, long customerId, String code) throws SQLException {
        return findReceipt(connection, customerId, "o.order_code", code);
    }

    public Optional<OrderReceipt> findByToken(Connection connection, long customerId, String token) throws SQLException {
        return findReceipt(connection, customerId, "o.checkout_token", token);
    }

    private static Optional<OrderReceipt> findReceipt(Connection connection, long customerId, String field, String value)
            throws SQLException {
        String sql = "SELECT " + RECEIPT_FIELDS + WITH_PAYMENT + "WHERE o.customer_id = ? AND " + field + " = ?";
        try (var statement = connection.prepareStatement(sql)) {
            statement.setLong(1, customerId);
            statement.setString(2, value);
            try (var rows = statement.executeQuery()) {
                return rows.next() ? Optional.of(receipt(rows)) : Optional.empty();
            }
        }
    }

    public List<CustomerOrder.Summary> listByCustomer(Connection connection, long customerId) throws SQLException {
        String sql = "SELECT " + SUMMARY_FIELDS + WITH_PAYMENT
                + "WHERE o.customer_id = ? ORDER BY o.created_at DESC, o.id DESC";
        try (var statement = connection.prepareStatement(sql)) {
            statement.setLong(1, customerId);
            try (var rows = statement.executeQuery()) {
                var orders = new ArrayList<CustomerOrder.Summary>();
                while (rows.next()) {
                    orders.add(summary(rows));
                }
                return orders;
            }
        }
    }

    public Optional<CustomerOrder> findDetail(Connection connection, long customerId, long orderId) throws SQLException {
        return readDetail(connection, orderId, customerId);
    }

    public Optional<CustomerOrder> findInternalDetail(Connection connection, long orderId) throws SQLException {
        return readDetail(connection, orderId, null);
    }

    public List<CustomerOrder.Summary> listInternal(Connection connection, String code, String status,
                                                    int limit, long offset) throws SQLException {
        String sql = "SELECT " + SUMMARY_FIELDS + WITH_PAYMENT + "WHERE 1 = 1"
                + (code.isEmpty() ? "" : " AND o.order_code = ?")
                + (status.isEmpty() ? "" : " AND o.status = ?")
                + " ORDER BY o.created_at DESC, o.id DESC LIMIT ? OFFSET ?";
        try (var statement = connection.prepareStatement(sql)) {
            int index = 1;
            if (!code.isEmpty()) {
                statement.setString(index++, code);
            }
            if (!status.isEmpty()) {
                statement.setString(index++, status);
            }
            statement.setInt(index++, limit);
            statement.setLong(index, offset);
            try (var rows = statement.executeQuery()) {
                var orders = new ArrayList<CustomerOrder.Summary>();
                while (rows.next()) {
                    orders.add(summary(rows));
                }
                return orders;
            }
        }
    }

    private Optional<CustomerOrder> readDetail(Connection connection, long orderId, Long customerId) throws SQLException {
        String sql = "SELECT " + SUMMARY_FIELDS + """
                , o.customer_name_snapshot, o.customer_phone_snapshot, o.completed_at, o.cancelled_at,
                i.product_name_snapshot, i.category_name_snapshot, i.unit_price, i.quantity, i.note, i.line_total
                """ + WITH_PAYMENT + """
                JOIN order_items i ON i.order_id = o.id WHERE o.id = ?
                """ + (customerId == null ? "" : " AND o.customer_id = ?") + " ORDER BY i.id";
        try (var statement = connection.prepareStatement(sql)) {
            statement.setLong(1, orderId);
            if (customerId != null) {
                statement.setLong(2, customerId);
            }
            try (var rows = statement.executeQuery()) {
                if (!rows.next()) {
                    return Optional.empty();
                }
                var summary = summary(rows);
                String name = rows.getString("customer_name_snapshot");
                String phone = rows.getString("customer_phone_snapshot");
                var completedAt = rows.getTimestamp("completed_at");
                var cancelledAt = rows.getTimestamp("cancelled_at");
                var items = new ArrayList<CustomerOrder.Item>();
                do {
                    items.add(new CustomerOrder.Item(rows.getString("product_name_snapshot"),
                            rows.getString("category_name_snapshot"), rows.getBigDecimal("unit_price"),
                            rows.getInt("quantity"), rows.getString("note"), rows.getBigDecimal("line_total")));
                } while (rows.next());
                return Optional.of(new CustomerOrder(summary, name, phone, completedAt, cancelledAt, List.copyOf(items)));
            }
        }
    }

    private static CustomerOrder.Summary summary(ResultSet rows) throws SQLException {
        return new CustomerOrder.Summary(rows.getLong("id"), receipt(rows), rows.getTimestamp("created_at"));
    }

    private static OrderReceipt receipt(ResultSet rows) throws SQLException {
        return new OrderReceipt(rows.getString("order_code"), rows.getString("status"), rows.getBigDecimal("total_amount"),
                PaymentMethod.valueOf(rows.getString("method")), rows.getString("payment_status"));
    }

    public Optional<String> lockStatus(Connection connection, long orderId, Long customerId) throws SQLException {
        String sql = "SELECT status FROM orders WHERE id = ?"
                + (customerId == null ? "" : " AND customer_id = ?") + " FOR UPDATE";
        try (var statement = connection.prepareStatement(sql)) {
            statement.setLong(1, orderId);
            if (customerId != null) {
                statement.setLong(2, customerId);
            }
            try (var rows = statement.executeQuery()) {
                return rows.next() ? Optional.of(rows.getString("status")) : Optional.empty();
            }
        }
    }

    public boolean cancel(Connection connection, long orderId, String fromStatus) throws SQLException {
        String sql = """
                UPDATE orders SET status = 'CANCELLED', cancelled_at = CURRENT_TIMESTAMP
                WHERE id = ? AND status = ?
                """;
        try (var statement = connection.prepareStatement(sql)) {
            statement.setLong(1, orderId);
            statement.setString(2, fromStatus);
            return statement.executeUpdate() == 1;
        }
    }

    public boolean updateStatus(Connection connection, long orderId, String fromStatus, String toStatus)
            throws SQLException {
        String sql = "UPDATE orders SET status = ? WHERE id = ? AND status = ?";
        try (var statement = connection.prepareStatement(sql)) {
            statement.setString(1, toStatus);
            statement.setLong(2, orderId);
            statement.setString(3, fromStatus);
            return statement.executeUpdate() == 1;
        }
    }

    public boolean completeReady(Connection connection, long orderId) throws SQLException {
        String sql = """
                UPDATE orders o JOIN payments p ON p.order_id = o.id
                SET o.status = 'COMPLETED', o.completed_at = CURRENT_TIMESTAMP,
                    p.status = 'PAID',
                    p.paid_at = CASE WHEN p.method = 'CASH' THEN CURRENT_TIMESTAMP ELSE p.paid_at END
                WHERE o.id = ? AND o.status = 'READY' AND p.amount = o.total_amount
                    AND ((p.method = 'CASH' AND p.status = 'UNPAID')
                        OR (p.method = 'MOCK_QR' AND p.status = 'PAID' AND p.paid_at IS NOT NULL))
                """;
        try (var statement = connection.prepareStatement(sql)) {
            statement.setLong(1, orderId);
            return statement.executeUpdate() > 0;
        }
    }

    public void refundPaidQr(Connection connection, long orderId) throws SQLException {
        String sql = """
                UPDATE payments SET status = 'REFUNDED', refunded_at = CURRENT_TIMESTAMP
                WHERE order_id = ? AND method = 'MOCK_QR' AND status = 'PAID'
                """;
        try (var statement = connection.prepareStatement(sql)) {
            statement.setLong(1, orderId);
            statement.executeUpdate();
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
        recordStatusChange(connection, orderId, null, "ORDERED", customerId, null);
        return new OrderReceipt(code, "ORDERED", total, method, paymentStatus);
    }

    public void recordStatusChange(Connection connection, long orderId, String fromStatus, String toStatus,
                                   long actorId, String reason) throws SQLException {
        String sql = """
                INSERT INTO order_status_history (order_id, from_status, to_status, changed_by, reason)
                VALUES (?, ?, ?, ?, ?)
                """;
        try (var statement = connection.prepareStatement(sql)) {
            statement.setLong(1, orderId);
            statement.setString(2, fromStatus);
            statement.setString(3, toStatus);
            statement.setLong(4, actorId);
            statement.setString(5, reason);
            statement.executeUpdate();
        }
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
