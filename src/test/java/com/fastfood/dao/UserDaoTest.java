package com.fastfood.dao;

import com.fastfood.config.DatabaseConfig;
import com.fastfood.model.Role;
import com.fastfood.service.AuthService;
import com.fastfood.service.AuthService.Action;
import com.fastfood.service.AuthService.Change;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;

import javax.sql.DataSource;
import java.sql.Connection;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertThrows;

@EnabledIfEnvironmentVariable(named = "FASTFOOD_TEST_DATABASE", matches = "true")
class UserDaoTest {
    @Test
    void persistsCredentialsAndReadsCurrentAccountStatus() throws Exception {
        var dataSource = DatabaseConfig.fromEnvironment();
        var users = new UserDao(dataSource);
        var auth = new AuthService(users, dataSource);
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
            assertEquals(Role.STAFF, auth.activeAccount(stored.id()).orElseThrow().role());
            try (var update = connection.prepareStatement(
                    "UPDATE users SET account_status = 'LOCKED' WHERE id = ?")) {
                update.setLong(1, stored.id());
                assertEquals(1, update.executeUpdate());
            }
            assertTrue(auth.activeAccount(stored.id()).isEmpty());
            assertTrue(auth.login(username, password).isEmpty());
        } finally {
            try (var connection = dataSource.getConnection();
                 var delete = connection.prepareStatement("DELETE FROM users WHERE username = ?")) {
                delete.setString(1, username);
                delete.executeUpdate();
            }
        }
    }

    @Test
    void validatesProfileAndReplacesTheCurrentPassword() throws Exception {
        var dataSource = DatabaseConfig.fromEnvironment();
        var auth = new AuthService(new UserDao(dataSource), dataSource);
        String username = testUsername();
        String original = "OriginalPass1";
        String replacement = "ReplacementPass1";
        try {
            var account = register(auth, username, original);
            assertFalse(auth.updateProfile(account, " ", "0912345678"));
            assertFalse(auth.updateProfile(account, "Nguyễn Văn B", "abc"));
            assertTrue(auth.updateProfile(account, " Nguyễn Văn B ", "+84912345678"));
            assertEquals("Nguyễn Văn B", auth.profile(account).fullName());
            assertEquals("+84912345678", auth.profile(account).phone());
            assertFalse(auth.changePassword(account, "InvalidPass1", replacement, replacement));
            assertFalse(auth.changePassword(account, original, replacement, "DifferentPass1"));
            assertTrue(auth.changePassword(account, original, replacement, replacement));
            assertTrue(auth.login(username, original).isEmpty());
            assertEquals(account.version() + 1, auth.login(username, replacement).orElseThrow().version());
            assertThrows(SecurityException.class, () -> auth.updateProfile(account, "Stale", "0912345678"));
        } finally {
            deleteUsers(dataSource, username);
        }
    }

    @Test
    void managesDistinctAccountGroupsAndRevokesSessionsWhenLockingOrResetting() throws Exception {
        var dataSource = DatabaseConfig.fromEnvironment();
        var auth = new AuthService(new UserDao(dataSource), dataSource);
        String adminName = testUsername();
        String customerName = testUsername();
        String staffName = testUsername();
        String original = "OriginalPass1";
        String temporary = "TemporaryPass1";
        String replacement = "ReplacementPass1";
        try (var connection = dataSource.getConnection()) {
            var admin = promoteFixture(auth, connection, adminName, original);
            var customer = register(auth, customerName, original);
            assertThrows(SecurityException.class, () -> auth.createEmployee(customer, staffName, original, original,
                    "Nhân viên", "0912345678"));
            assertEquals(AuthService.Registration.CREATED, auth.createEmployee(admin, staffName, original, original,
                    "Nhân viên", "0912345678"));
            var staff = auth.login(staffName, original).orElseThrow();
            assertEquals(Role.STAFF, staff.role());
            assertEquals(customer.id(), auth.searchAccounts(false, customerName, 1).get(0).id());
            assertTrue(auth.searchAccounts(true, customerName, 1).isEmpty());
            assertTrue(auth.searchAccounts(false, "%", 1).stream().noneMatch(account -> account.id() == customer.id()));
            assertEquals(staff.id(), auth.searchAccounts(true, staffName, 1).get(0).id());
            assertTrue(auth.managedAccount(false, staff.id()).isEmpty());
            assertEquals(Change.NOT_FOUND, manage(auth, admin, true, customer.id(), Action.TO_ADMIN));
            assertEquals(Change.UPDATED, manage(auth, admin, false, customer.id(), Action.LOCK));
            assertTrue(auth.activeAccount(customer.id()).isEmpty());
            assertEquals(Change.UPDATED, manage(auth, admin, false, customer.id(), Action.UNLOCK));
            assertTrue(auth.activeAccount(customer.id()).orElseThrow().version() > customer.version());
            assertEquals(Change.UPDATED, auth.manageAccount(admin, true, staff.id(), Action.EDIT,
                    "Tên đã sửa", "0987654321", null, null));
            assertEquals("Tên đã sửa", auth.managedAccount(true, staff.id()).orElseThrow().fullName());
            assertEquals(Change.INVALID, auth.manageAccount(admin, true, staff.id(), Action.RESET,
                    null, null, original, original));
            assertEquals(Change.UPDATED, auth.manageAccount(admin, true, staff.id(), Action.RESET,
                    null, null, temporary, temporary));
            assertTrue(auth.login(staffName, original).isEmpty());
            var reset = auth.login(staffName, temporary).orElseThrow();
            assertTrue(reset.mustChangePassword());
            assertEquals(staff.version() + 1, reset.version());
            assertFalse(auth.changePassword(reset, temporary, temporary, temporary));
            assertTrue(auth.changePassword(reset, temporary, replacement, replacement));
            assertTrue(auth.login(staffName, temporary).isEmpty());
            assertFalse(auth.login(staffName, replacement).orElseThrow().mustChangePassword());
            assertEquals(Change.UPDATED, manage(auth, admin, true, staff.id(), Action.TO_ADMIN));
            assertEquals(Role.ADMIN, auth.activeAccount(staff.id()).orElseThrow().role());
            assertEquals(Change.UPDATED, manage(auth, admin, true, staff.id(), Action.TO_STAFF));
            assertEquals(Role.STAFF, auth.activeAccount(staff.id()).orElseThrow().role());
        } finally {
            deleteUsers(dataSource, adminName, customerName, staffName);
        }
    }

    @Test
    void simultaneousAdminLockAndDemotionAllowOnlyOneChange() throws Exception {
        var dataSource = DatabaseConfig.fromEnvironment();
        var auth = new AuthService(new UserDao(dataSource), dataSource);
        String firstName = testUsername();
        String secondName = testUsername();
        var executor = Executors.newFixedThreadPool(2);
        try (var connection = dataSource.getConnection()) {
            var first = promoteFixture(auth, connection, firstName, "OriginalPass1");
            var second = promoteFixture(auth, connection, secondName, "OriginalPass1");
            assertEquals(Change.PROTECTED, manage(auth, first, true, first.id(), Action.LOCK));
            assertEquals(Change.PROTECTED, manage(auth, first, true, first.id(), Action.TO_STAFF));
            var ready = new CountDownLatch(2);
            var start = new CountDownLatch(1);
            var lock = executor.submit(() -> {
                ready.countDown();
                start.await();
                return tryManage(auth, first, second.id(), Action.LOCK);
            });
            var demote = executor.submit(() -> {
                ready.countDown();
                start.await();
                return tryManage(auth, second, first.id(), Action.TO_STAFF);
            });
            assertTrue(ready.await(5, TimeUnit.SECONDS));
            start.countDown();
            assertEquals(1, (lock.get(10, TimeUnit.SECONDS) ? 1 : 0) + (demote.get(10, TimeUnit.SECONDS) ? 1 : 0));
            boolean firstActive = auth.activeAccount(first.id()).filter(account -> account.role() == Role.ADMIN).isPresent();
            boolean secondActive = auth.activeAccount(second.id()).filter(account -> account.role() == Role.ADMIN).isPresent();
            assertNotEquals(firstActive, secondActive);
        } finally {
            executor.shutdownNow();
            deleteUsers(dataSource, firstName, secondName);
        }
    }

    private static String testUsername() {
        return "qa_" + UUID.randomUUID().toString().replace("-", "").substring(0, 20);
    }

    private static UserDao.SessionAccount register(AuthService auth, String username, String password) throws Exception {
        assertEquals(AuthService.Registration.CREATED,
                auth.register(username, password, password, "Nguyễn Văn A", "0912345678"));
        return auth.login(username, password).orElseThrow();
    }

    private static UserDao.SessionAccount promoteFixture(AuthService auth, Connection connection,
                                                         String username, String password) throws Exception {
        var account = register(auth, username, password);
        try (var update = connection.prepareStatement("UPDATE users SET role = 'ADMIN' WHERE id = ?")) {
            update.setLong(1, account.id());
            assertEquals(1, update.executeUpdate());
        }
        return auth.activeAccount(account.id()).orElseThrow();
    }

    private static Change manage(AuthService auth, UserDao.SessionAccount actor, boolean employees, long id,
                                 Action action) throws Exception {
        return auth.manageAccount(actor, employees, id, action, null, null, null, null);
    }

    private static boolean tryManage(AuthService auth, UserDao.SessionAccount actor, long target, Action action)
            throws Exception {
        try {
            return manage(auth, actor, true, target, action) == Change.UPDATED;
        } catch (SecurityException exception) {
            return false;
        }
    }

    private static void deleteUsers(DataSource dataSource, String... usernames) throws Exception {
        try (var connection = dataSource.getConnection();
             var delete = connection.prepareStatement("DELETE FROM users WHERE username = ?")) {
            for (String username : usernames) {
                delete.setString(1, username);
                delete.addBatch();
            }
            delete.executeBatch();
        }
    }
}
