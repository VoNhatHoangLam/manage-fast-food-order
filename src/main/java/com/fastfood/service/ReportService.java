package com.fastfood.service;

import com.fastfood.dao.ReportDao;
import com.fastfood.dao.ReportDao.Row;
import com.fastfood.model.OrderReceipt;

import javax.sql.DataSource;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public final class ReportService {
    public static final ZoneId ZONE = ZoneId.of("Asia/Ho_Chi_Minh");
    private static final List<String> STATUSES = List.of("ORDERED", "PREPARING", "READY", "COMPLETED", "CANCELLED");
    private final DataSource dataSource;
    private final ReportDao dao = new ReportDao();

    public ReportService(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    public Report load(Filter filter) throws SQLException {
        return JdbcTransaction.run(dataSource, connection -> {
            connection.setTransactionIsolation(Connection.TRANSACTION_REPEATABLE_READ);
            try (var statement = connection.createStatement()) {
                // MariaDB on XAMPP may have no named time zones. Vietnam uses UTC+07 for store orders.
                statement.execute("SET time_zone = '+07:00'");
            }
            var from = filter.from();
            var until = filter.to().plusDays(1);
            var customers = dao.customerCount(connection);
            Map<String, Long> orderCounts = dao.orderCounts(connection, from, until).stream()
                    .collect(Collectors.toMap(Row::label, Row::count));
            var statuses = STATUSES.stream().map(status -> new Row(OrderReceipt.statusLabel(status),
                    orderCounts.getOrDefault(status, 0L), BigDecimal.ZERO)).toList();
            var timeline = dao.timeline(connection, from, until, filter.group().sqlFormat);
            var revenue = timeline.stream().map(Row::amount).reduce(BigDecimal.ZERO, BigDecimal::add);
            var paidCount = timeline.stream().mapToLong(Row::count).sum();
            var average = paidCount == 0 ? BigDecimal.ZERO
                    : revenue.divide(BigDecimal.valueOf(paidCount), 0, RoundingMode.HALF_UP);
            return new Report(customers, statuses.stream().mapToLong(Row::count).sum(), revenue, average,
                    statuses, timeline, dao.categories(connection, from, until), dao.bestSellers(connection, from, until));
        });
    }

    public record Report(long customers, long orders, BigDecimal revenue, BigDecimal average,
                         List<Row> statuses, List<Row> timeline, List<Row> categories, List<Row> bestSellers) {
        public BigDecimal largestAmount(List<Row> rows) {
            return rows.stream().map(Row::amount).max(BigDecimal::compareTo).orElse(BigDecimal.ZERO);
        }
    }

    public record Filter(LocalDate from, LocalDate to, Group group) {
        public static Filter parse(String from, String to, String group, LocalDate today) {
            var period = group == null ? Group.DAY : Group.valueOf(group);
            if (from == null && to == null) {
                return new Filter(today.minusDays(29), today, period);
            }
            if (from == null || to == null || !from.matches("[0-9]{4}-[0-9]{2}-[0-9]{2}")
                    || !to.matches("[0-9]{4}-[0-9]{2}-[0-9]{2}")) {
                throw new IllegalArgumentException("Expected two ISO dates");
            }
            try {
                var start = LocalDate.parse(from);
                var end = LocalDate.parse(to);
                if (start.isAfter(end) || start.getYear() < 1000 || end.plusDays(1).getYear() > 9999) {
                    throw new IllegalArgumentException("Invalid date range");
                }
                return new Filter(start, end, period);
            } catch (DateTimeParseException exception) {
                throw new IllegalArgumentException("Invalid date", exception);
            }
        }
    }

    public enum Group {
        DAY("%Y-%m-%d", "Ngày"), MONTH("%Y-%m", "Tháng"), YEAR("%Y", "Năm");

        private final String sqlFormat;
        private final String label;

        Group(String sqlFormat, String label) {
            this.sqlFormat = sqlFormat;
            this.label = label;
        }

        public String label() { return label; }
    }
}
