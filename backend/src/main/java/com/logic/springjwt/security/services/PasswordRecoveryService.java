package com.logic.springjwt.security.services;

import com.logic.springjwt.models.SecurityModel.User;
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
import org.springframework.web.util.HtmlUtils;

import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.regex.Pattern;

@Service
public class PasswordRecoveryService {

    private static final Logger LOGGER = LoggerFactory.getLogger(PasswordRecoveryService.class);

    public static final String UNIFORM_OTP_DISPATCH_MESSAGE =
            "If an authorized account matches those details, a 6-digit verification code has been dispatched.";

    public static final int MAX_OTP_REQUESTS_PER_WINDOW = 3;
    public static final long RATE_LIMIT_WINDOW_SECONDS = 15 * 60; // 15 minutes
    public static final long OTP_VALIDITY_SECONDS = 10 * 60; // 10 minutes
    public static final int MAX_OTP_VERIFICATION_ATTEMPTS = 5;

    // Password must be >= 8 chars, >= 1 upper, >= 1 lower, >= 1 number, >= 1 special char
    private static final Pattern STRONG_PASSWORD_PATTERN = Pattern.compile(
            "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[!@#$%^&*()_+\\-=\\[\\]{};':\"\\\\|,.<>\\/?]).{8,}$"
    );

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final LoginAttemptService loginAttemptService;
    private final AuditLogService auditLogService;
    private final JavaMailSender mailSender;

    @Value("${dfd.security.master-recovery-key:DFD-EMERGENCY-RECOVERY-2026}")
    private String masterRecoveryKey;

    @Value("${spring.mail.username:}")
    private String mailUsername;

    @Value("${spring.mail.password:}")
    private String mailPassword;

    @Value("${dfd.mail.from:${spring.mail.username:}}")
    private String mailFrom;

    @Value("${dfd.mail.from-name:DFD CMS Portal}")
    private String mailFromName;

    private final SecureRandom secureRandom = new SecureRandom();

    // In-memory rate limiting map: identifier/IP -> list of request timestamps
    private final Map<String, List<Instant>> requestTimestamps = new ConcurrentHashMap<>();

    // In-memory OTP storage: normalized username/email -> OtpRecord
    private final Map<String, OtpRecord> activeOtps = new ConcurrentHashMap<>();

    public static class OtpRecord {
        private final String otp;
        private final String username;
        private final String email;
        private final Instant expiry;
        private final AtomicInteger attempts;

        public OtpRecord(String otp, String username, String email, Instant expiry) {
            this.otp = otp;
            this.username = username;
            this.email = email;
            this.expiry = expiry;
            this.attempts = new AtomicInteger(0);
        }

        public String getOtp() {
            return otp;
        }

        public String getUsername() {
            return username;
        }

        public String getEmail() {
            return email;
        }

        public Instant getExpiry() {
            return expiry;
        }

        public int incrementAttempts() {
            return attempts.incrementAndGet();
        }

        public int getAttempts() {
            return attempts.get();
        }

        public boolean isExpired() {
            return Instant.now().isAfter(expiry);
        }
    }

    public static class RequestOtpResult {
        private final boolean success;
        private final boolean rateLimited;
        private final long remainingSeconds;
        private final String message;

        public RequestOtpResult(boolean success, boolean rateLimited, long remainingSeconds, String message) {
            this.success = success;
            this.rateLimited = rateLimited;
            this.remainingSeconds = remainingSeconds;
            this.message = message;
        }

        public static RequestOtpResult success(String message) {
            return new RequestOtpResult(true, false, 0, message);
        }

        public static RequestOtpResult rateLimited(long remainingSeconds, String message) {
            return new RequestOtpResult(false, true, remainingSeconds, message);
        }

        public boolean isSuccess() {
            return success;
        }

        public boolean isRateLimited() {
            return rateLimited;
        }

        public long getRemainingSeconds() {
            return remainingSeconds;
        }

        public String getMessage() {
            return message;
        }
    }

    public static class ResetPasswordResult {
        private final boolean success;
        private final String message;

        public ResetPasswordResult(boolean success, String message) {
            this.success = success;
            this.message = message;
        }

        public static ResetPasswordResult success(String message) {
            return new ResetPasswordResult(true, message);
        }

        public static ResetPasswordResult failed(String message) {
            return new ResetPasswordResult(false, message);
        }

        public boolean isSuccess() {
            return success;
        }

        public String getMessage() {
            return message;
        }
    }

