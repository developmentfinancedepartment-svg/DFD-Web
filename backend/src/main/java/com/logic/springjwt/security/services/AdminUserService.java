package com.logic.springjwt.security.services;

import com.logic.springjwt.DTO.SecurityDTO.CreateCmsUserRequest;
import com.logic.springjwt.DTO.SecurityDTO.UpdateCmsUserRequest;
import com.logic.springjwt.DTO.SecurityDTO.UserSummaryDTO;
import com.logic.springjwt.models.SecurityModel.User;
import com.logic.springjwt.models.SecurityModel.UserRole;
import com.logic.springjwt.repository.Securityrepo.UserRepository;
import jakarta.mail.internet.MimeMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.util.HtmlUtils;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import java.util.regex.Pattern;

@Service
public class AdminUserService {

    private static final Logger LOGGER = LoggerFactory.getLogger(AdminUserService.class);

    // Min 8 chars, >= 1 uppercase, >= 1 lowercase, >= 1 digit, >= 1 special char
    private static final Pattern STRONG_PASSWORD_PATTERN = Pattern.compile(
            "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[!@#$%^&*()_+\\-=\\[\\]{};':\"\\\\|,.<>\\/?]).{8,}$"
    );

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuditLogService auditLogService;
    private final LoginAttemptService loginAttemptService;
    private final RefreshTokenService refreshTokenService;
    private final JavaMailSender mailSender;

    @Value("${spring.mail.username:}")
    private String mailUsername;

    @Value("${spring.mail.password:}")
    private String mailPassword;

    @Value("${dfd.mail.from:${spring.mail.username:}}")
    private String mailFrom;

    @Value("${dfd.mail.from-name:DFD CMS Portal}")
    private String mailFromName;

    @Value("${dfd.portal.cms-url:https://dfd.treasury.gov.lk/cms-dfd/#/login}")
    private String cmsPortalUrl;

    public static class UserOperationResult {
        private final UserSummaryDTO user;
        private final boolean emailDispatched;

        public UserOperationResult(UserSummaryDTO user, boolean emailDispatched) {
            this.user = user;
            this.emailDispatched = emailDispatched;
        }

        public UserSummaryDTO getUser() {
            return user;
        }

        public boolean isEmailDispatched() {
            return emailDispatched;
        }
    }

