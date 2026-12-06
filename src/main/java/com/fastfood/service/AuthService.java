package com.fastfood.service;

import com.fastfood.dao.UserDao;
import com.fastfood.dao.UserDao.Account;
import com.fastfood.dao.UserDao.SessionAccount;
import com.fastfood.model.Role;
import org.mindrot.jbcrypt.BCrypt;

import javax.sql.DataSource;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.regex.Pattern;

public final class AuthService {
    public static final int ACCOUNT_PAGE_SIZE = 20;
    private static final Pattern USERNAME = Pattern.compile("[a-zA-Z0-9_]{3,32}");
    private static final Pattern PHONE = Pattern.compile("\\+?[0-9]{9,15}");
    private static final String DUMMY_HASH = BCrypt.hashpw("unused", BCrypt.gensalt());

    private final UserDao users;
    private final DataSource dataSource;

    public AuthService(UserDao users, DataSource dataSource) {
        this.users = users;
        this.dataSource = dataSource;
    }

    public Registration register(String username, String password, String confirmation,
                                 String fullName, String phone) throws SQLException {
        if (!validUsername(username) || !confirmedPassword(password, confirmation) || !validContact(fullName, phone)) {
            return Registration.INVALID;
        }

        String hash = hash(password);
        boolean created = users.createCustomer(normalizeUsername(username), hash, fullName.strip(), phone.strip());
        return created ? Registration.CREATED : Registration.DUPLICATE;
    }

    public Optional<SessionAccount> login(String username, String password) throws SQLException {
        if (!validUsername(username) || !validPassword(password)) {
            return Optional.empty();
        }
        var credentials = users.findActiveCredentials(normalizeUsername(username));
        String hash = credentials.map(UserDao.Credentials::passwordHash).orElse(DUMMY_HASH);
        if (!BCrypt.checkpw(password, hash)) {
            return Optional.empty();
        }
        return credentials.map(UserDao.Credentials::account);
    }

    public Optional<SessionAccount> activeAccount(long userId) throws SQLException {
        return users.findActiveAccount(userId);
    }

    public Account profile(SessionAccount actor) throws SQLException {
        try (var connection = dataSource.getConnection()) {
            return users.find(connection, actor.id(), false).orElseThrow(SecurityException::new);
        }
    }

    public boolean updateProfile(SessionAccount actor, String name, String phone) throws SQLException {
        if (!validContact(name, phone)) {
            return false;
        }
        return JdbcTransaction.run(dataSource, connection -> {
            requireCurrent(connection, actor);
            users.updateContact(connection, actor.id(), name.strip(), phone.strip());
            return true;
        });
    }

    public boolean changePassword(SessionAccount actor, String current, String password, String confirmation)
            throws SQLException {
        if (!validPassword(current) || !confirmedPassword(password, confirmation) || current.equals(password)) {
            return false;
        }
        return JdbcTransaction.run(dataSource, connection -> {
            var credentials = requireCurrent(connection, actor);
            if (!BCrypt.checkpw(current, credentials.passwordHash())) {
                return false;
            }
            users.updatePassword(connection, actor.id(), hash(password), false);
            return true;
        });
    }

    public List<Account> searchAccounts(boolean employees, String query, int page) throws SQLException {
        return users.search(employees, query, ACCOUNT_PAGE_SIZE + 1, (long) (page - 1) * ACCOUNT_PAGE_SIZE);
    }

    public Optional<Account> managedAccount(boolean employees, long id) throws SQLException {
        try (var connection = dataSource.getConnection()) {
            return users.find(connection, id, false).filter(account -> inGroup(account, employees));
        }
    }

    public Registration createEmployee(SessionAccount actor, String username, String password, String confirmation,
                                       String name, String phone) throws SQLException {
        if (!validUsername(username) || !confirmedPassword(password, confirmation) || !validContact(name, phone)) {
            return Registration.INVALID;
        }
        String hash = hash(password);
        return JdbcTransaction.run(dataSource, Connection.TRANSACTION_READ_COMMITTED, connection -> {
            requireAdmin(connection, actor);
            boolean created = users.create(connection, normalizeUsername(username), hash, name.strip(),
                    phone.strip(), Role.STAFF);
            return created ? Registration.CREATED : Registration.DUPLICATE;
        });
    }

