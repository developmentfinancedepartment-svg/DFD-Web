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
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;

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
        assertTrue(result.getUser().isActive());
        assertTrue(result.isEmailDispatched());

        verify(mailSender, times(1)).send(mimeMessage);
        verify(auditLogService).record(eq("admin"), eq("USER_CREATED"), eq("USER"), anyString(), eq("127.0.0.1"), eq("JUnit"), eq("SUCCESS"));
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