    public AdminUserService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            AuditLogService auditLogService,
            LoginAttemptService loginAttemptService,
            RefreshTokenService refreshTokenService,
            @Autowired(required = false) JavaMailSender mailSender
    ) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.auditLogService = auditLogService;
        this.loginAttemptService = loginAttemptService;
        this.refreshTokenService = refreshTokenService;
        this.mailSender = mailSender;
    }

    public boolean isStrongPassword(String password) {
        return password != null && STRONG_PASSWORD_PATTERN.matcher(password).matches();
    }

    public List<UserSummaryDTO> listAllUsers() {
        List<UserSummaryDTO> result = new ArrayList<>();
        userRepository.findAll().forEach(u -> result.add(UserSummaryDTO.from(u)));
        result.sort(Comparator
                .comparing((UserSummaryDTO u) -> "SUPER_ADMIN".equals(u.getRole()) ? 0 : 1)
                .thenComparing(u -> u.getUsername() != null ? u.getUsername().toLowerCase() : ""));
        return result;
    }

    @Transactional
    public UserOperationResult createUser(CreateCmsUserRequest request, String actorUsername, String clientIp, String userAgent) {
        String username = request.getUsername() != null ? request.getUsername().trim() : "";
        String fullName = request.getFullName() != null ? request.getFullName().trim() : "";
        String email = request.getEmail() != null ? request.getEmail().trim().toLowerCase() : "";
        String tempPassword = request.getTemporaryPassword();

        if (username.isEmpty() || fullName.isEmpty() || email.isEmpty()) {
            throw new IllegalArgumentException("Full name, username, and email are required.");
        }
        if (userRepository.existsByUsername(username)) {
            throw new IllegalArgumentException("Username '" + username + "' is already taken.");
        }
        if (userRepository.existsByEmail(email)) {
            throw new IllegalArgumentException("Email '" + email + "' is already registered to another account.");
        }
        if (!isStrongPassword(tempPassword)) {
            throw new IllegalArgumentException(
                    "Temporary password must be at least 8 characters and include uppercase, lowercase, a number, and a special character."
            );
        }

        UserRole role = UserRole.parseCmsRole(request.getRole());

        User user = new User();
        user.setUserId(UUID.randomUUID().toString());
        user.setUsername(username);
        user.setFullName(fullName);
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(tempPassword));
        user.setRole(role);
        user.setActive(true);
        user.setMustChangePassword(true);
        user.setCreatedAt(LocalDateTime.now());

        User saved = userRepository.save(user);

        boolean emailDispatched = sendOnboardingCredentialsEmail(saved, tempPassword, false);

        if (auditLogService != null) {
            auditLogService.record(
                    actorUsername,
                    "USER_CREATED",
                    "USER",
                    "Created CMS user '" + saved.getUsername() + "' (" + saved.getFullName() + ") with role "
                            + role.name() + ". Welcome email dispatched: " + emailDispatched,
                    clientIp,
                    userAgent,
                    "SUCCESS"
            );
        }

        return new UserOperationResult(UserSummaryDTO.from(saved), emailDispatched);
    }

    @Transactional
    public UserSummaryDTO updateUser(String userId, UpdateCmsUserRequest request, String actorUsername, String clientIp, String userAgent) {
        User user = userRepository.findByUserId(userId)
                .or(() -> userRepository.findById(userId))
                .orElseThrow(() -> new IllegalArgumentException("User not found with id: " + userId));

        UserRole currentCanonicalRole = user.getRole() != null ? user.getRole().canonical() : UserRole.MEDIA_OFFICER;
        UserRole targetRole = currentCanonicalRole;
        if (request.getRole() != null && !request.getRole().isBlank()) {
            targetRole = UserRole.parseCmsRole(request.getRole());
        }
        boolean targetActive = request.getActive() != null ? request.getActive() : user.isActive();

        // Guard: Never allow deactivating or demoting the last active SUPER_ADMIN
        if (currentCanonicalRole == UserRole.SUPER_ADMIN && user.isActive()) {
            boolean demoting = targetRole != UserRole.SUPER_ADMIN;
            boolean deactivating = !targetActive;
            if ((demoting || deactivating) && countActiveSuperAdmins() <= 1) {
                throw new IllegalStateException(
                        "Cannot demote or deactivate the last active Super Admin account."
                );
            }
        }

        if (request.getFullName() != null && !request.getFullName().isBlank()) {
            user.setFullName(request.getFullName().trim());
        }

        if (request.getEmail() != null && !request.getEmail().isBlank()) {
            String newEmail = request.getEmail().trim().toLowerCase();
            if (!newEmail.equalsIgnoreCase(user.getEmail()) && userRepository.existsByEmail(newEmail)) {
                throw new IllegalArgumentException("Email '" + newEmail + "' is already in use.");
            }
            user.setEmail(newEmail);
        }

        user.setRole(targetRole);
        user.setActive(targetActive);

        User saved = userRepository.save(user);

        // Revoke active refresh tokens if account was suspended/deactivated
        if (!targetActive && refreshTokenService != null) {
            refreshTokenService.deleteByUserId(saved.getUserId());
        }

        if (auditLogService != null) {
            auditLogService.record(
                    actorUsername,
                    "USER_UPDATED",
                    "USER",
                    "Updated CMS user '" + saved.getUsername() + "' -> role=" + targetRole.name()
                            + ", active=" + saved.isActive() + ", email=" + saved.getEmail(),
                    clientIp,
                    userAgent,
                    "SUCCESS"
            );
        }

        return UserSummaryDTO.from(saved);
    }

    @Transactional
    public UserOperationResult resetUserPassword(String userId, String newTemporaryPassword, String actorUsername, String clientIp, String userAgent) {
        User user = userRepository.findByUserId(userId)
                .or(() -> userRepository.findById(userId))
                .orElseThrow(() -> new IllegalArgumentException("User not found with id: " + userId));

        if (!isStrongPassword(newTemporaryPassword)) {
            throw new IllegalArgumentException(
                    "Temporary password must be at least 8 characters and include uppercase, lowercase, a number, and a special character."
            );
        }

        user.setPassword(passwordEncoder.encode(newTemporaryPassword));
        user.setMustChangePassword(true);
        User saved = userRepository.save(user);

        // Clear brute-force lockouts & revoke existing refresh tokens
        if (loginAttemptService != null) {
            loginAttemptService.resetAttempts(saved.getUsername(), null);
        }
        if (refreshTokenService != null) {
            refreshTokenService.deleteByUserId(saved.getUserId());
        }

        boolean emailDispatched = sendOnboardingCredentialsEmail(saved, newTemporaryPassword, true);

        if (auditLogService != null) {
            auditLogService.record(
                    actorUsername,
                    "ADMIN_PASSWORD_RESET",
                    "USER",
                    "Super Admin reset temporary password for user '" + saved.getUsername()
                            + "' (mustChangePassword=true). Email dispatched: " + emailDispatched,
                    clientIp,
                    userAgent,
                    "SUCCESS"
            );
        }

        return new UserOperationResult(UserSummaryDTO.from(saved), emailDispatched);
    }

    @Transactional
    public User changeInitialPassword(String userId, String currentPassword, String newPassword, String clientIp, String userAgent) {
        User user = userRepository.findByUserId(userId)
                .or(() -> userRepository.findById(userId))
                .orElseThrow(() -> new IllegalArgumentException("Authenticated user account not found."));

        if (currentPassword == null || !passwordEncoder.matches(currentPassword, user.getPassword())) {
            throw new IllegalArgumentException("Current temporary password is incorrect.");
        }

        if (!isStrongPassword(newPassword)) {
            throw new IllegalArgumentException(
                    "New password must be at least 8 characters and include uppercase, lowercase, a number, and a special character."
            );
        }

        if (passwordEncoder.matches(newPassword, user.getPassword())) {
            throw new IllegalArgumentException("New password must be different from your current temporary password.");
        }

        user.setPassword(passwordEncoder.encode(newPassword));
        user.setMustChangePassword(false);
        User saved = userRepository.save(user);

        if (auditLogService != null) {
            auditLogService.record(
                    saved.getUsername(),
                    "FIRST_LOGIN_PASSWORD_CHANGED",
                    "AUTH",
                    "User replaced temporary password and activated permanent credentials.",
                    clientIp,
                    userAgent,
                    "SUCCESS"
            );
        }

        return saved;
    }

    private long countActiveSuperAdmins() {
        long count = 0;
        for (User u : userRepository.findAll()) {
            if (u.isActive() && u.getRole() != null && u.getRole().canonical() == UserRole.SUPER_ADMIN) {
                count++;
            }
        }
        return count;
    }

    private boolean isSmtpConfigured() {
        if (mailSender == null) {
            return false;
        }
        String u = mailUsername != null ? mailUsername.trim() : "";
        String p = mailPassword != null ? mailPassword.trim() : "";
        if (u.isEmpty() || p.isEmpty()) {
            return false;
        }
        return !"your-email@gmail.com".equalsIgnoreCase(u)
                && !"your-16-char-app-password".equalsIgnoreCase(p);
    }

    private boolean sendOnboardingCredentialsEmail(User user, String temporaryPassword, boolean isReset) {
        String roleDisplay = user.getRole() != null ? user.getRole().displayName() : "CMS User";
        String portalUrl = (cmsPortalUrl != null && !cmsPortalUrl.isBlank())
                ? cmsPortalUrl.trim()
                : "https://dfd.treasury.gov.lk/cms-dfd/#/login";

        // Console fallback log (safe for development/air-gapped treasury networks)
        LOGGER.info("[DFD CMS CREDENTIALS {}] User='{}' FullName='{}' Role='{}' Email='{}' TempPassword='{}' Portal='{}'",
                isReset ? "PASSWORD RESET" : "ONBOARDING",
                user.getUsername(), user.getFullName(), roleDisplay, user.getEmail(), temporaryPassword, portalUrl);

        if (user.getEmail() == null || user.getEmail().trim().isEmpty()) {
            LOGGER.warn("User '{}' has no email address; skipping credentials email.", user.getUsername());
            return false;
        }
        if (!isSmtpConfigured()) {
            LOGGER.warn("SMTP credentials not configured; credentials email skipped for '{}' (see server log fallback).", user.getEmail());
            return false;
        }

        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            String fromAddress = (mailFrom != null && !mailFrom.trim().isEmpty()) ? mailFrom.trim() : mailUsername.trim();
            String fromDisplayName = (mailFromName != null && !mailFromName.trim().isEmpty()) ? mailFromName.trim() : "DFD CMS Portal";
            helper.setFrom(fromAddress, fromDisplayName);
            helper.setTo(user.getEmail().trim());
            helper.setSubject(isReset
                    ? "DFD CMS Admin Portal - Temporary Password Reset"
                    : "Welcome to DFD CMS Admin Portal - Your Account Credentials");

            String safeFullName = HtmlUtils.htmlEscape(
                    user.getFullName() != null && !user.getFullName().isBlank() ? user.getFullName() : user.getUsername()
            );
            String safeUsername = HtmlUtils.htmlEscape(user.getUsername());
            String safeRole = HtmlUtils.htmlEscape(roleDisplay);
            String safeTempPass = HtmlUtils.htmlEscape(temporaryPassword);
            String safeUrl = HtmlUtils.htmlEscape(portalUrl);

            String heading = isReset ? "Temporary Password Reset" : "Welcome to the DFD CMS Admin Portal";
            String intro = isReset
                    ? "A Super Administrator has reset your DFD CMS Admin Portal password. Please sign in using the new temporary credentials below:"
                    : "Your administrative account for the Department of Development Finance CMS Portal has been provisioned. Please use the credentials below to sign in:";

            String html = "<div style=\"font-family:'Segoe UI',Arial,sans-serif;max-width:620px;margin:0 auto;padding:28px;border:1px solid #e2e8f0;border-radius:16px;background:#ffffff;\">"
                    + "<div style=\"border-bottom:3px solid #008795;padding-bottom:16px;margin-bottom:20px;\">"
                    + "<h2 style=\"color:#003842;margin:0;font-size:20px;\">Department of Development Finance</h2>"
                    + "<p style=\"color:#64748b;font-size:12px;margin:4px 0 0 0;\">Ministry of Finance, Planning and Economic Development • Sri Lanka</p>"
                    + "</div>"
                    + "<h3 style=\"color:#008795;margin:0 0 12px 0;font-size:17px;\">" + heading + "</h3>"
                    + "<p style=\"color:#334155;font-size:14px;line-height:1.6;\">Dear <strong>" + safeFullName + "</strong>,</p>"
                    + "<p style=\"color:#334155;font-size:14px;line-height:1.6;\">" + intro + "</p>"
                    + "<div style=\"background:#f8fafc;border:1px solid #cbd5e1;border-radius:12px;padding:18px;margin:20px 0;\">"
                    + "<table style=\"width:100%;border-collapse:collapse;font-size:14px;\">"
                    + "<tr><td style=\"padding:6px 0;color:#64748b;width:155px;font-weight:600;\">Portal URL:</td><td style=\"padding:6px 0;\"><a href=\"" + safeUrl + "\" style=\"color:#008795;font-weight:700;text-decoration:none;\">" + safeUrl + "</a></td></tr>"
                    + "<tr><td style=\"padding:6px 0;color:#64748b;font-weight:600;\">Username:</td><td style=\"padding:6px 0;color:#0f172a;font-family:monospace;font-weight:700;\">" + safeUsername + "</td></tr>"
                    + "<tr><td style=\"padding:6px 0;color:#64748b;font-weight:600;\">Assigned Role:</td><td style=\"padding:6px 0;\"><span style=\"display:inline-block;padding:3px 10px;border-radius:999px;background:#ecfeff;color:#0e7490;border:1px solid #a5f3fc;font-size:12px;font-weight:700;\">" + safeRole + "</span></td></tr>"
                    + "<tr><td style=\"padding:6px 0;color:#64748b;font-weight:600;\">Temporary Password:</td><td style=\"padding:6px 0;\"><span style=\"display:inline-block;padding:5px 12px;border-radius:8px;background:#fef3c7;color:#92400e;border:1px solid #fcd34d;font-family:monospace;font-size:15px;font-weight:800;letter-spacing:1px;\">" + safeTempPass + "</span></td></tr>"
                    + "</table>"
                    + "</div>"
                    + "<div style=\"background:#fff7ed;border-left:4px solid #f59e0b;padding:12px 16px;border-radius:8px;margin:18px 0;\">"
                    + "<p style=\"color:#9a3412;font-size:13px;font-weight:700;margin:0;\">Mandatory Security Requirement</p>"
                    + "<p style=\"color:#9a3412;font-size:12px;margin:4px 0 0 0;line-height:1.5;\">For your security, you will be required to replace this temporary password with a strong personal password immediately upon your first login.</p>"
                    + "</div>"
                    + "<p style=\"color:#64748b;font-size:12px;margin-top:24px;border-top:1px solid #e2e8f0;padding-top:12px;\">If you did not expect this email, please notify the DFD IT Administrator immediately.</p>"
                    + "</div>";

            helper.setText(html, true);
            mailSender.send(message);
            LOGGER.info("Dispatched CMS credentials email successfully via SMTP to '{}'", user.getEmail());
            return true;
        } catch (Exception e) {
            LOGGER.error("Failed to dispatch CMS credentials email via SMTP to '{}': {}", user.getEmail(), e.getMessage());
            return false;
        }
    }
}
