package com.fastfood.dao;

import com.fastfood.model.Role;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Optional;

public final class UserDao {
    private final DataSource dataSource;

    public UserDao(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    public boolean createCustomer(String username, String passwordHash, String fullName, String phone)
            throws SQLException {
        String sql = """
                INSERT INTO users (username, password_hash, full_name, phone, role)
                VALUES (?, ?, ?, ?, 'CUSTOMER')
                """;
        try (var connection = dataSource.getConnection();
             var statement = connection.prepareStatement(sql)) {
            statement.setString(1, username);
            statement.setString(2, passwordHash);
            statement.setString(3, fullName);
            statement.setString(4, phone);
            statement.executeUpdate();
            return true;
        } catch (SQLException exception) {
            if (exception.getErrorCode() == 1062) {
                return false;
            }
            throw exception;
        }
    }

    public Optional<Credentials> findActiveCredentials(String username) throws SQLException {
        String sql = """
                SELECT id, password_hash, role FROM users
                WHERE username = ? AND account_status = 'ACTIVE'
                """;
        try (var connection = dataSource.getConnection();
             var statement = connection.prepareStatement(sql)) {
            statement.setString(1, username);
            try (var result = statement.executeQuery()) {
                if (result.next()) {
                    return Optional.of(new Credentials(result.getLong("id"),
                            result.getString("password_hash"), Role.valueOf(result.getString("role"))));
                }
                return Optional.empty();
            }
        }
    }

    public Optional<Role> findActiveRole(long userId) throws SQLException {
        try (var connection = dataSource.getConnection()) {
            return activeRole(connection, userId, false);
        }
    }

    public Optional<Role> lockActiveRole(Connection connection, long userId) throws SQLException {
        return activeRole(connection, userId, true);
    }

    private static Optional<Role> activeRole(Connection connection, long userId, boolean lock) throws SQLException {
        String sql = "SELECT role FROM users WHERE id = ? AND account_status = 'ACTIVE'" + (lock ? " FOR UPDATE" : "");
        try (var statement = connection.prepareStatement(sql)) {
            statement.setLong(1, userId);
            try (var result = statement.executeQuery()) {
                return result.next() ? Optional.of(Role.valueOf(result.getString("role"))) : Optional.empty();
            }
        }
    }

    public Optional<CustomerContact> lockActiveCustomer(Connection connection, long userId) throws SQLException {
        String sql = """
                SELECT full_name, phone FROM users
                WHERE id = ? AND role = 'CUSTOMER' AND account_status = 'ACTIVE' FOR UPDATE
                """;
        try (var statement = connection.prepareStatement(sql)) {
            statement.setLong(1, userId);
            try (var result = statement.executeQuery()) {
                return result.next() ? Optional.of(new CustomerContact(result.getString("full_name"),
                        result.getString("phone"))) : Optional.empty();
            }
        }
    }

    public record CustomerContact(String name, String phone) {
    }

    public record Credentials(long id, String passwordHash, Role role) {
    }
}
