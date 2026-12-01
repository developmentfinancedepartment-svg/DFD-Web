package com.logic.springjwt.security.services;

import com.logic.springjwt.DTO.SecurityDTO.CreateCmsUserRequest;
import com.logic.springjwt.DTO.SecurityDTO.UpdateCmsUserRequest;
import com.logic.springjwt.DTO.SecurityDTO.UserSummaryDTO;
import com.logic.springjwt.models.SecurityModel.User;
import com.logic.springjwt.models.SecurityModel.UserRole;
import com.logic.springjwt.repository.Securityrepo.UserRepository;
import jakarta.mail.Session;
import jakarta.mail.internet.MimeMessage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mail.MailSendException;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.Properties;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AdminUserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private AuditLogService auditLogService;

    @Mock
    private LoginAttemptService loginAttemptService;

    @Mock
    private RefreshTokenService refreshTokenService;

    @Mock
    private JavaMailSender mailSender;

    private AdminUserService adminUserService;

    @BeforeEach
    void setUp() {
        adminUserService = new AdminUserService(
                userRepository,
                passwordEncoder,
                auditLogService,
                loginAttemptService,
                refreshTokenService,
                mailSender
        );
        ReflectionTestUtils.setField(adminUserService, "mailUsername", "dfd.noreply@gmail.com");
        ReflectionTestUtils.setField(adminUserService, "mailPassword", "real-app-password-16");
        ReflectionTestUtils.setField(adminUserService, "mailFrom", "dfd.noreply@gmail.com");
        ReflectionTestUtils.setField(adminUserService, "mailFromName", "DFD CMS Portal");
        ReflectionTestUtils.setField(adminUserService, "cmsPortalUrl", "https://dfd.treasury.gov.lk/cms-dfd/#/login");
    }

    @Test
    void testCreateUserSetsMustChangePasswordDispatchesEmailAndLogsAudit() throws Exception {
        CreateCmsUserRequest req = new CreateCmsUserRequest();
        req.setFullName("Nimal Perera");
        req.setUsername("nimal.editor");
        req.setEmail("nimal@treasury.gov.lk");
        req.setRole("CONTENT_EDITOR");
        req.setTemporaryPassword("TempP@ss2026!");

        MimeMessage mimeMessage = new MimeMessage(Session.getInstance(new Properties()));
        when(userRepository.existsByUsername("nimal.editor")).thenReturn(false);
        when(userRepository.existsByEmail("nimal@treasury.gov.lk")).thenReturn(false);
        when(passwordEncoder.encode("TempP@ss2026!")).thenReturn("$2a$10$hashed");
        when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));
        when(mailSender.createMimeMessage()).thenReturn(mimeMessage);

        AdminUserService.UserOperationResult result = adminUserService.createUser(req, "admin", "127.0.0.1", "JUnit");

        assertNotNull(result.getUser());
        assertEquals("nimal.editor", result.getUser().getUsername());
        assertEquals("Nimal Perera", result.getUser().getFullName());
        assertEquals("CONTENT_EDITOR", result.getUser().getRole());
        assertTrue(result.getUser().isMustChangePassword());
        assertFalse(result.getUser().isEmailVerified());
        assertTrue(result.getUser().isActive());
        assertTrue(result.isEmailDispatched());

        verify(passwordEncoder, times(1)).encode("TempP@ss2026!");
        verify(mailSender, times(1)).send(mimeMessage);
        verify(auditLogService).record(eq("admin"), eq("USER_CREATED"), eq("USER"), anyString(), eq("127.0.0.1"), eq("JUnit"), eq("SUCCESS"));
    }

    @Test
    void testCreateUserThrowsOnMailSendExceptionSoTransactionRollsBack() {
        CreateCmsUserRequest req = new CreateCmsUserRequest();
        req.setFullName("Bounce Test");
        req.setUsername("bounce.user");
        req.setEmail("bounce@treasury.gov.lk");
        req.setRole("MEDIA_OFFICER");
        req.setTemporaryPassword("TempP@ss2026!");

        MimeMessage mimeMessage = new MimeMessage(Session.getInstance(new Properties()));
        when(userRepository.existsByUsername("bounce.user")).thenReturn(false);
        when(userRepository.existsByEmail("bounce@treasury.gov.lk")).thenReturn(false);
        when(passwordEncoder.encode("TempP@ss2026!")).thenReturn("$2a$10$hashed");
        when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));
        when(mailSender.createMimeMessage()).thenReturn(mimeMessage);
        doThrow(new MailSendException("550 5.1.1 User unknown")).when(mailSender).send(mimeMessage);

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () ->
                adminUserService.createUser(req, "admin", "127.0.0.1", "JUnit", "http://localhost:5174")
        );
        assertEquals(AdminUserService.EMAIL_DELIVERY_FAILED_MESSAGE, ex.getMessage());
        verify(auditLogService, never()).record(anyString(), eq("USER_CREATED"), anyString(), anyString(), anyString(), anyString(), anyString());
    }

    @Test
    void testVerifyEmailTokenActivatesAccountAndLogsAudit() {
        User user = new User("u4", "editor2", "editor2@treasury.gov.lk", "hash", UserRole.CONTENT_EDITOR, true);
        user.setEmailVerified(false);
        user.setVerificationToken("valid-token-123");
        user.setVerificationTokenExpiry(LocalDateTime.now().plusHours(12));

        when(userRepository.findByVerificationToken("valid-token-123")).thenReturn(Optional.of(user));
        when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

        UserSummaryDTO dto = adminUserService.verifyEmailToken("valid-token-123", "127.0.0.1", "JUnit");

        assertTrue(dto.isEmailVerified());
        assertNull(user.getVerificationToken());
        assertNull(user.getVerificationTokenExpiry());
        verify(auditLogService).record(eq("editor2"), eq("EMAIL_VERIFIED"), eq("AUTH"), anyString(), eq("127.0.0.1"), eq("JUnit"), eq("SUCCESS"));
    }

    @Test
    void testVerifyEmailTokenRejectsExpiredToken() {
        User user = new User("u5", "editor3", "editor3@treasury.gov.lk", "hash", UserRole.CONTENT_EDITOR, true);
        user.setEmailVerified(false);
        user.setVerificationToken("expired-token");
        user.setVerificationTokenExpiry(LocalDateTime.now().minusMinutes(5));

        when(userRepository.findByVerificationToken("expired-token")).thenReturn(Optional.of(user));

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () ->
                adminUserService.verifyEmailToken("expired-token", "127.0.0.1", "JUnit")
        );
        assertTrue(ex.getMessage().toLowerCase().contains("expired"));
    }

    @Test
    void testResendVerificationEmailDispatchesFreshLinkForUnverifiedUser() {
        User user = new User("u6", "media2", "media2@treasury.gov.lk", "hash", UserRole.MEDIA_OFFICER, true);
        user.setEmailVerified(false);
        MimeMessage mimeMessage = new MimeMessage(Session.getInstance(new Properties()));

        when(userRepository.findByUserId("u6")).thenReturn(Optional.of(user));
        when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));
        when(mailSender.createMimeMessage()).thenReturn(mimeMessage);

        AdminUserService.UserOperationResult res = adminUserService.resendVerificationEmail(
                "u6", "admin", "127.0.0.1", "JUnit", "http://localhost:5174"
        );

        assertTrue(res.isEmailDispatched());
        assertNotNull(user.getVerificationToken());
        verify(mailSender, times(1)).send(mimeMessage);
        verify(auditLogService).record(eq("admin"), eq("VERIFICATION_EMAIL_RESENT"), eq("USER"), anyString(), eq("127.0.0.1"), eq("JUnit"), eq("SUCCESS"));
    }

    @Test
    void testDeleteUnverifiedUserRemovesAccountAndLogsInvitationRevoked() {
        User user = new User("u7", "mistyped.user", "typo@treasury.gov.lk", "hash", UserRole.CONTENT_EDITOR, true);
        user.setFullName("Mistyped Officer");
        user.setEmailVerified(false);

        when(userRepository.findByUserId("u7")).thenReturn(Optional.of(user));

        UserSummaryDTO deleted = adminUserService.deleteUnverifiedUser("u7", "admin", "127.0.0.1", "JUnit");

        assertEquals("mistyped.user", deleted.getUsername());
        verify(refreshTokenService).deleteByUserId("u7");
        verify(loginAttemptService).resetAttempts("mistyped.user", null);
        verify(userRepository).delete(user);
        verify(auditLogService).record(eq("admin"), eq("USER_INVITATION_REVOKED"), eq("USER"), anyString(), eq("127.0.0.1"), eq("JUnit"), eq("SUCCESS"));
    }

    @Test
    void testDeleteUnverifiedUserBlocksDeletingVerifiedAccount() {
        User verifiedUser = new User("u8", "verified.user", "real@treasury.gov.lk", "hash", UserRole.CONTENT_EDITOR, true);
        verifiedUser.setEmailVerified(true);

        when(userRepository.findByUserId("u8")).thenReturn(Optional.of(verifiedUser));

        assertThrows(IllegalStateException.class, () ->
                adminUserService.deleteUnverifiedUser("u8", "admin", "127.0.0.1", "JUnit")
        );
        verify(userRepository, never()).delete(any());
    }

    @Test
    void testUpdateUserBlocksDeactivatingLastSuperAdmin() {
        User superAdmin = new User("u1", "admin", "admin@dfd.gov.lk", "pw", UserRole.SUPER_ADMIN, true);
        when(userRepository.findByUserId("u1")).thenReturn(Optional.of(superAdmin));
        when(userRepository.findAll()).thenReturn(List.of(superAdmin));

        UpdateCmsUserRequest req = new UpdateCmsUserRequest();
        req.setActive(false);

        assertThrows(IllegalStateException.class, () ->
                adminUserService.updateUser("u1", req, "admin", "127.0.0.1", "JUnit")
        );
        verify(userRepository, never()).save(any());
    }

    @Test
    void testResetUserPasswordForcesFirstLoginChangeClearsLockoutsAndEmailsUser() {
        User user = new User("u2", "media1", "media@dfd.gov.lk", "oldHash", UserRole.MEDIA_OFFICER, true);
        user.setMustChangePassword(false);
        MimeMessage mimeMessage = new MimeMessage(Session.getInstance(new Properties()));

        when(userRepository.findByUserId("u2")).thenReturn(Optional.of(user));
        when(passwordEncoder.encode("NewTemp@2026!")).thenReturn("newHash");
        when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));
        when(mailSender.createMimeMessage()).thenReturn(mimeMessage);

        AdminUserService.UserOperationResult result = adminUserService.resetUserPassword(
                "u2", "NewTemp@2026!", "admin", "127.0.0.1", "JUnit"
        );

        assertTrue(result.getUser().isMustChangePassword());
        assertTrue(result.isEmailDispatched());
        verify(loginAttemptService).resetAttempts("media1", null);
        verify(refreshTokenService).deleteByUserId("u2");
        verify(mailSender).send(mimeMessage);
        verify(auditLogService).record(eq("admin"), eq("ADMIN_PASSWORD_RESET"), eq("USER"), anyString(), eq("127.0.0.1"), eq("JUnit"), eq("SUCCESS"));
    }

    @Test
    void testChangeInitialPasswordUpdatesHashClearsFlagAndLogsAudit() {
        User user = new User("u3", "editor1", "editor1@dfd.gov.lk", "tempHash", UserRole.CONTENT_EDITOR, true);
        user.setMustChangePassword(true);

        when(userRepository.findByUserId("u3")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("TempP@ss1!", "tempHash")).thenReturn(true);
        when(passwordEncoder.matches("Perm@Pass2026!", "tempHash")).thenReturn(false);
        when(passwordEncoder.encode("Perm@Pass2026!")).thenReturn("permHash");
        when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

        User updated = adminUserService.changeInitialPassword("u3", "TempP@ss1!", "Perm@Pass2026!", "127.0.0.1", "JUnit");

        assertFalse(updated.isMustChangePassword());
        assertEquals("permHash", updated.getPassword());
        verify(auditLogService).record(eq("editor1"), eq("FIRST_LOGIN_PASSWORD_CHANGED"), eq("AUTH"), anyString(), eq("127.0.0.1"), eq("JUnit"), eq("SUCCESS"));
    }

    @Test
    void testChangeInitialPasswordRejectsSamePassword() {
        User user = new User("u3", "editor1", "editor1@dfd.gov.lk", "tempHash", UserRole.CONTENT_EDITOR, true);
        when(userRepository.findByUserId("u3")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("TempP@ss1!", "tempHash")).thenReturn(true);

        assertThrows(IllegalArgumentException.class, () ->
                adminUserService.changeInitialPassword("u3", "TempP@ss1!", "TempP@ss1!", "127.0.0.1", "JUnit")
        );
    }

    @Test
    void testUserRoleCanonicalPermissions() {
        assertTrue(UserRole.SUPER_ADMIN.permissions().contains("users:manage"));
        assertTrue(UserRole.SUPER_ADMIN.permissions().contains("audit:view"));
        assertFalse(UserRole.CONTENT_ADMIN.permissions().contains("users:manage"));
        assertTrue(UserRole.CONTENT_ADMIN.permissions().contains("publications:delete"));
        assertFalse(UserRole.CONTENT_EDITOR.permissions().contains("publications:delete"));
        assertFalse(UserRole.CONTENT_EDITOR.permissions().contains("team:write"));
        assertFalse(UserRole.MEDIA_OFFICER.permissions().contains("publications:write"));
        assertTrue(UserRole.MEDIA_OFFICER.permissions().contains("gallery:write"));
        assertTrue(UserRole.MEDIA_OFFICER.permissions().contains("news:write"));
    }
}
