package com.logic.springjwt.controllers.authController;

import com.logic.springjwt.DTO.SecurityDTO.ChangeInitialPasswordRequest;
import com.logic.springjwt.DTO.SecurityDTO.ForgotPasswordRequest;
import com.logic.springjwt.DTO.SecurityDTO.LoginRequest;
import com.logic.springjwt.DTO.SecurityDTO.ResetPasswordRequest;
import com.logic.springjwt.DTO.SecurityDTO.SignupRequest;
import com.logic.springjwt.DTO.SecurityDTO.UserSummaryDTO;
import com.logic.springjwt.ExceptionHandler.EmailNotVerifiedException;
import com.logic.springjwt.ExceptionHandler.TokenRefreshException;
import com.logic.springjwt.models.SecurityModel.RefreshToken;
import com.logic.springjwt.models.SecurityModel.User;
import com.logic.springjwt.models.SecurityModel.UserRole;
import com.logic.springjwt.response.AuthUserResponse;
import com.logic.springjwt.response.JwtResponse;
import com.logic.springjwt.response.LoginSecurityResponse;
import com.logic.springjwt.response.MessageResponse;
import com.logic.springjwt.security.jwt.JwtUtils;
import com.logic.springjwt.security.services.AdminUserService;
import com.logic.springjwt.security.services.AuditLogService;
import com.logic.springjwt.security.services.AuthService;
import com.logic.springjwt.security.services.LoginAttemptService;
import com.logic.springjwt.security.services.LoginAuditService;
import com.logic.springjwt.security.services.PasswordRecoveryService;
import com.logic.springjwt.security.services.RefreshTokenService;
import com.logic.springjwt.security.services.UserDetailsImpl;
import io.jsonwebtoken.Claims;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.WebUtils;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping({"/api/auth", "/api/v1/auth"})
public class AuthController {

    private static final String GENERIC_LOGIN_ERROR = "Invalid credentials. Please check your username and password.";
    private static final String LEGACY_ACCESS_TOKEN_COOKIE = "accessToken";

    @Autowired
    private AuthService authService;

    @Autowired
    private RefreshTokenService refreshTokenService;

    @Autowired
    private JwtUtils jwtUtils;

    @Autowired
    private LoginAttemptService loginAttemptService;

    @Autowired
    private LoginAuditService loginAuditService;

    @Autowired
    private AuditLogService auditLogService;

    @Autowired
    private PasswordRecoveryService passwordRecoveryService;

    @Autowired
    private AdminUserService adminUserService;

    @PostMapping("/login")
    public ResponseEntity<?> authenticateUser(@Valid @RequestBody LoginRequest loginRequest, HttpServletRequest request) {
        String username = loginRequest.getUsername() != null ? loginRequest.getUsername().trim() : "";
        String clientIp = loginAttemptService != null ? loginAttemptService.extractClientIp(request) : "127.0.0.1";
        String userAgent = request != null ? request.getHeader("User-Agent") : "unknown";

        // 1. Check if user or IP is currently locked out
        if (loginAttemptService != null && loginAttemptService.isBlocked(username, clientIp)) {
            long remainingSeconds = loginAttemptService.getRemainingLockoutSeconds(username, clientIp);
            if (loginAuditService != null) {
                loginAuditService.logAttempt(username, clientIp, userAgent, "LOCKED",
                        "Blocked by rate limiting lockout. Remaining seconds: " + remainingSeconds);
            }

            return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS)
                    .header(HttpHeaders.RETRY_AFTER, String.valueOf(remainingSeconds))
                    .body(new LoginSecurityResponse(
                            "Account or IP is temporarily locked due to multiple failed login attempts. Please try again in " + remainingSeconds + " seconds.",
                            true,
                            remainingSeconds
                    ));
        }

