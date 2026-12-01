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
import org.springframework.mail.MailException;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.util.HtmlUtils;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.regex.Pattern;

@Service
public class AdminUserService {

    private static final Logger LOGGER = LoggerFactory.getLogger(AdminUserService.class);

    public static final String EMAIL_DELIVERY_FAILED_MESSAGE =
            "Unable to deliver credentials to this email address. Please verify the address exists.";
    public static final long VERIFICATION_TOKEN_TTL_HOURS = 24L;

    // Min 8 chars, >= 1 uppercase, >= 1 lowercase, >= 1 digit, >= 1 special char
    private static final Pattern STRONG_PASSWORD_PATTERN = Pattern.compile(
            "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[!@#$%^&*()_+\\-=\\[\\]{};':\"\\\\|,.<>\\/?]).{8,}$"
    );

    private static final Set<String> TRUSTED_PORTAL_ORIGINS = Set.of(
            "http://localhost:5174",
            "http://127.0.0.1:5174",
            "http://localhost:5173",
            "http://127.0.0.1:5173",
            "http://localhost:4173",
            "http://127.0.0.1:4173",
            "https://dfd.treasury.gov.lk",
            "http://dfd.treasury.gov.lk",
            "https://www.dfd.treasury.gov.lk",
            "http://www.dfd.treasury.gov.lk"
    );

    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuditLogService auditLogService;
    private final LoginAttemptService loginAttemptService;
    private final RefreshTokenService refreshTokenService;
    private final EmailValidationService emailValidationService;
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

