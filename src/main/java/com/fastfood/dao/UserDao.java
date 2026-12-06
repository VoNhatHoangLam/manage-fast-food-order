package com.fastfood.dao;

import com.fastfood.model.Role;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public final class UserDao {
    private final DataSource dataSource;

    public UserDao(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    public boolean createCustomer(String username, String passwordHash, String fullName, String phone)
            throws SQLException {
        try (var connection = dataSource.getConnection()) {
            return create(connection, username, passwordHash, fullName, phone, Role.CUSTOMER);
        }
    }

    public boolean create(Connection connection, String username, String passwordHash, String fullName,
                          String phone, Role role) throws SQLException {
        String sql = """
                INSERT INTO users (username, password_hash, full_name, phone, role)
                VALUES (?, ?, ?, ?, ?)
                """;
        try (var statement = connection.prepareStatement(sql)) {
            statement.setString(1, username);
            statement.setString(2, passwordHash);
            statement.setString(3, fullName);
            statement.setString(4, phone);
            statement.setString(5, role.name());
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
                SELECT id, password_hash, role, auth_version, must_change_password FROM users
                WHERE username = ? AND account_status = 'ACTIVE'
                """;
        try (var connection = dataSource.getConnection();
             var statement = connection.prepareStatement(sql)) {
            statement.setString(1, username);
            try (var result = statement.executeQuery()) {
                if (result.next()) {
                    return Optional.of(new Credentials(sessionAccount(result), result.getString("password_hash")));
                }
                return Optional.empty();
            }
        }
    }

    public Optional<SessionAccount> findActiveAccount(long userId) throws SQLException {
        try (var connection = dataSource.getConnection()) {
            return activeAccount(connection, userId, false);
        }
    }

    public Optional<Role> lockActiveRole(Connection connection, long userId) throws SQLException {
        return activeAccount(connection, userId, true).map(SessionAccount::role);
    }

    private static Optional<SessionAccount> activeAccount(Connection connection, long id, boolean lock)
            throws SQLException {
        String sql = "SELECT id, role, auth_version, must_change_password FROM users "
                + "WHERE id = ? AND account_status = 'ACTIVE'" + (lock ? " FOR UPDATE" : "");
        try (var statement = connection.prepareStatement(sql)) {
            statement.setLong(1, id);
            try (var result = statement.executeQuery()) {
                return result.next() ? Optional.of(sessionAccount(result)) : Optional.empty();
            }
        }
    }

    public Optional<Credentials> lockActiveCredentials(Connection connection, long userId) throws SQLException {
        String sql = """
                SELECT id, role, auth_version, must_change_password, password_hash FROM users
                WHERE id = ? AND account_status = 'ACTIVE' FOR UPDATE
                """;
        try (var statement = connection.prepareStatement(sql)) {
            statement.setLong(1, userId);
            try (var result = statement.executeQuery()) {
                return result.next() ? Optional.of(new Credentials(sessionAccount(result),
                        result.getString("password_hash"))) : Optional.empty();
            }
        }
    }

    public List<SessionAccount> lockActiveAdmins(Connection connection) throws SQLException {
        String sql = """
                SELECT id, role, auth_version, must_change_password FROM users
                WHERE role = 'ADMIN' AND account_status = 'ACTIVE' ORDER BY id FOR UPDATE
                """;
        try (var statement = connection.prepareStatement(sql); var result = statement.executeQuery()) {
            var admins = new ArrayList<SessionAccount>();
            while (result.next()) {
                admins.add(sessionAccount(result));
            }
            return admins;
        }
    }

    public List<Account> search(boolean employees, String query, int limit, long offset) throws SQLException {
        String sql = """
                SELECT id, username, full_name, phone, role, account_status FROM users
                WHERE %s AND (LOCATE(?, username) > 0 OR LOCATE(?, full_name) > 0 OR LOCATE(?, phone) > 0)
                ORDER BY username LIMIT ? OFFSET ?
                """.formatted(employees ? "role IN ('STAFF', 'ADMIN')" : "role = 'CUSTOMER'");
        try (var connection = dataSource.getConnection(); var statement = connection.prepareStatement(sql)) {
            statement.setString(1, query);
            statement.setString(2, query);
            statement.setString(3, query);
            statement.setInt(4, limit);
            statement.setLong(5, offset);
            try (var result = statement.executeQuery()) {
                var accounts = new ArrayList<Account>();
                while (result.next()) {
                    accounts.add(account(result));
                }
                return accounts;
            }
        }
    }

    public Optional<Account> find(Connection connection, long id, boolean lock) throws SQLException {
        String sql = "SELECT id, username, full_name, phone, role, account_status FROM users WHERE id = ?"
                + (lock ? " FOR UPDATE" : "");
        try (var statement = connection.prepareStatement(sql)) {
            statement.setLong(1, id);
            try (var result = statement.executeQuery()) {
                return result.next() ? Optional.of(account(result)) : Optional.empty();
            }
        }
    }

    public void updateContact(Connection connection, long id, String name, String phone) throws SQLException {
        try (var statement = connection.prepareStatement("UPDATE users SET full_name = ?, phone = ? WHERE id = ?")) {
            statement.setString(1, name);
            statement.setString(2, phone);
            statement.setLong(3, id);
            statement.executeUpdate();
        }
    }

    public void updatePassword(Connection connection, long id, String hash, boolean temporary) throws SQLException {
        String sql = """
                UPDATE users SET password_hash = ?, must_change_password = ?, auth_version = auth_version + 1
                WHERE id = ?
                """;
        try (var statement = connection.prepareStatement(sql)) {
            statement.setString(1, hash);
            statement.setBoolean(2, temporary);
            statement.setLong(3, id);
            statement.executeUpdate();
        }
    }

    public String passwordHash(Connection connection, long id) throws SQLException {
        try (var statement = connection.prepareStatement("SELECT password_hash FROM users WHERE id = ?")) {
            statement.setLong(1, id);
            try (var result = statement.executeQuery()) {
                result.next();
                return result.getString("password_hash");
            }
        }
    }

    public void updateLocked(Connection connection, long id, boolean locked) throws SQLException {
        String sql = "UPDATE users SET account_status = ?, auth_version = auth_version + 1 WHERE id = ?";
        try (var statement = connection.prepareStatement(sql)) {
            statement.setString(1, locked ? "LOCKED" : "ACTIVE");
            statement.setLong(2, id);
            statement.executeUpdate();
        }
    }

    public void updateRole(Connection connection, long id, Role role) throws SQLException {
        try (var statement = connection.prepareStatement("UPDATE users SET role = ? WHERE id = ?")) {
            statement.setString(1, role.name());
            statement.setLong(2, id);
            statement.executeUpdate();
        }
    }

    private static SessionAccount sessionAccount(ResultSet result) throws SQLException {
        return new SessionAccount(result.getLong("id"), Role.valueOf(result.getString("role")),
                result.getLong("auth_version"), result.getBoolean("must_change_password"));
    }

    private static Account account(ResultSet result) throws SQLException {
        return new Account(result.getLong("id"), result.getString("username"), result.getString("full_name"),
                result.getString("phone"), Role.valueOf(result.getString("role")),
                result.getString("account_status").equals("LOCKED"));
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

    public record Credentials(SessionAccount account, String passwordHash) {
        public long id() { return account.id(); }
        public Role role() { return account.role(); }
    }

    public record SessionAccount(long id, Role role, long version, boolean mustChangePassword) {
    }

    public record Account(long id, String username, String fullName, String phone, Role role, boolean locked) {
        public long getId() { return id; }
        public String getUsername() { return username; }
        public String getFullName() { return fullName; }
        public String getPhone() { return phone; }
        public Role getRole() { return role; }
        public boolean isLocked() { return locked; }
    }
}
