package com.fastfood.service;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;

final class JdbcTransaction {
    private JdbcTransaction() {
    }

    static <T> T run(DataSource dataSource, Work<T> work) throws SQLException {
        return run(dataSource, Connection.TRANSACTION_NONE, work);
    }

    static <T> T run(DataSource dataSource, int isolation, Work<T> work) throws SQLException {
        try (var connection = dataSource.getConnection()) {
            if (isolation != Connection.TRANSACTION_NONE) {
                connection.setTransactionIsolation(isolation);
            }
            connection.setAutoCommit(false);
            try {
                T result = work.run(connection);
                connection.commit();
                return result;
            } catch (SQLException | RuntimeException exception) {
                try {
                    connection.rollback();
                } catch (SQLException rollbackFailure) {
                    exception.addSuppressed(rollbackFailure);
                }
                throw exception;
            }
        }
    }

    @FunctionalInterface
    interface Work<T> {
        T run(Connection connection) throws SQLException;
    }
}