    public PasswordRecoveryService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            LoginAttemptService loginAttemptService,
            AuditLogService auditLogService,
            @Autowired(required = false) JavaMailSender mailSender
    ) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.loginAttemptService = loginAttemptService;
        this.auditLogService = auditLogService;
        this.mailSender = mailSender;
    }

    /**
     * Request OTP for password recovery with strict rate limiting and enumeration prevention.
     */
    public RequestOtpResult requestOtp(String identifier, String clientIp, String userAgent) {
        String cleanIdentifier = (identifier != null) ? identifier.trim() : "";
        String cleanIp = (clientIp != null && !clientIp.trim().isEmpty()) ? clientIp.trim() : "127.0.0.1";
        String normalizedKey = cleanIdentifier.toLowerCase();

        // 1. Check Rate Limiting for IP and Identifier (max 3 requests per 15 minutes)
        long ipRemainingSeconds = checkRateLimit("ip:" + cleanIp);
        long idRemainingSeconds = !normalizedKey.isEmpty() ? checkRateLimit("id:" + normalizedKey) : 0;
        long maxRemaining = Math.max(ipRemainingSeconds, idRemainingSeconds);

        if (maxRemaining > 0) {
            LOGGER.warn("Rate limit exceeded for password reset request. IP=[{}] identifier=[{}] remaining={}s",
                    cleanIp, cleanIdentifier, maxRemaining);
            if (auditLogService != null) {
                auditLogService.record(
                        !cleanIdentifier.isEmpty() ? cleanIdentifier : "anonymous",
                        "PASSWORD_RESET_RATE_LIMITED",
                        "AUTH",
                        "Exceeded max 3 OTP requests in 15 minutes. Locked for " + maxRemaining + "s",
                        cleanIp,
                        userAgent,
                        "WARNING"
                );
            }
            return RequestOtpResult.rateLimited(
                    maxRemaining,
                    "Too many password reset requests. Please wait " + maxRemaining + " seconds before requesting another code."
            );
        }

        // Record this request in rate limit tracker
        recordRequestTimestamp("ip:" + cleanIp);
        if (!normalizedKey.isEmpty()) {
            recordRequestTimestamp("id:" + normalizedKey);
        }

        if (cleanIdentifier.isEmpty()) {
            return RequestOtpResult.success(UNIFORM_OTP_DISPATCH_MESSAGE);
        }

        // 2. Lookup Admin user by username OR email
        Optional<User> userOpt = userRepository.findUserByUsername(cleanIdentifier);
        if (userOpt.isEmpty()) {
            userOpt = userRepository.findByEmail(cleanIdentifier);
        }

        if (userOpt.isPresent()) {
            User user = userOpt.get();
            // Generate 6-digit numeric OTP
            String otp = String.format("%06d", secureRandom.nextInt(1_000_000));
            Instant expiry = Instant.now().plus(Duration.ofSeconds(OTP_VALIDITY_SECONDS));

            OtpRecord otpRecord = new OtpRecord(otp, user.getUsername(), user.getEmail(), expiry);
            activeOtps.put(user.getUsername().toLowerCase(), otpRecord);
            if (user.getEmail() != null && !user.getEmail().trim().isEmpty()) {
                activeOtps.put(user.getEmail().toLowerCase().trim(), otpRecord);
            }

            // Console output for development/offline testing
            LOGGER.info("[SECURITY OTP] Generated 6-digit password reset OTP for user '{}' (email: '{}'): {} (expires in 10 minutes)",
                    user.getUsername(), user.getEmail(), otp);

            // Attempt email dispatch if mail sender is available
            sendOtpEmail(user, otp);

            // Record audit log
            if (auditLogService != null) {
                auditLogService.record(
                        user.getUsername(),
                        "PASSWORD_RESET_REQUESTED",
                        "AUTH",
                        "6-digit recovery OTP dispatched. Valid for 10 minutes.",
                        cleanIp,
                        userAgent,
                        "SUCCESS"
                );
            }
        } else {
            LOGGER.info("Password reset requested for non-existent identifier: '{}'", cleanIdentifier);
            if (auditLogService != null) {
                auditLogService.record(
                        cleanIdentifier,
                        "PASSWORD_RESET_REQUESTED",
                        "AUTH",
                        "Recovery code requested for non-existent account.",
                        cleanIp,
                        userAgent,
                        "WARNING"
                );
            }
        }

        // 3. Return uniform response to prevent user enumeration
        return RequestOtpResult.success(UNIFORM_OTP_DISPATCH_MESSAGE);
    }

    /**
     * Verify OTP and reset password.
     */
    public ResetPasswordResult resetPassword(String identifier, String otp, String newPassword, String clientIp, String userAgent) {
        String cleanIdentifier = (identifier != null) ? identifier.trim() : "";
        String cleanOtp = (otp != null) ? otp.trim() : "";
        String cleanIp = (clientIp != null && !clientIp.trim().isEmpty()) ? clientIp.trim() : "127.0.0.1";

        if (cleanIdentifier.isEmpty() || cleanOtp.isEmpty() || newPassword == null || newPassword.trim().isEmpty()) {
            return ResetPasswordResult.failed("Identifier, verification code, and new password are required.");
        }

        // 1. Strong password policy validation
        if (!isValidPassword(newPassword)) {
            return ResetPasswordResult.failed(
                    "Password must be at least 8 characters long and contain at least one uppercase letter, one lowercase letter, one number, and one special character."
            );
        }

        // 2. Emergency fallback check via master recovery key (for air-gapped treasury networks)
        boolean isEmergencyKey = masterRecoveryKey != null && !masterRecoveryKey.trim().isEmpty() && masterRecoveryKey.trim().equals(cleanOtp);

        String usernameToReset = null;

        if (isEmergencyKey) {
            LOGGER.warn("[SECURITY EMERGENCY] Master recovery key used for account '{}' from IP '{}'", cleanIdentifier, cleanIp);
            Optional<User> userOpt = userRepository.findUserByUsername(cleanIdentifier);
            if (userOpt.isEmpty()) {
                userOpt = userRepository.findByEmail(cleanIdentifier);
            }
            if (userOpt.isPresent()) {
                usernameToReset = userOpt.get().getUsername();
            } else {
                return ResetPasswordResult.failed("Account not found.");
            }
        } else {
            // Verify against active OTPs
            String normalizedKey = cleanIdentifier.toLowerCase();
            OtpRecord record = activeOtps.get(normalizedKey);

            if (record == null) {
                if (auditLogService != null) {
                    auditLogService.record(cleanIdentifier, "PASSWORD_RESET_FAILED", "AUTH",
                            "Invalid or expired verification code attempt.", cleanIp, userAgent, "FAILED");
                }
                return ResetPasswordResult.failed("Invalid or expired verification code.");
            }

            if (record.isExpired()) {
                activeOtps.remove(normalizedKey);
                if (auditLogService != null) {
                    auditLogService.record(cleanIdentifier, "PASSWORD_RESET_FAILED", "AUTH",
                            "Expired verification code attempt.", cleanIp, userAgent, "FAILED");
                }
                return ResetPasswordResult.failed("Verification code has expired. Please request a new code.");
            }

            int attempts = record.incrementAttempts();
            if (attempts > MAX_OTP_VERIFICATION_ATTEMPTS) {
                activeOtps.remove(normalizedKey);
                if (auditLogService != null) {
                    auditLogService.record(cleanIdentifier, "PASSWORD_RESET_FAILED", "AUTH",
                            "Max verification attempts exceeded. Code invalidated.", cleanIp, userAgent, "FAILED");
                }
                return ResetPasswordResult.failed("Verification code has been invalidated due to too many failed attempts. Please request a new code.");
            }

            if (!record.getOtp().equals(cleanOtp)) {
                int remainingAttempts = MAX_OTP_VERIFICATION_ATTEMPTS - attempts;
                if (auditLogService != null) {
                    auditLogService.record(cleanIdentifier, "PASSWORD_RESET_FAILED", "AUTH",
                            "Incorrect OTP entered. Attempt: " + attempts, cleanIp, userAgent, "FAILED");
                }
                return ResetPasswordResult.failed("Invalid verification code. " + remainingAttempts + " attempt(s) remaining.");
            }

            usernameToReset = record.getUsername();
            // Remove active OTP
            activeOtps.remove(normalizedKey);
            if (record.getEmail() != null) {
                activeOtps.remove(record.getEmail().toLowerCase().trim());
            }
        }

        // 3. Update User Password in DB
        Optional<User> userOpt = userRepository.findUserByUsername(usernameToReset);
        if (userOpt.isEmpty()) {
            return ResetPasswordResult.failed("Unable to locate user account for password update.");
        }

        User user = userOpt.get();
        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);

        // 4. Clear any active brute-force login lockouts for that user
        if (loginAttemptService != null) {
            loginAttemptService.resetAttempts(user.getUsername(), cleanIp);
        }

        // 5. Record Success Audit Log
        if (auditLogService != null) {
            auditLogService.record(
                    user.getUsername(),
                    "PASSWORD_RESET_SUCCESS",
                    "AUTH",
                    "Password reset successfully completed from IP " + cleanIp + (isEmergencyKey ? " (via Emergency Master Key)" : " (via OTP)"),
                    cleanIp,
                    userAgent,
                    "SUCCESS"
            );
        }

        LOGGER.info("Password reset successfully for user '{}' from IP '{}'", user.getUsername(), cleanIp);
        return ResetPasswordResult.success("Password has been successfully reset. You may now log in with your new credentials.");
    }

    public boolean isValidPassword(String password) {
        if (password == null) return false;
        return STRONG_PASSWORD_PATTERN.matcher(password).matches();
    }

    private synchronized void recordRequestTimestamp(String key) {
        Instant now = Instant.now();
        List<Instant> timestamps = requestTimestamps.computeIfAbsent(key, k -> new ArrayList<>());
        // Prune expired timestamps older than rate limit window
        timestamps.removeIf(t -> Duration.between(t, now).getSeconds() > RATE_LIMIT_WINDOW_SECONDS);
        timestamps.add(now);
    }

    private synchronized long checkRateLimit(String key) {
        List<Instant> timestamps = requestTimestamps.get(key);
        if (timestamps == null || timestamps.isEmpty()) {
            return 0;
        }

        Instant now = Instant.now();
        timestamps.removeIf(t -> Duration.between(t, now).getSeconds() > RATE_LIMIT_WINDOW_SECONDS);

        if (timestamps.size() >= MAX_OTP_REQUESTS_PER_WINDOW) {
            Instant oldest = timestamps.get(0);
            long elapsed = Duration.between(oldest, now).getSeconds();
            return Math.max(1, RATE_LIMIT_WINDOW_SECONDS - elapsed);
        }

        return 0;
    }

    private boolean isSmtpConfigured() {
        if (mailSender == null) {
            return false;
        }
        String user = mailUsername != null ? mailUsername.trim() : "";
        String pass = mailPassword != null ? mailPassword.trim() : "";
        if (user.isEmpty() || pass.isEmpty()) {
            return false;
        }
        if ("your-email@gmail.com".equalsIgnoreCase(user)
                || "your-16-char-app-password".equalsIgnoreCase(pass)) {
            return false;
        }
        return true;
    }

    private void sendOtpEmail(User user, String otp) {
        if (mailSender == null) {
            LOGGER.warn("JavaMailSender bean is unavailable; skipping SMTP email delivery for user '{}'.", user.getUsername());
            return;
        }
        if (user.getEmail() == null || user.getEmail().trim().isEmpty()) {
            LOGGER.warn("User '{}' has no registered email address; skipping SMTP OTP email delivery.", user.getUsername());
            return;
        }
        if (!isSmtpConfigured()) {
            LOGGER.warn("SMTP credentials are not configured (set MAIL_USERNAME and MAIL_PASSWORD environment variables); skipping SMTP email delivery for '{}'.", user.getEmail());
            return;
        }

        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            String fromAddress = (mailFrom != null && !mailFrom.trim().isEmpty()) ? mailFrom.trim() : mailUsername.trim();
            String fromDisplayName = (mailFromName != null && !mailFromName.trim().isEmpty()) ? mailFromName.trim() : "DFD CMS Portal";
            helper.setFrom(fromAddress, fromDisplayName);
            helper.setTo(user.getEmail().trim());
            helper.setSubject("DFD Portal - Password Recovery Verification Code");

            String safeUsername = HtmlUtils.htmlEscape(user.getUsername() != null ? user.getUsername() : "Administrator");
            String htmlContent = "<div style=\"font-family:sans-serif;max-width:600px;margin:auto;padding:24px;border:1px solid #e2e8f0;border-radius:16px;\">" +
                    "<h2 style=\"color:#008795;margin-bottom:8px;\">Department of Development Finance</h2>" +
                    "<p style=\"color:#64748b;font-size:14px;margin-top:0;\">Ministry of Finance, Planning and Economic Development</p>" +
                    "<hr style=\"border:none;border-top:1px solid #e2e8f0;margin:16px 0;\"/>" +
                    "<p>Hello <strong>" + safeUsername + "</strong>,</p>" +
                    "<p>You recently requested to reset your credentials for the DFD CMS Admin Portal. Please use the verification code below:</p>" +
                    "<div style=\"text-align:center;margin:24px 0;\">" +
                    "<span style=\"display:inline-block;letter-spacing:6px;font-size:28px;font-weight:900;color:#003842;background:#f0fdfa;border:1px solid #99f6e4;padding:12px 28px;border-radius:12px;\">" +
                    otp + "</span>" +
                    "</div>" +
                    "<p style=\"color:#dc2626;font-size:13px;font-weight:bold;\">This code is valid for 10 minutes and can only be used once.</p>" +
                    "<p style=\"color:#64748b;font-size:12px;margin-top:24px;\">If you did not request this verification code, please immediately inform the IT administrator.</p>" +
                    "</div>";

            helper.setText(htmlContent, true);
            mailSender.send(message);
            LOGGER.info("Password reset OTP email sent successfully via SMTP to '{}'", user.getEmail());
        } catch (Exception e) {
            LOGGER.error("Failed to dispatch password recovery email via SMTP to '{}': {}", user.getEmail(), e.getMessage());
        }
    }
}