    @Autowired
    public AdminUserService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            AuditLogService auditLogService,
            LoginAttemptService loginAttemptService,
            RefreshTokenService refreshTokenService,
            EmailValidationService emailValidationService,
            @Autowired(required = false) JavaMailSender mailSender
    ) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.auditLogService = auditLogService;
        this.loginAttemptService = loginAttemptService;
        this.refreshTokenService = refreshTokenService;
        this.emailValidationService = emailValidationService;
        this.mailSender = mailSender;
    }

    // Backwards-compatible constructor for existing unit tests
    public AdminUserService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            AuditLogService auditLogService,
            LoginAttemptService loginAttemptService,
            RefreshTokenService refreshTokenService,
            JavaMailSender mailSender
    ) {
        this(userRepository, passwordEncoder, auditLogService, loginAttemptService, refreshTokenService,
                createOfflineSafeEmailValidator(), mailSender);
    }

    private static EmailValidationService createOfflineSafeEmailValidator() {
        EmailValidationService svc = new EmailValidationService();
        svc.setMxCheckEnabled(false);
        return svc;
    }

    public boolean isStrongPassword(String password) {
        return password != null && STRONG_PASSWORD_PATTERN.matcher(password).matches();
    }

    private String generateVerificationToken() {
        byte[] bytes = new byte[32];
        SECURE_RANDOM.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    private String resolvePortalBaseUrl(String requestOrigin) {
        if (requestOrigin != null) {
            String trimmed = requestOrigin.trim().replaceAll("/+$", "");
            if (TRUSTED_PORTAL_ORIGINS.contains(trimmed)) {
                return trimmed + "/cms-dfd";
            }
        }
        String configured = (cmsPortalUrl != null && !cmsPortalUrl.isBlank())
                ? cmsPortalUrl.trim()
                : "https://dfd.treasury.gov.lk/cms-dfd/#/login";
        int hashIdx = configured.indexOf("#");
        String base = hashIdx >= 0 ? configured.substring(0, hashIdx) : configured;
        return base.replaceAll("/+$", "");
    }

    private String buildLoginUrl(String requestOrigin) {
        return resolvePortalBaseUrl(requestOrigin) + "/#/login";
    }

    private String buildVerificationUrl(String requestOrigin, String token) {
        String encoded = URLEncoder.encode(token, StandardCharsets.UTF_8);
        return resolvePortalBaseUrl(requestOrigin) + "/#/verify-email?token=" + encoded;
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
        return createUser(request, actorUsername, clientIp, userAgent, null);
    }

    @Transactional
    public UserOperationResult createUser(
            CreateCmsUserRequest request,
            String actorUsername,
            String clientIp,
            String userAgent,
            String requestOrigin
    ) {
        String username = request.getUsername() != null ? request.getUsername().trim() : "";
        String fullName = request.getFullName() != null ? request.getFullName().trim() : "";
        String rawEmail = request.getEmail() != null ? request.getEmail().trim() : "";
        String tempPassword = request.getTemporaryPassword();

        if (username.isEmpty() || fullName.isEmpty() || rawEmail.isEmpty()) {
            throw new IllegalArgumentException("Full name, username, and email are required.");
        }

        // Strict RFC 5322 + disposable domain block + live DNS MX record verification
        String email = emailValidationService != null
                ? emailValidationService.validateAndNormalize(rawEmail)
                : rawEmail.toLowerCase();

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
        String verificationToken = generateVerificationToken();

        User user = new User();
        user.setUserId(UUID.randomUUID().toString());
        user.setUsername(username);
        user.setFullName(fullName);
        user.setEmail(email);
        // Single BCrypt encode using the shared PasswordEncoder bean
        user.setPassword(passwordEncoder.encode(tempPassword));
        user.setRole(role);
        user.setActive(true);
        user.setMustChangePassword(true);
        user.setEmailVerified(false);
        user.setVerificationToken(verificationToken);
        user.setVerificationTokenExpiry(LocalDateTime.now().plusHours(VERIFICATION_TOKEN_TTL_HOURS));
        user.setCreatedAt(LocalDateTime.now());

        User saved = userRepository.save(user);

        String loginUrl = buildLoginUrl(requestOrigin);
        String verificationUrl = buildVerificationUrl(requestOrigin, verificationToken);

        // Throws IllegalArgumentException (rolling back @Transactional user creation) if SMTP rejects delivery
        boolean emailDispatched = sendOnboardingCredentialsEmail(
                saved, tempPassword, false, loginUrl, verificationUrl, true
        );

        if (auditLogService != null) {
            auditLogService.record(
                    actorUsername,
                    "USER_CREATED",
                    "USER",
                    "Created CMS user '" + saved.getUsername() + "' (" + saved.getFullName() + ") with role "
                            + role.name() + ". Email verification required. Welcome email dispatched: " + emailDispatched,
                    clientIp,
                    userAgent,
                    "SUCCESS"
            );
        }

        return new UserOperationResult(UserSummaryDTO.from(saved), emailDispatched);
    }

    @Transactional
    public UserSummaryDTO updateUser(String userId, UpdateCmsUserRequest request, String actorUsername, String clientIp, String userAgent) {
        return updateUser(userId, request, actorUsername, clientIp, userAgent, null);
    }

    @Transactional
    public UserSummaryDTO updateUser(
            String userId,
            UpdateCmsUserRequest request,
            String actorUsername,
            String clientIp,
            String userAgent,
            String requestOrigin
    ) {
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

        boolean emailChanged = false;
        String freshVerificationToken = null;
        if (request.getEmail() != null && !request.getEmail().isBlank()) {
            String newEmail = emailValidationService != null
                    ? emailValidationService.validateAndNormalize(request.getEmail())
                    : request.getEmail().trim().toLowerCase();

            if (!newEmail.equalsIgnoreCase(user.getEmail())) {
                if (userRepository.existsByEmail(newEmail)) {
                    throw new IllegalArgumentException("Email '" + newEmail + "' is already in use.");
                }
                user.setEmail(newEmail);
                emailChanged = true;

                // Re-require email verification when a non-primary admin user's email changes
                if (!"admin".equalsIgnoreCase(user.getUsername())) {
                    freshVerificationToken = generateVerificationToken();
                    user.setEmailVerified(false);
                    user.setVerificationToken(freshVerificationToken);
                    user.setVerificationTokenExpiry(LocalDateTime.now().plusHours(VERIFICATION_TOKEN_TTL_HOURS));
                }
            }
        }

        user.setRole(targetRole);
        user.setActive(targetActive);

        User saved = userRepository.save(user);

        if (emailChanged && freshVerificationToken != null) {
            String verificationUrl = buildVerificationUrl(requestOrigin, freshVerificationToken);
            String loginUrl = buildLoginUrl(requestOrigin);
            sendVerificationOnlyEmail(saved, loginUrl, verificationUrl, true);
            if (refreshTokenService != null) {
                refreshTokenService.deleteByUserId(saved.getUserId());
            }
        }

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
                            + ", active=" + saved.isActive() + ", email=" + saved.getEmail()
                            + ", emailVerified=" + saved.isEmailVerified(),
                    clientIp,
                    userAgent,
                    "SUCCESS"
            );
        }

        return UserSummaryDTO.from(saved);
    }

    @Transactional
    public UserOperationResult resendVerificationEmail(
            String userId,
            String actorUsername,
            String clientIp,
            String userAgent,
            String requestOrigin
    ) {
        User user = userRepository.findByUserId(userId)
                .or(() -> userRepository.findById(userId))
                .orElseThrow(() -> new IllegalArgumentException("User not found with id: " + userId));

        if (user.isEmailVerified()) {
            throw new IllegalStateException("This user's email address is already verified.");
        }

        if (emailValidationService != null) {
            emailValidationService.validateAndNormalize(user.getEmail());
        }

        String token = generateVerificationToken();
        user.setVerificationToken(token);
        user.setVerificationTokenExpiry(LocalDateTime.now().plusHours(VERIFICATION_TOKEN_TTL_HOURS));
        User saved = userRepository.save(user);

        String loginUrl = buildLoginUrl(requestOrigin);
        String verificationUrl = buildVerificationUrl(requestOrigin, token);
        boolean emailDispatched = sendVerificationOnlyEmail(saved, loginUrl, verificationUrl, true);

        if (auditLogService != null) {
            auditLogService.record(
                    actorUsername,
                    "VERIFICATION_EMAIL_RESENT",
                    "USER",
                    "Super Admin resent email verification link to '" + saved.getUsername()
                            + "' (" + saved.getEmail() + "). Email dispatched: " + emailDispatched,
                    clientIp,
                    userAgent,
                    "SUCCESS"
            );
        }

        return new UserOperationResult(UserSummaryDTO.from(saved), emailDispatched);
    }

    @Transactional
    public UserSummaryDTO deleteUnverifiedUser(String userId, String actorUsername, String clientIp, String userAgent) {
        User user = userRepository.findByUserId(userId)
                .or(() -> userRepository.findById(userId))
                .orElseThrow(() -> new IllegalArgumentException("User not found with id: " + userId));

        if (user.isEmailVerified() || "admin".equalsIgnoreCase(user.getUsername())) {
            throw new IllegalStateException(
                    "Only accounts awaiting email verification can be revoked and deleted. Suspend verified accounts instead."
            );
        }

        UserSummaryDTO snapshot = UserSummaryDTO.from(user);

        if (refreshTokenService != null) {
            refreshTokenService.deleteByUserId(user.getUserId());
        }
        if (loginAttemptService != null) {
            loginAttemptService.resetAttempts(user.getUsername(), null);
        }

        userRepository.delete(user);

        if (auditLogService != null) {
            auditLogService.record(
                    actorUsername,
                    "USER_INVITATION_REVOKED",
                    "USER",
                    "Super Admin revoked and deleted unverified CMS account '" + snapshot.getUsername()
                            + "' (" + snapshot.getFullName() + ", " + snapshot.getEmail()
                            + ", role=" + snapshot.getRole() + ").",
                    clientIp,
                    userAgent,
                    "SUCCESS"
            );
        }

        return snapshot;
    }

    @Transactional
    public UserSummaryDTO verifyEmailToken(String token, String clientIp, String userAgent) {
        if (token == null || token.trim().isEmpty()) {
            throw new IllegalArgumentException("Verification token is missing or invalid.");
        }

        User user = userRepository.findByVerificationToken(token.trim())
                .orElseThrow(() -> new IllegalArgumentException(
                        "Invalid or already used email verification link. Please sign in or request a new link from your administrator."
                ));

        if (user.getVerificationTokenExpiry() != null
                && user.getVerificationTokenExpiry().isBefore(LocalDateTime.now())) {
            throw new IllegalArgumentException(
                    "This email verification link has expired. Please contact your Super Administrator to resend the verification email."
            );
        }

        user.setEmailVerified(true);
        user.setVerificationToken(null);
        user.setVerificationTokenExpiry(null);
        User saved = userRepository.save(user);

        if (auditLogService != null) {
            auditLogService.record(
                    saved.getUsername(),
                    "EMAIL_VERIFIED",
                    "AUTH",
                    "Official email address '" + saved.getEmail() + "' verified via activation link.",
                    clientIp,
                    userAgent,
                    "SUCCESS"
            );
        }

        return UserSummaryDTO.from(saved);
    }

    @Transactional
    public UserOperationResult resetUserPassword(String userId, String newTemporaryPassword, String actorUsername, String clientIp, String userAgent) {
        return resetUserPassword(userId, newTemporaryPassword, actorUsername, clientIp, userAgent, null);
    }

    @Transactional
    public UserOperationResult resetUserPassword(
            String userId,
            String newTemporaryPassword,
            String actorUsername,
            String clientIp,
            String userAgent,
            String requestOrigin
    ) {
        User user = userRepository.findByUserId(userId)
                .or(() -> userRepository.findById(userId))
                .orElseThrow(() -> new IllegalArgumentException("User not found with id: " + userId));

        if (!isStrongPassword(newTemporaryPassword)) {
            throw new IllegalArgumentException(
                    "Temporary password must be at least 8 characters and include uppercase, lowercase, a number, and a special character."
            );
        }

        // Single BCrypt encode using the shared PasswordEncoder bean
        user.setPassword(passwordEncoder.encode(newTemporaryPassword));
        user.setMustChangePassword(true);

        String verificationUrl = null;
        if (!user.isEmailVerified()) {
            String freshToken = generateVerificationToken();
            user.setVerificationToken(freshToken);
            user.setVerificationTokenExpiry(LocalDateTime.now().plusHours(VERIFICATION_TOKEN_TTL_HOURS));
            verificationUrl = buildVerificationUrl(requestOrigin, freshToken);
        }

        User saved = userRepository.save(user);

        // Clear brute-force lockouts & revoke existing refresh tokens
        if (loginAttemptService != null) {
            loginAttemptService.resetAttempts(saved.getUsername(), null);
        }
        if (refreshTokenService != null) {
            refreshTokenService.deleteByUserId(saved.getUserId());
        }

        String loginUrl = buildLoginUrl(requestOrigin);
        boolean emailDispatched = sendOnboardingCredentialsEmail(
                saved, newTemporaryPassword, true, loginUrl, verificationUrl, false
        );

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

    private boolean sendOnboardingCredentialsEmail(
            User user,
            String temporaryPassword,
            boolean isReset,
            String loginUrl,
            String verificationUrl,
            boolean failOnDeliveryError
    ) {
        String roleDisplay = user.getRole() != null ? user.getRole().displayName() : "CMS User";

        LOGGER.info("[DFD CMS CREDENTIALS {}] User='{}' FullName='{}' Role='{}' Email='{}' TempPassword='{}' LoginUrl='{}' VerifyUrl='{}'",
                isReset ? "PASSWORD RESET" : "ONBOARDING",
                user.getUsername(), user.getFullName(), roleDisplay, user.getEmail(), temporaryPassword,
                loginUrl, verificationUrl != null ? verificationUrl : "N/A");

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
                    : "Welcome to DFD CMS Admin Portal - Verify Email & Account Credentials");

            String safeFullName = HtmlUtils.htmlEscape(
                    user.getFullName() != null && !user.getFullName().isBlank() ? user.getFullName() : user.getUsername()
            );
            String safeUsername = HtmlUtils.htmlEscape(user.getUsername());
            String safeRole = HtmlUtils.htmlEscape(roleDisplay);
            String safeTempPass = HtmlUtils.htmlEscape(temporaryPassword);
            String safeLoginUrl = HtmlUtils.htmlEscape(loginUrl);

            String heading = isReset ? "Temporary Password Reset" : "Welcome to the DFD CMS Admin Portal";
            String intro = isReset
                    ? "A Super Administrator has reset your DFD CMS Admin Portal password. Please sign in using the new temporary credentials below:"
                    : "Your administrative account for the Department of Development Finance CMS Portal has been provisioned. Before signing in, please verify your email address using the activation button below.";

            StringBuilder verificationSection = new StringBuilder();
            if (verificationUrl != null && !verificationUrl.isBlank()) {
                String safeVerifyUrl = HtmlUtils.htmlEscape(verificationUrl);
                verificationSection.append("<div style=\"text-align:center;margin:24px 0;\">")
                        .append("<a href=\"").append(safeVerifyUrl).append("\" style=\"display:inline-block;padding:13px 28px;border-radius:12px;background:#008795;color:#ffffff;font-weight:800;font-size:14px;text-decoration:none;letter-spacing:0.3px;\">Verify &amp; Activate Account</a>")
                        .append("<p style=\"color:#64748b;font-size:11px;margin:10px 0 0 0;\">This activation link expires in 24 hours. If the button does not work, copy and paste this link:</p>")
                        .append("<p style=\"color:#0e7490;font-size:11px;word-break:break-all;margin:4px 0 0 0;font-family:monospace;\">").append(safeVerifyUrl).append("</p>")
                        .append("</div>");
            }

            String html = "<div style=\"font-family:'Segoe UI',Arial,sans-serif;max-width:620px;margin:0 auto;padding:28px;border:1px solid #e2e8f0;border-radius:16px;background:#ffffff;\">"
                    + "<div style=\"border-bottom:3px solid #008795;padding-bottom:16px;margin-bottom:20px;\">"
                    + "<h2 style=\"color:#003842;margin:0;font-size:20px;\">Department of Development Finance</h2>"
                    + "<p style=\"color:#64748b;font-size:12px;margin:4px 0 0 0;\">Ministry of Finance, Planning and Economic Development • Sri Lanka</p>"
                    + "</div>"
                    + "<h3 style=\"color:#008795;margin:0 0 12px 0;font-size:17px;\">" + heading + "</h3>"
                    + "<p style=\"color:#334155;font-size:14px;line-height:1.6;\">Dear <strong>" + safeFullName + "</strong>,</p>"
                    + "<p style=\"color:#334155;font-size:14px;line-height:1.6;\">" + intro + "</p>"
                    + verificationSection
                    + "<div style=\"background:#f8fafc;border:1px solid #cbd5e1;border-radius:12px;padding:18px;margin:20px 0;\">"
                    + "<table style=\"width:100%;border-collapse:collapse;font-size:14px;\">"
                    + "<tr><td style=\"padding:6px 0;color:#64748b;width:155px;font-weight:600;\">Portal URL:</td><td style=\"padding:6px 0;\"><a href=\"" + safeLoginUrl + "\" style=\"color:#008795;font-weight:700;text-decoration:none;\">" + safeLoginUrl + "</a></td></tr>"
                    + "<tr><td style=\"padding:6px 0;color:#64748b;font-weight:600;\">Username:</td><td style=\"padding:6px 0;color:#0f172a;font-family:monospace;font-weight:700;\">" + safeUsername + "</td></tr>"
                    + "<tr><td style=\"padding:6px 0;color:#64748b;font-weight:600;\">Assigned Role:</td><td style=\"padding:6px 0;\"><span style=\"display:inline-block;padding:3px 10px;border-radius:999px;background:#ecfeff;color:#0e7490;border:1px solid #a5f3fc;font-size:12px;font-weight:700;\">" + safeRole + "</span></td></tr>"
                    + "<tr><td style=\"padding:6px 0;color:#64748b;font-weight:600;\">Temporary Password:</td><td style=\"padding:6px 0;\"><span style=\"display:inline-block;padding:5px 12px;border-radius:8px;background:#fef3c7;color:#92400e;border:1px solid #fcd34d;font-family:monospace;font-size:15px;font-weight:800;letter-spacing:1px;\">" + safeTempPass + "</span></td></tr>"
                    + "</table>"
                    + "</div>"
                    + "<div style=\"background:#fff7ed;border-left:4px solid #f59e0b;padding:12px 16px;border-radius:8px;margin:18px 0;\">"
                    + "<p style=\"color:#9a3412;font-size:13px;font-weight:700;margin:0;\">Mandatory Security Requirement</p>"
                    + "<p style=\"color:#9a3412;font-size:12px;margin:4px 0 0 0;line-height:1.5;\">After activating your email address, you will be required to replace this temporary password with a strong personal password immediately upon your first login.</p>"
                    + "</div>"
                    + "<p style=\"color:#64748b;font-size:12px;margin-top:24px;border-top:1px solid #e2e8f0;padding-top:12px;\">If you did not expect this email, please notify the DFD IT Administrator immediately.</p>"
                    + "</div>";

            helper.setText(html, true);
            mailSender.send(message);
            LOGGER.info("Dispatched CMS credentials & verification email successfully via SMTP to '{}'", user.getEmail());
            return true;
        } catch (MailException e) {
            LOGGER.error("SMTP delivery failed for '{}': {}", user.getEmail(), e.getMessage());
            if (failOnDeliveryError) {
                throw new IllegalArgumentException(EMAIL_DELIVERY_FAILED_MESSAGE, e);
            }
            return false;
        } catch (Exception e) {
            LOGGER.error("Failed to dispatch CMS credentials email via SMTP to '{}': {}", user.getEmail(), e.getMessage());
            if (failOnDeliveryError) {
                throw new IllegalArgumentException(EMAIL_DELIVERY_FAILED_MESSAGE, e);
            }
            return false;
        }
    }

    private boolean sendVerificationOnlyEmail(
            User user,
            String loginUrl,
            String verificationUrl,
            boolean failOnDeliveryError
    ) {
        LOGGER.info("[DFD CMS EMAIL VERIFICATION] User='{}' Email='{}' VerifyUrl='{}'",
                user.getUsername(), user.getEmail(), verificationUrl);

        if (user.getEmail() == null || user.getEmail().trim().isEmpty()) {
            return false;
        }
        if (!isSmtpConfigured()) {
            LOGGER.warn("SMTP credentials not configured; verification email skipped for '{}' (see server log fallback).", user.getEmail());
            return false;
        }

        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            String fromAddress = (mailFrom != null && !mailFrom.trim().isEmpty()) ? mailFrom.trim() : mailUsername.trim();
            String fromDisplayName = (mailFromName != null && !mailFromName.trim().isEmpty()) ? mailFromName.trim() : "DFD CMS Portal";
            helper.setFrom(fromAddress, fromDisplayName);
            helper.setTo(user.getEmail().trim());
            helper.setSubject("DFD CMS Admin Portal - Verify Your Official Email Address");

            String safeFullName = HtmlUtils.htmlEscape(
                    user.getFullName() != null && !user.getFullName().isBlank() ? user.getFullName() : user.getUsername()
            );
            String safeVerifyUrl = HtmlUtils.htmlEscape(verificationUrl);
            String safeLoginUrl = HtmlUtils.htmlEscape(loginUrl);

            String html = "<div style=\"font-family:'Segoe UI',Arial,sans-serif;max-width:620px;margin:0 auto;padding:28px;border:1px solid #e2e8f0;border-radius:16px;background:#ffffff;\">"
                    + "<div style=\"border-bottom:3px solid #008795;padding-bottom:16px;margin-bottom:20px;\">"
                    + "<h2 style=\"color:#003842;margin:0;font-size:20px;\">Department of Development Finance</h2>"
                    + "<p style=\"color:#64748b;font-size:12px;margin:4px 0 0 0;\">Ministry of Finance, Planning and Economic Development • Sri Lanka</p>"
                    + "</div>"
                    + "<h3 style=\"color:#008795;margin:0 0 12px 0;font-size:17px;\">Verify Your Official Email Address</h3>"
                    + "<p style=\"color:#334155;font-size:14px;line-height:1.6;\">Dear <strong>" + safeFullName + "</strong>,</p>"
                    + "<p style=\"color:#334155;font-size:14px;line-height:1.6;\">Please click the button below to verify your email address and activate your DFD CMS Admin Portal account:</p>"
                    + "<div style=\"text-align:center;margin:24px 0;\">"
                    + "<a href=\"" + safeVerifyUrl + "\" style=\"display:inline-block;padding:13px 28px;border-radius:12px;background:#008795;color:#ffffff;font-weight:800;font-size:14px;text-decoration:none;\">Verify &amp; Activate Account</a>"
                    + "<p style=\"color:#64748b;font-size:11px;margin:10px 0 0 0;\">This activation link expires in 24 hours. Direct link:</p>"
                    + "<p style=\"color:#0e7490;font-size:11px;word-break:break-all;margin:4px 0 0 0;font-family:monospace;\">" + safeVerifyUrl + "</p>"
                    + "</div>"
                    + "<p style=\"color:#64748b;font-size:12px;\">Once verified, sign in at <a href=\"" + safeLoginUrl + "\" style=\"color:#008795;font-weight:700;\">" + safeLoginUrl + "</a>.</p>"
                    + "</div>";

            helper.setText(html, true);
            mailSender.send(message);
            LOGGER.info("Dispatched email verification link successfully via SMTP to '{}'", user.getEmail());
            return true;
        } catch (MailException e) {
            LOGGER.error("SMTP delivery failed for '{}': {}", user.getEmail(), e.getMessage());
            if (failOnDeliveryError) {
                throw new IllegalArgumentException(EMAIL_DELIVERY_FAILED_MESSAGE, e);
            }
            return false;
        } catch (Exception e) {
            LOGGER.error("Failed to dispatch email verification link via SMTP to '{}': {}", user.getEmail(), e.getMessage());
            if (failOnDeliveryError) {
                throw new IllegalArgumentException(EMAIL_DELIVERY_FAILED_MESSAGE, e);
            }
            return false;
        }
    }
}
