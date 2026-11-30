package com.logic.springjwt.security.services;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class LoginAttemptServiceTest {

    private LoginAttemptService loginAttemptService;

    @BeforeEach
    void setUp() {
        loginAttemptService = new LoginAttemptService();
    }

    @Test
    void testInitialStateNotBlocked() {
        assertFalse(loginAttemptService.isBlocked("admin", "192.168.1.100"));
        assertEquals(5, loginAttemptService.getRemainingAttempts("admin", "192.168.1.100"));
        assertEquals(0, loginAttemptService.getRemainingLockoutSeconds("admin", "192.168.1.100"));
    }

    @Test
    void testFailedAttemptsTracking() {
        loginAttemptService.recordFailedAttempt("admin", "192.168.1.100");
        assertEquals(4, loginAttemptService.getRemainingAttempts("admin", "192.168.1.100"));
        assertFalse(loginAttemptService.isBlocked("admin", "192.168.1.100"));

        loginAttemptService.recordFailedAttempt("admin", "192.168.1.100");
        assertEquals(3, loginAttemptService.getRemainingAttempts("admin", "192.168.1.100"));

        loginAttemptService.recordFailedAttempt("admin", "192.168.1.100");
        assertEquals(2, loginAttemptService.getRemainingAttempts("admin", "192.168.1.100"));

        loginAttemptService.recordFailedAttempt("admin", "192.168.1.100");
        assertEquals(1, loginAttemptService.getRemainingAttempts("admin", "192.168.1.100"));
    }

    @Test
    void testLockoutAfterFiveConsecutiveFailures() {
        for (int i = 0; i < 5; i++) {
            loginAttemptService.recordFailedAttempt("targetUser", "10.0.0.1");
        }

        assertTrue(loginAttemptService.isBlocked("targetUser", "10.0.0.1"));
        assertEquals(0, loginAttemptService.getRemainingAttempts("targetUser", "10.0.0.1"));

        long remainingSec = loginAttemptService.getRemainingLockoutSeconds("targetUser", "10.0.0.1");
        assertTrue(remainingSec > 890 && remainingSec <= 900, "Lockout should be approximately 900 seconds (15 min)");
    }

    @Test
    void testResetAttemptsOnSuccess() {
        for (int i = 0; i < 3; i++) {
            loginAttemptService.recordFailedAttempt("admin", "192.168.1.1");
        }
        assertEquals(2, loginAttemptService.getRemainingAttempts("admin", "192.168.1.1"));

        loginAttemptService.resetAttempts("admin", "192.168.1.1");
        assertEquals(5, loginAttemptService.getRemainingAttempts("admin", "192.168.1.1"));
        assertFalse(loginAttemptService.isBlocked("admin", "192.168.1.1"));
    }

    @Test
    void testIpLockoutBlocksDifferentUsernameFromSameIp() {
        for (int i = 0; i < 5; i++) {
            loginAttemptService.recordFailedAttempt("user" + i, "203.0.113.50");
        }

        // The IP itself is locked
        assertTrue(loginAttemptService.isBlocked("anyOtherUser", "203.0.113.50"));
    }
}
