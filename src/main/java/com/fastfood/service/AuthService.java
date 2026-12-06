package com.fastfood.service;

import com.fastfood.dao.UserDao;
import com.fastfood.model.Role;
import org.mindrot.jbcrypt.BCrypt;

import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.util.Locale;
import java.util.Optional;
import java.util.regex.Pattern;

public final class AuthService {
    private static final Pattern USERNAME = Pattern.compile("[a-zA-Z0-9_]{3,32}");
    private static final Pattern PHONE = Pattern.compile("\\+?[0-9]{9,15}");
    private static final String DUMMY_HASH = BCrypt.hashpw("unused", BCrypt.gensalt());

    private final UserDao users;

    public AuthService(UserDao users) {
        this.users = users;
    }

    public Registration register(String username, String password, String confirmation,
                                 String fullName, String phone) throws SQLException {
        if (!validUsername(username) || !validPassword(password) || !password.equals(confirmation)
                || fullName == null || fullName.isBlank() || fullName.strip().length() > 100
                || phone == null || !PHONE.matcher(phone.strip()).matches()) {
            return Registration.INVALID;
        }

        String hash = BCrypt.hashpw(password, BCrypt.gensalt());
        boolean created = users.createCustomer(normalizeUsername(username), hash, fullName.strip(), phone.strip());
        return created ? Registration.CREATED : Registration.DUPLICATE;
    }

    public Optional<Identity> login(String username, String password) throws SQLException {
        if (!validUsername(username) || !validPassword(password)) {
            return Optional.empty();
        }
        var credentials = users.findActiveCredentials(normalizeUsername(username));
        String hash = credentials.map(UserDao.Credentials::passwordHash).orElse(DUMMY_HASH);
        if (!BCrypt.checkpw(password, hash)) {
            return Optional.empty();
        }
        return credentials.map(user -> new Identity(user.id(), user.role()));
    }

    public Optional<Role> activeRole(long userId) throws SQLException {
        return users.findActiveRole(userId);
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

    public record Identity(long id, Role role) {
    }
}
