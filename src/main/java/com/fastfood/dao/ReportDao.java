package com.fastfood.dao;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public final class ReportDao {
    private static final String REVENUE_ORDERS = """
            FROM orders o JOIN payments p ON p.order_id = o.id AND p.status = 'PAID'
            """;
    private static final String REVENUE_PERIOD = """
            WHERE o.status = 'COMPLETED' AND o.completed_at >= ? AND o.completed_at < ?
            """;

    public long customerCount(Connection connection) throws SQLException {
        try (var statement = connection.createStatement();
             var rows = statement.executeQuery("SELECT COUNT(*) FROM users WHERE role = 'CUSTOMER'")) {
            rows.next();
            return rows.getLong(1);
        }
    }

    public List<Row> orderCounts(Connection connection, LocalDate from, LocalDate until) throws SQLException {
        return periodRows(connection, """
                SELECT status, COUNT(*), 0 FROM orders
                WHERE created_at >= ? AND created_at < ? GROUP BY status
                """, from, until);
    }

    public List<Row> timeline(Connection connection, LocalDate from, LocalDate until, String format)
            throws SQLException {
        return periodRows(connection, """
                SELECT DATE_FORMAT(o.completed_at, ?) AS period, COUNT(*), SUM(o.total_amount)
                """ + REVENUE_ORDERS + REVENUE_PERIOD + "GROUP BY period ORDER BY period", from, until, format);
    }

    public List<Row> categories(Connection connection, LocalDate from, LocalDate until) throws SQLException {
        return periodRows(connection, """
                SELECT i.category_name_snapshot, SUM(i.quantity), SUM(i.line_total) AS revenue
                """ + REVENUE_ORDERS + "JOIN order_items i ON i.order_id = o.id\n" + REVENUE_PERIOD + """
                GROUP BY i.category_id_at_order, i.category_name_snapshot
                ORDER BY revenue DESC, i.category_name_snapshot, i.category_id_at_order
                """, from, until);
    }

    public List<Row> bestSellers(Connection connection, LocalDate from, LocalDate until) throws SQLException {
        return periodRows(connection, """
                SELECT product.name, SUM(i.quantity) AS quantity, SUM(i.line_total)
                """ + REVENUE_ORDERS + """
                JOIN order_items i ON i.order_id = o.id JOIN products product ON product.id = i.product_id
                """ + REVENUE_PERIOD + """
                GROUP BY product.id, product.name ORDER BY quantity DESC, product.id LIMIT 10
                """, from, until);
    }

    private List<Row> periodRows(Connection connection, String sql, LocalDate from, LocalDate until,
                                 String... leadingParameters) throws SQLException {
        try (var statement = connection.prepareStatement(sql)) {
            int position = 1;
            for (String parameter : leadingParameters) {
                statement.setString(position++, parameter);
            }
            statement.setString(position++, from + " 00:00:00");
            statement.setString(position, until + " 00:00:00");
            try (var result = statement.executeQuery()) {
                List<Row> rows = new ArrayList<>();
                while (result.next()) {
                    rows.add(new Row(result.getString(1), result.getLong(2), result.getBigDecimal(3)));
                }
                return rows;
            }
        }
    }

    public record Row(String label, long count, BigDecimal amount) { }
}