        // 2. Attempt authentication
        try {
            JwtResponse sessionTokens = authService.authenticateUser(loginRequest);

            // Reset failed login attempt counter upon success
            if (loginAttemptService != null) {
                loginAttemptService.resetAttempts(username, clientIp);
            }
            if (loginAuditService != null) {
                loginAuditService.logAttempt(username, clientIp, userAgent, "SUCCESS", "User authenticated successfully");
            }

            boolean secure = isSecureRequest(request);
            boolean rememberDevice = loginRequest.isRememberDevice();
            String refreshPath = resolveRefreshCookiePath(request);

            ResponseCookie accessCookie = buildAccessTokenCookie(sessionTokens.getAccessToken(), secure);
            ResponseCookie refreshCookie = buildRefreshTokenCookie(sessionTokens.getRefreshToken(), rememberDevice, refreshPath, secure);

            // Never expose raw JWT strings in JSON response body
            AuthUserResponse profileResponse = new AuthUserResponse(
                    true,
                    sessionTokens.getUserId(),
                    sessionTokens.getUsername(),
                    sessionTokens.getFullName(),
                    sessionTokens.getEmail(),
                    sessionTokens.getRoles(),
                    sessionTokens.isMustChangePassword(),
                    sessionTokens.getPermissions()
            );

            return ResponseEntity.ok()
                    .header(HttpHeaders.SET_COOKIE, accessCookie.toString())
                    .header(HttpHeaders.SET_COOKIE, refreshCookie.toString())
                    .body(profileResponse);

        } catch (EmailNotVerifiedException e) {
            if (loginAuditService != null) {
                loginAuditService.logAttempt(username, clientIp, userAgent, "BLOCKED_UNVERIFIED",
                        "Sign-in blocked because official email address has not been verified.");
            }
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(new MessageResponse(e.getMessage()));
        } catch (Exception e) {
            // Record failed attempt
            int failedCount = loginAttemptService != null ? loginAttemptService.recordFailedAttempt(username, clientIp) : 1;

            if (failedCount >= LoginAttemptService.MAX_ATTEMPTS) {
                long remainingSeconds = loginAttemptService != null ? loginAttemptService.getRemainingLockoutSeconds(username, clientIp) : 900;
                if (loginAuditService != null) {
                    loginAuditService.logAttempt(username, clientIp, userAgent, "LOCKED",
                            "Reached 5 consecutive failed attempts. Locked for 15 minutes.");
                }

                return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS)
                        .header(HttpHeaders.RETRY_AFTER, String.valueOf(remainingSeconds))
                        .body(new LoginSecurityResponse(
                                "Too many consecutive failed login attempts. Your account/IP has been locked for 15 minutes.",
                                true,
                                remainingSeconds
                        ));
            } else {
                int remainingAttempts = loginAttemptService != null ? loginAttemptService.getRemainingAttempts(username, clientIp) : 4;
                if (loginAuditService != null) {
                    loginAuditService.logAttempt(username, clientIp, userAgent, "FAILED",
                            "Failed login attempt. Remaining attempts: " + remainingAttempts);
                }

                // Uniform generic error message to prevent username enumeration
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(new LoginSecurityResponse(
                                GENERIC_LOGIN_ERROR,
                                remainingAttempts
                        ));
            }
        }
    }

    // Overload for direct callers / unit testing
    public ResponseEntity<?> authenticateUser(@Valid @RequestBody LoginRequest loginRequest) {
        return authenticateUser(loginRequest, null);
    }

    @PostMapping({"/refresh", "/refreshtoken"})
    public ResponseEntity<?> refreshToken(HttpServletRequest request) {
        boolean secure = isSecureRequest(request);
        String refreshPath = resolveRefreshCookiePath(request);

        Cookie refreshCookie = request != null ? WebUtils.getCookie(request, JwtUtils.REFRESH_TOKEN_COOKIE) : null;
        if (refreshCookie == null || refreshCookie.getValue() == null || refreshCookie.getValue().isBlank()) {
            return buildUnauthorizedAndClearCookies(refreshPath, secure, "Refresh token cookie is missing.");
        }

        String rawRefreshJwt = refreshCookie.getValue();
        if (!jwtUtils.validateRefreshToken(rawRefreshJwt)) {
            return buildUnauthorizedAndClearCookies(refreshPath, secure, "Refresh token is invalid, expired, or invalidated by server restart.");
        }

        String tokenId = jwtUtils.getTokenIdFromJwtToken(rawRefreshJwt);
        boolean rememberDevice = jwtUtils.isRememberDeviceFromRefreshToken(rawRefreshJwt);
        if (tokenId == null || tokenId.isBlank()) {
            return buildUnauthorizedAndClearCookies(refreshPath, secure, "Refresh token identifier is missing.");
        }

        Optional<RefreshToken> storedTokenOpt = refreshTokenService.findByToken(tokenId);
        if (storedTokenOpt.isEmpty()) {
            return buildUnauthorizedAndClearCookies(refreshPath, secure, "Refresh token has been revoked or already rotated.");
        }

        RefreshToken storedToken;
        try {
            storedToken = refreshTokenService.verifyExpiration(storedTokenOpt.get());
        } catch (TokenRefreshException ex) {
            return buildUnauthorizedAndClearCookies(refreshPath, secure, ex.getMessage());
        }

        User user = storedToken.getUser();
        if (user == null || !user.isActive() || !user.isEmailVerified()) {
            refreshTokenService.deleteByToken(tokenId);
            return buildUnauthorizedAndClearCookies(refreshPath, secure, "User account is inactive, unverified, or unavailable.");
        }

        // Rotate both Refresh Token (single-use server-side rotation) and Access Token
        RefreshToken rotatedToken = refreshTokenService.rotateRefreshToken(storedToken, rememberDevice);
        String newAccessJwt = jwtUtils.generateAccessTokenForUser(user);
        String newRefreshJwt = jwtUtils.generateRefreshJwtToken(user.getUsername(), rotatedToken.getToken(), rememberDevice);

        ResponseCookie newAccessCookie = buildAccessTokenCookie(newAccessJwt, secure);
        ResponseCookie newRefreshCookie = buildRefreshTokenCookie(newRefreshJwt, rememberDevice, refreshPath, secure);

        UserRole canonicalRole = user.getRole() != null ? user.getRole().canonical() : UserRole.MEDIA_OFFICER;
        AuthUserResponse profileResponse = new AuthUserResponse(
                true,
                user.getUserId(),
                user.getUsername(),
                user.getFullName(),
                user.getEmail(),
                List.of(canonicalRole.name()),
                user.isMustChangePassword(),
                canonicalRole.permissions()
        );

        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, newAccessCookie.toString())
                .header(HttpHeaders.SET_COOKIE, newRefreshCookie.toString())
                .body(profileResponse);
    }

    @GetMapping("/me")
    public ResponseEntity<?> getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()
                || !(authentication.getPrincipal() instanceof UserDetailsImpl userDetails)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(new MessageResponse("Unauthorized: No active authenticated session."));
        }

        AuthUserResponse profile = new AuthUserResponse(
                true,
                userDetails.getUserid(),
                userDetails.getUsername(),
                userDetails.getFullName(),
                userDetails.getEmail(),
                List.of(userDetails.getRoleName()),
                userDetails.isMustChangePassword(),
                userDetails.getPermissions()
        );

        return ResponseEntity.ok(profile);
    }

    @PostMapping("/change-initial-password")
    public ResponseEntity<?> changeInitialPassword(
            @Valid @RequestBody ChangeInitialPasswordRequest request,
            HttpServletRequest httpRequest
    ) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()
                || !(authentication.getPrincipal() instanceof UserDetailsImpl userDetails)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(new MessageResponse("Unauthorized: Please sign in first."));
        }

        String clientIp = loginAttemptService != null ? loginAttemptService.extractClientIp(httpRequest) : "127.0.0.1";
        String userAgent = httpRequest != null ? httpRequest.getHeader("User-Agent") : "unknown";

        try {
            User updated = adminUserService.changeInitialPassword(
                    userDetails.getUserid(),
                    request.getCurrentPassword(),
                    request.getNewPassword(),
                    clientIp,
                    userAgent
            );

            UserRole canonicalRole = updated.getRole() != null ? updated.getRole().canonical() : UserRole.MEDIA_OFFICER;
            AuthUserResponse profile = new AuthUserResponse(
                    true,
                    updated.getUserId(),
                    updated.getUsername(),
                    updated.getFullName(),
                    updated.getEmail(),
                    List.of(canonicalRole.name()),
                    updated.isMustChangePassword(),
                    canonicalRole.permissions()
            );

            return ResponseEntity.ok(profile);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(new MessageResponse(e.getMessage()));
        }
    }

    @GetMapping("/verify-email")
    public ResponseEntity<?> verifyEmail(
            @RequestParam(value = "token", required = false) String token,
            HttpServletRequest httpRequest
    ) {
        String clientIp = loginAttemptService != null ? loginAttemptService.extractClientIp(httpRequest) : "127.0.0.1";
        String userAgent = httpRequest != null ? httpRequest.getHeader("User-Agent") : "unknown";

        try {
            UserSummaryDTO verifiedUser = adminUserService.verifyEmailToken(token, clientIp, userAgent);
            java.util.Map<String, Object> body = new java.util.HashMap<>();
            body.put("verified", true);
            body.put("username", verifiedUser.getUsername());
            body.put("fullName", verifiedUser.getFullName());
            body.put("email", verifiedUser.getEmail());
            body.put("mustChangePassword", verifiedUser.isMustChangePassword());
            body.put("message", "Your official email has been verified. You may now sign in to the DFD CMS Portal.");
            return ResponseEntity.ok(body);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(new MessageResponse(e.getMessage()));
        }
    }

    @PostMapping("/logout")
    public ResponseEntity<?> logoutUser(HttpServletRequest request) {
        boolean secure = isSecureRequest(request);
        String refreshPath = resolveRefreshCookiePath(request);
        String clientIp = loginAttemptService != null ? loginAttemptService.extractClientIp(request) : "127.0.0.1";
        String userAgent = request != null ? request.getHeader("User-Agent") : "unknown";

        String loggedOutUsername = null;

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof UserDetailsImpl userDetails) {
            loggedOutUsername = userDetails.getUsername();
            if (refreshTokenService != null) {
                refreshTokenService.deleteByUserId(userDetails.getUserid());
            }
        }

        // Also revoke refresh token directly via dfd_refresh_token cookie (covers expired access token logout)
        if (request != null) {
            Cookie refreshCookie = WebUtils.getCookie(request, JwtUtils.REFRESH_TOKEN_COOKIE);
            if (refreshCookie != null && refreshCookie.getValue() != null && !refreshCookie.getValue().isBlank() && jwtUtils != null) {
                Claims claims = jwtUtils.parseClaimsAllowExpired(refreshCookie.getValue());
                if (claims != null) {
                    if (loggedOutUsername == null) {
                        loggedOutUsername = claims.getSubject();
                    }
                    String tokenId = claims.getId();
                    if (tokenId != null && !tokenId.isBlank() && refreshTokenService != null) {
                        refreshTokenService.deleteByToken(tokenId);
                    }
                }
            }
        }

        if (auditLogService != null) {
            auditLogService.record(
                    loggedOutUsername != null ? loggedOutUsername : "anonymous",
                    "LOGOUT",
                    "AUTH",
                    "Admin session terminated and refresh tokens revoked",
                    clientIp,
                    userAgent,
                    "SUCCESS"
            );
        }

        SecurityContextHolder.clearContext();

        ResponseCookie clearAccessCookie = clearCookie(JwtUtils.ACCESS_TOKEN_COOKIE, "/", secure);
        ResponseCookie clearRefreshCookie = clearCookie(JwtUtils.REFRESH_TOKEN_COOKIE, refreshPath, secure);
        ResponseCookie clearLegacyCookie = clearCookie(LEGACY_ACCESS_TOKEN_COOKIE, "/", secure);

        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, clearAccessCookie.toString())
                .header(HttpHeaders.SET_COOKIE, clearRefreshCookie.toString())
                .header(HttpHeaders.SET_COOKIE, clearLegacyCookie.toString())
                .body(new MessageResponse("Log out successful!"));
    }

    // Overload for direct callers / unit testing
    public ResponseEntity<?> logoutUser() {
        return logoutUser(null);
    }

    @PostMapping("/register")
    public ResponseEntity<?> registerUser(@Valid @RequestBody SignupRequest signUpRequest) {
        String result = authService.registerUser(signUpRequest);

        if (result.startsWith("Error")) {
            return ResponseEntity.badRequest().body(new MessageResponse(result));
        }

        return ResponseEntity.ok(new MessageResponse(result));
    }

    @PostMapping("/forgot-password")
    public ResponseEntity<?> forgotPassword(@Valid @RequestBody ForgotPasswordRequest request, HttpServletRequest httpRequest) {
        String clientIp = loginAttemptService != null ? loginAttemptService.extractClientIp(httpRequest) : "127.0.0.1";
        String userAgent = httpRequest != null ? httpRequest.getHeader("User-Agent") : "unknown";

        PasswordRecoveryService.RequestOtpResult result = passwordRecoveryService.requestOtp(
                request.getIdentifier(), clientIp, userAgent
        );

        if (result.isRateLimited()) {
            return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS)
                    .header(HttpHeaders.RETRY_AFTER, String.valueOf(result.getRemainingSeconds()))
                    .body(new MessageResponse(result.getMessage()));
        }

        return ResponseEntity.ok(new MessageResponse(result.getMessage()));
    }

    public ResponseEntity<?> forgotPassword(@Valid @RequestBody ForgotPasswordRequest request) {
        return forgotPassword(request, null);
    }

    @PostMapping("/reset-password")
    public ResponseEntity<?> resetPassword(@Valid @RequestBody ResetPasswordRequest request, HttpServletRequest httpRequest) {
        String clientIp = loginAttemptService != null ? loginAttemptService.extractClientIp(httpRequest) : "127.0.0.1";
        String userAgent = httpRequest != null ? httpRequest.getHeader("User-Agent") : "unknown";

        PasswordRecoveryService.ResetPasswordResult result = passwordRecoveryService.resetPassword(
                request.getIdentifier(),
                request.getOtp(),
                request.getNewPassword(),
                clientIp,
                userAgent
        );

        if (!result.isSuccess()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new MessageResponse(result.getMessage()));
        }

        return ResponseEntity.ok(new MessageResponse(result.getMessage()));
    }

    public ResponseEntity<?> resetPassword(@Valid @RequestBody ResetPasswordRequest request) {
        return resetPassword(request, null);
    }

    private ResponseCookie buildAccessTokenCookie(String accessToken, boolean secure) {
        long maxAge = (jwtUtils != null && jwtUtils.getAccessTokenMaxAgeSeconds() > 0)
                ? jwtUtils.getAccessTokenMaxAgeSeconds()
                : JwtUtils.ACCESS_TOKEN_EXPIRATION_MS / 1000L;

        return ResponseCookie.from(JwtUtils.ACCESS_TOKEN_COOKIE, accessToken)
                .httpOnly(true)
                .secure(secure)
                .sameSite("Lax")
                .path("/")
                .maxAge(maxAge)
                .build();
    }

    private ResponseCookie buildRefreshTokenCookie(String refreshToken, boolean rememberDevice, String path, boolean secure) {
        long defaultMaxAge = (rememberDevice
                ? JwtUtils.REMEMBER_REFRESH_TOKEN_EXPIRATION_MS
                : JwtUtils.REFRESH_TOKEN_EXPIRATION_MS) / 1000L;
        long maxAge = (jwtUtils != null && jwtUtils.getRefreshTokenMaxAgeSeconds(rememberDevice) > 0)
                ? jwtUtils.getRefreshTokenMaxAgeSeconds(rememberDevice)
                : defaultMaxAge;

        return ResponseCookie.from(JwtUtils.REFRESH_TOKEN_COOKIE, refreshToken)
                .httpOnly(true)
                .secure(secure)
                .sameSite("Lax")
                .path(path)
                .maxAge(maxAge)
                .build();
    }

    private ResponseCookie clearCookie(String name, String path, boolean secure) {
        return ResponseCookie.from(name, "")
                .httpOnly(true)
                .secure(secure)
                .sameSite("Lax")
                .path(path)
                .maxAge(0)
                .build();
    }

    private ResponseEntity<?> buildUnauthorizedAndClearCookies(String refreshPath, boolean secure, String message) {
        ResponseCookie clearAccess = clearCookie(JwtUtils.ACCESS_TOKEN_COOKIE, "/", secure);
        ResponseCookie clearRefresh = clearCookie(JwtUtils.REFRESH_TOKEN_COOKIE, refreshPath, secure);
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .header(HttpHeaders.SET_COOKIE, clearAccess.toString())
                .header(HttpHeaders.SET_COOKIE, clearRefresh.toString())
                .body(new MessageResponse(message));
    }

    private String resolveRefreshCookiePath(HttpServletRequest request) {
        if (request == null) {
            return "/api/auth";
        }
        String contextPath = request.getContextPath();
        if (contextPath != null && !contextPath.isBlank() && !"/".equals(contextPath)) {
            return contextPath + "/api/auth";
        }
        return "/api/auth";
    }

    /**
     * Automatically sets Secure=true over HTTPS / dfd.treasury.gov.lk,
     * and Secure=false on http://localhost for seamless local development.
     */
    private boolean isSecureRequest(HttpServletRequest request) {
        if (request == null) {
            return false;
        }
        if (request.isSecure() || "https".equalsIgnoreCase(request.getScheme())) {
            return true;
        }
        String forwardedProto = request.getHeader("X-Forwarded-Proto");
        if (forwardedProto != null && forwardedProto.toLowerCase().contains("https")) {
            return true;
        }
        String origin = request.getHeader("Origin");
        if (origin != null && origin.toLowerCase().startsWith("https://")) {
            return true;
        }
        String host = request.getHeader("X-Forwarded-Host");
        if (host == null || host.isBlank()) {
            host = request.getHeader("Host");
        }
        if (host == null || host.isBlank()) {
            host = request.getServerName();
        }
        if (host != null) {
            String lowerHost = host.toLowerCase();
            if (lowerHost.contains("localhost") || lowerHost.startsWith("127.0.0.1")) {
                return false;
            }
            if (lowerHost.contains("dfd.treasury.gov.lk")) {
                return true;
            }
        }
        return false;
    }
}
