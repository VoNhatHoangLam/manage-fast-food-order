package com.fastfood.service;

import com.fastfood.dao.OrderDao;
import com.fastfood.dao.UserDao;
import com.fastfood.model.CustomerOrder;

import javax.sql.DataSource;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public final class OrderService {
    public static final int MAX_CANCEL_REASON = 500;

    private final DataSource dataSource;
    private final UserDao users;
    private final OrderDao orders;

    public OrderService(DataSource dataSource, UserDao users, OrderDao orders) {
        this.dataSource = dataSource;
        this.users = users;
        this.orders = orders;
    }

    public List<CustomerOrder.Summary> list(long customerId) throws SQLException {
        try (var connection = dataSource.getConnection()) {
            return orders.listByCustomer(connection, customerId);
        }
    }

    public Optional<CustomerOrder> detail(long customerId, long orderId) throws SQLException {
        try (var connection = dataSource.getConnection()) {
            return orders.findDetail(connection, customerId, orderId);
        }
    }

    public Cancellation cancel(long customerId, long orderId, String input) throws SQLException {
        String reason = input == null ? "" : input.strip();
        if (reason.codePointCount(0, reason.length()) > MAX_CANCEL_REASON) {
            return Cancellation.INVALID_REASON;
        }
        return JdbcTransaction.run(dataSource, connection -> {
            users.lockActiveCustomer(connection, customerId).orElseThrow(SecurityException::new);
            var status = orders.lockStatus(connection, customerId, orderId);
            if (status.isEmpty()) {
                return Cancellation.NOT_FOUND;
            }
            if (!status.get().equals("ORDERED") || !orders.cancelOrdered(connection, customerId, orderId)) {
                return Cancellation.CONFLICT;
            }
            orders.refundPaidQr(connection, orderId);
            orders.recordStatusChange(connection, orderId, "ORDERED", "CANCELLED", customerId,
                    reason.isEmpty() ? null : reason);
            return Cancellation.CANCELLED;
        });
    }

    public enum Cancellation {
        CANCELLED, NOT_FOUND, CONFLICT, INVALID_REASON
    }
}
