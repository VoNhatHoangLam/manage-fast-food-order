package com.fastfood.service;

import com.fastfood.dao.OrderDao;
import com.fastfood.dao.UserDao;
import com.fastfood.model.CustomerOrder;
import com.fastfood.model.Role;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public final class OrderService {
    public static final int MAX_CANCEL_REASON = 500;
    public static final int INTERNAL_PAGE_SIZE = 20;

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

    public List<CustomerOrder.Summary> listInternal(String code, String status, int page) throws SQLException {
        try (var connection = dataSource.getConnection()) {
            return orders.listInternal(connection, code, status, INTERNAL_PAGE_SIZE + 1,
                    (page - 1L) * INTERNAL_PAGE_SIZE);
        }
    }

    public Optional<CustomerOrder> internalDetail(long orderId) throws SQLException {
        try (var connection = dataSource.getConnection()) {
            return orders.findInternalDetail(connection, orderId);
        }
    }

    public boolean prepare(long actorId, long orderId, Preparation step) throws SQLException {
        return JdbcTransaction.run(dataSource, connection -> {
            requireInternalActor(connection, actorId);
            if (!orders.updateStatus(connection, orderId, step.from, step.to)) {
                return false;
            }
            orders.recordStatusChange(connection, orderId, step.from, step.to, actorId, null);
            return true;
        });
    }

    public boolean complete(long actorId, long orderId) throws SQLException {
        return JdbcTransaction.run(dataSource, connection -> {
            requireInternalActor(connection, actorId);
            var status = orders.lockStatus(connection, orderId, null);
            if (status.isEmpty()) {
                return false;
            }
            if (status.get().equals("COMPLETED")) {
                return true;
            }
            if (!status.get().equals("READY") || !orders.completeReady(connection, orderId)) {
                return false;
            }
            orders.recordStatusChange(connection, orderId, "READY", "COMPLETED", actorId, null);
            return true;
        });
    }

    public Cancellation cancel(long customerId, long orderId, String input) throws SQLException {
        return cancelOrder(customerId, orderId, input, false);
    }

    public Cancellation cancelInternal(long actorId, long orderId, String input) throws SQLException {
        return cancelOrder(actorId, orderId, input, true);
    }

    private Cancellation cancelOrder(long actorId, long orderId, String input, boolean internal) throws SQLException {
        String reason = input == null ? "" : input.strip();
        if ((internal && reason.isEmpty()) || reason.codePointCount(0, reason.length()) > MAX_CANCEL_REASON) {
            return Cancellation.INVALID_REASON;
        }
        return JdbcTransaction.run(dataSource, connection -> {
            if (internal) {
                requireInternalActor(connection, actorId);
            } else {
                users.lockActiveCustomer(connection, actorId).orElseThrow(SecurityException::new);
            }
            var status = orders.lockStatus(connection, orderId, internal ? null : actorId);
            if (status.isEmpty()) {
                return Cancellation.NOT_FOUND;
            }
            String from = status.get();
            boolean cancellable = from.equals("ORDERED") || (internal && (from.equals("PREPARING") || from.equals("READY")));
            if (!cancellable || !orders.cancel(connection, orderId, from)) {
                return Cancellation.CONFLICT;
            }
            orders.refundPaidQr(connection, orderId);
            orders.recordStatusChange(connection, orderId, from, "CANCELLED", actorId,
                    reason.isEmpty() ? null : reason);
            return Cancellation.CANCELLED;
        });
    }

    private void requireInternalActor(Connection connection, long actorId) throws SQLException {
        var role = users.lockActiveRole(connection, actorId).orElseThrow(SecurityException::new);
        if (role != Role.STAFF && role != Role.ADMIN) {
            throw new SecurityException();
        }
    }

    public enum Cancellation {
        CANCELLED, NOT_FOUND, CONFLICT, INVALID_REASON
    }

    public enum Preparation {
        START("ORDERED", "PREPARING"), READY("PREPARING", "READY");

        private final String from;
        private final String to;

        Preparation(String from, String to) {
            this.from = from;
            this.to = to;
        }
    }
}
