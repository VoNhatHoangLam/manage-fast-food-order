package com.fastfood.dao;

import com.fastfood.config.DatabaseConfig;
import com.fastfood.model.Role;
import com.fastfood.service.AuthService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@EnabledIfEnvironmentVariable(named = "FASTFOOD_TEST_DATABASE", matches = "true")
class UserDaoTest {
    @Test
    void persistsCredentialsAndReadsCurrentAccountStatus() throws Exception {
        var dataSource = DatabaseConfig.fromEnvironment();
        var users = new UserDao(dataSource);
        var auth = new AuthService(users);
        String username = "qa_" + UUID.randomUUID().toString().replace("-", "").substring(0, 20);
        String password = "ExamplePass123";
        try (var connection = dataSource.getConnection()) {
            assertEquals(AuthService.Registration.CREATED,
                    auth.register(username, password, password, "Nguyễn Văn A", "+84912345678"));
            var stored = users.findActiveCredentials(username).orElseThrow();
            assertEquals(Role.CUSTOMER, stored.role());
            assertTrue(stored.passwordHash().startsWith("$2a$"));
            assertFalse(stored.passwordHash().contains(password));
            String uppercase = username.toUpperCase(java.util.Locale.ROOT);
            assertFalse(users.createCustomer(uppercase, stored.passwordHash(), "Duplicate", "0912345678"));
            assertEquals(AuthService.Registration.DUPLICATE,
                    auth.register(uppercase, password, password, "Duplicate", "0912345678"));
            assertEquals(stored.id(), auth.login(uppercase, password).orElseThrow().id());
            assertTrue(auth.login(username, "WrongPassword1").isEmpty());

            try (var update = connection.prepareStatement("UPDATE users SET role = 'STAFF' WHERE id = ?")) {
                update.setLong(1, stored.id());
                assertEquals(1, update.executeUpdate());
            }
            assertEquals(Role.STAFF, auth.activeRole(stored.id()).orElseThrow());
            try (var update = connection.prepareStatement(
                    "UPDATE users SET account_status = 'LOCKED' WHERE id = ?")) {
                update.setLong(1, stored.id());
                assertEquals(1, update.executeUpdate());
            }
            assertTrue(auth.activeRole(stored.id()).isEmpty());
            assertTrue(auth.login(username, password).isEmpty());
        } finally {
            try (var connection = dataSource.getConnection();
                 var delete = connection.prepareStatement("DELETE FROM users WHERE username = ?")) {
                delete.setString(1, username);
                delete.executeUpdate();
            }
        }
    }
}
