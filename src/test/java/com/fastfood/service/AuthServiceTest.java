package com.fastfood.service;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AuthServiceTest {
    private final AuthService auth = new AuthService(null, null);

    @Test
    void rejectsInvalidRegistrationBeforeDatabaseAccess() throws Exception {
        assertInvalid("a", "ValidPwd1", "ValidPwd1", "Nguyễn Văn A", "0912345678");
        assertInvalid("customer", "ValidPwd1", "Different1", "Nguyễn Văn A", "0912345678");
        assertInvalid("customer", "ValidPwd1", "ValidPwd1", " ", "0912345678");
        assertInvalid("customer", "ValidPwd1", "ValidPwd1", "Nguyễn Văn A", "invalid");
        assertInvalid("customer", "short", "short", "Nguyễn Văn A", "0912345678");
        String tooLong = "ấ".repeat(25);
        assertInvalid("customer", tooLong, tooLong, "Nguyễn Văn A", "0912345678");
    }

    @Test
    void rejectsInvalidLoginBeforeDatabaseAccess() throws Exception {
        assertTrue(auth.login(null, "ValidPwd1").isEmpty());
        assertTrue(auth.login("customer", "short").isEmpty());
        assertTrue(auth.login("customer", "a".repeat(73)).isEmpty());
    }

    private void assertInvalid(String username, String password, String confirmation, String name, String phone)
            throws Exception {
        assertEquals(AuthService.Registration.INVALID,
                auth.register(username, password, confirmation, name, phone));
    }
}
