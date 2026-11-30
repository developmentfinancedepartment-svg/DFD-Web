package com.logic.springjwt.security.services;

import com.logic.springjwt.models.SecurityModel.User;
import com.logic.springjwt.models.SecurityModel.UserRole;
import com.logic.springjwt.repository.Securityrepo.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PasswordRecoveryServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private LoginAttemptService loginAttemptService;

    @Mock
    private AuditLogService auditLogService;

    private PasswordRecoveryService recoveryService;

    private User sampleUser;

    @BeforeEach
    void setUp() {
        recoveryService = new PasswordRecoveryService(
                userRepository,
                passwordEncoder,
                loginAttemptService,
                auditLogService,
                null // null mailSender for test
        );
        ReflectionTestUtils.setField(recoveryService, "masterRecoveryKey", "TEST-MASTER-KEY-2026");

        sampleUser = new User("uid-100", "admin", "admin@dfd.gov.lk", "$2a$10$oldhashedpassword", UserRole.ROLE_ADMIN, true);
    }

    @Test
    void testRequestOtpReturnsUniformResponseForExistingUser() {
        when(userRepository.findUserByUsername("admin")).thenReturn(Optional.of(sampleUser));

        PasswordRecoveryService.RequestOtpResult result = recoveryService.requestOtp("admin", "127.0.0.1", "JUnit");

        assertTrue(result.isSuccess());
        assertFalse(result.isRateLimited());
        assertEquals(PasswordRecoveryService.UNIFORM_OTP_DISPATCH_MESSAGE, result.getMessage());
        verify(auditLogService).record(eq("admin"), eq("PASSWORD_RESET_REQUESTED"), any(), any(), any(), any(), eq("SUCCESS"));
    }

    @Test
    void testRequestOtpReturnsUniformResponseForNonExistentUser() {
        when(userRepository.findUserByUsername("ghost")).thenReturn(Optional.empty());
        when(userRepository.findByEmail("ghost")).thenReturn(Optional.empty());

        PasswordRecoveryService.RequestOtpResult result = recoveryService.requestOtp("ghost", "127.0.0.1", "JUnit");

        assertTrue(result.isSuccess());
        assertFalse(result.isRateLimited());
        assertEquals(PasswordRecoveryService.UNIFORM_OTP_DISPATCH_MESSAGE, result.getMessage());
        verify(auditLogService).record(eq("ghost"), eq("PASSWORD_RESET_REQUESTED"), any(), any(), any(), any(), eq("WARNING"));
    }

    @Test
    void testRequestOtpRateLimitingBlocksAfterThreeRequests() {
        when(userRepository.findUserByUsername("rate-test")).thenReturn(Optional.of(sampleUser));

        // 3 allowed requests
        recoveryService.requestOtp("rate-test", "192.168.1.50", "JUnit");
        recoveryService.requestOtp("rate-test", "192.168.1.50", "JUnit");
        recoveryService.requestOtp("rate-test", "192.168.1.50", "JUnit");

        // 4th request must be rate limited
        PasswordRecoveryService.RequestOtpResult blocked = recoveryService.requestOtp("rate-test", "192.168.1.50", "JUnit");
        assertTrue(blocked.isRateLimited());
        assertFalse(blocked.isSuccess());
        assertTrue(blocked.getRemainingSeconds() > 0);
        assertTrue(blocked.getMessage().contains("Too many password reset requests"));
    }

    @Test
    void testResetPasswordRejectsWeakPasswords() {
        PasswordRecoveryService.ResetPasswordResult result = recoveryService.resetPassword(
                "admin", "123456", "weakpass", "127.0.0.1", "JUnit"
        );

        assertFalse(result.isSuccess());
        assertTrue(result.getMessage().contains("at least 8 characters long"));
    }

    @Test
    void testResetPasswordEmergencyMasterKeyBypassesOtp() {
        when(userRepository.findUserByUsername("admin")).thenReturn(Optional.of(sampleUser));
        when(passwordEncoder.encode(anyString())).thenReturn("$2a$10$newhashedpassword");

        PasswordRecoveryService.ResetPasswordResult result = recoveryService.resetPassword(
                "admin", "TEST-MASTER-KEY-2026", "SecureP@ssw0rd2026!", "127.0.0.1", "JUnit"
        );

        assertTrue(result.isSuccess());
        assertEquals("Password has been successfully reset. You may now log in with your new credentials.", result.getMessage());
        verify(userRepository).save(sampleUser);
        verify(loginAttemptService).resetAttempts("admin", "127.0.0.1");
        verify(auditLogService).record(eq("admin"), eq("PASSWORD_RESET_SUCCESS"), any(), any(), any(), any(), eq("SUCCESS"));
    }

    @Test
    void testResetPasswordFailsWithWrongOtp() {
        when(userRepository.findUserByUsername("admin")).thenReturn(Optional.of(sampleUser));
        recoveryService.requestOtp("admin", "127.0.0.1", "JUnit");

        PasswordRecoveryService.ResetPasswordResult result = recoveryService.resetPassword(
                "admin", "000000", "SecureP@ssw0rd2026!", "127.0.0.1", "JUnit"
        );

        assertFalse(result.isSuccess());
        assertTrue(result.getMessage().contains("Invalid verification code"));
        verify(userRepository, never()).save(any());
    }
}