    public Change manageAccount(SessionAccount actor, boolean employees, long id, Action action,
                                String name, String phone, String password, String confirmation) throws SQLException {
        if (!employees && action != Action.LOCK && action != Action.UNLOCK) {
            throw new SecurityException();
        }
        if (action == Action.EDIT && !validContact(name, phone)
                || action == Action.RESET && !confirmedPassword(password, confirmation)) {
            return Change.INVALID;
        }
        return JdbcTransaction.run(dataSource, Connection.TRANSACTION_READ_COMMITTED, connection -> {
            var admins = requireAdmin(connection, actor);
            var target = users.find(connection, id, true).filter(account -> inGroup(account, employees)).orElse(null);
            if (target == null) {
                return Change.NOT_FOUND;
            }
            if (action == Action.LOCK || action == Action.TO_STAFF) {
                if (actor.id() == id || target.role() == Role.ADMIN && !target.locked() && admins.size() == 1) {
                    return Change.PROTECTED;
                }
            }
            switch (action) {
                case EDIT -> users.updateContact(connection, id, name.strip(), phone.strip());
                case LOCK, UNLOCK -> {
                    boolean locked = action == Action.LOCK;
                    if (target.locked() != locked) {
                        users.updateLocked(connection, id, locked);
                    }
                }
                case RESET -> {
                    if (BCrypt.checkpw(password, users.passwordHash(connection, id))) {
                        return Change.INVALID;
                    }
                    users.updatePassword(connection, id, hash(password), true);
                }
                case TO_STAFF -> users.updateRole(connection, id, Role.STAFF);
                case TO_ADMIN -> users.updateRole(connection, id, Role.ADMIN);
            }
            return Change.UPDATED;
        });
    }

    private UserDao.Credentials requireCurrent(Connection connection, SessionAccount actor) throws SQLException {
        return users.lockActiveCredentials(connection, actor.id())
                .filter(user -> user.account().version() == actor.version()).orElseThrow(SecurityException::new);
    }

    private List<SessionAccount> requireAdmin(Connection connection, SessionAccount actor) throws SQLException {
        // Lock active Admin rows in ID order at READ COMMITTED to avoid gap locks during role changes.
        var admins = users.lockActiveAdmins(connection);
        if (admins.stream().noneMatch(admin -> admin.id() == actor.id() && admin.version() == actor.version()
                && !admin.mustChangePassword())) {
            throw new SecurityException();
        }
        return admins;
    }

    private static boolean inGroup(Account account, boolean employees) {
        return employees == (account.role() != Role.CUSTOMER);
    }

    private static boolean validContact(String name, String phone) {
        return name != null && !name.isBlank() && name.strip().length() <= 100
                && phone != null && PHONE.matcher(phone.strip()).matches();
    }

    private static boolean confirmedPassword(String password, String confirmation) {
        return validPassword(password) && password.equals(confirmation);
    }

    private static String hash(String password) {
        return BCrypt.hashpw(password, BCrypt.gensalt());
    }

    private static boolean validUsername(String username) {
        return username != null && USERNAME.matcher(username.strip()).matches();
    }

    private static String normalizeUsername(String username) {
        return username.strip().toLowerCase(Locale.ROOT);
    }

    private static boolean validPassword(String password) {
        return password != null && password.length() <= 72
                && password.codePointCount(0, password.length()) >= 8
                && !password.isBlank() && password.indexOf(0) < 0
                && password.getBytes(StandardCharsets.UTF_8).length <= 72;
    }

    public enum Registration {
        CREATED, INVALID, DUPLICATE
    }

    public enum Action {
        EDIT, LOCK, UNLOCK, RESET, TO_STAFF, TO_ADMIN
    }

    public enum Change {
        UPDATED, INVALID, NOT_FOUND, PROTECTED
    }
}
