package com.logic.springjwt.controllers.authController;

import com.logic.springjwt.DTO.SecurityDTO.ForgotPasswordRequest;
import com.logic.springjwt.DTO.SecurityDTO.LoginRequest;
import com.logic.springjwt.DTO.SecurityDTO.ResetPasswordRequest;
import com.logic.springjwt.DTO.SecurityDTO.SignupRequest;
import com.logic.springjwt.DTO.SecurityDTO.TokenRefreshRequest;
import com.logic.springjwt.DTO.SecurityDTO.TokenRefreshResponse;
import com.logic.springjwt.ExceptionHandler.TokenRefreshException;
import com.logic.springjwt.models.SecurityModel.RefreshToken;
import com.logic.springjwt.response.JwtResponse;
import com.logic.springjwt.response.LoginSecurityResponse;
import com.logic.springjwt.response.MessageResponse;
import com.logic.springjwt.security.jwt.JwtUtils;
import com.logic.springjwt.security.services.AuthService;
import com.logic.springjwt.security.services.LoginAttemptService;
import com.logic.springjwt.security.services.LoginAuditService;
import com.logic.springjwt.security.services.PasswordRecoveryService;
import com.logic.springjwt.security.services.RefreshTokenService;
import com.logic.springjwt.security.services.UserDetailsImpl;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping({"/api/auth", "/api/v1/auth"})
public class AuthController {

    private static final String GENERIC_LOGIN_ERROR = "Invalid credentials. Please check your username and password.";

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
    private PasswordRecoveryService passwordRecoveryService;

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
            JwtResponse jwtResponse = authService.authenticateUser(loginRequest);

            // Reset failed login attempt counter upon success
            if (loginAttemptService != null) {
                loginAttemptService.resetAttempts(username, clientIp);
            }
            if (loginAuditService != null) {
                loginAuditService.logAttempt(username, clientIp, userAgent, "SUCCESS", "User authenticated successfully");
            }

            ResponseCookie jwtCookie = ResponseCookie.from("accessToken", jwtResponse.getAccessToken())
                    .path("/")
                    .maxAge(86400)
                    .httpOnly(false)
                    .secure(false)
                    .sameSite("Lax")
                    .build();

            return ResponseEntity.ok()
                    .header(HttpHeaders.SET_COOKIE, jwtCookie.toString())
                    .body(jwtResponse);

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

    @PostMapping("/refreshtoken")
    public ResponseEntity<?> refreshtoken(@Valid @RequestBody TokenRefreshRequest request) {
        String requestRefreshToken = request.getRefreshToken();

        return refreshTokenService.findByToken(requestRefreshToken)
                .map(refreshTokenService::verifyExpiration)
                .map(RefreshToken::getUser)
                .map(user -> {
                    String token = jwtUtils.generateTokenFromUsername(user.getUsername());
                    ResponseCookie jwtCookie = ResponseCookie.from("accessToken", token)
                            .path("/")
                            .maxAge(86400)
                            .httpOnly(false)
                            .secure(false)
                            .sameSite("Lax")
                            .build();

                    return ResponseEntity.ok()
                            .header(HttpHeaders.SET_COOKIE, jwtCookie.toString())
                            .body(new TokenRefreshResponse(token, requestRefreshToken));
                })
                .orElseThrow(() -> new TokenRefreshException(requestRefreshToken,
                        "Refresh token is not in database!"));
    }

    @PostMapping("/register")
    public ResponseEntity<?> registerUser(@Valid @RequestBody SignupRequest signUpRequest) {
        String result = authService.registerUser(signUpRequest);

        if (result.startsWith("Error")) {
            return ResponseEntity.badRequest().body(new MessageResponse(result));
        }

        return ResponseEntity.ok(new MessageResponse(result));
    }

    @PostMapping("/logout")
    public ResponseEntity<?> logoutUser() {
        ResponseCookie cleanCookie = ResponseCookie.from("accessToken", "")
                .path("/")
                .maxAge(0)
                .httpOnly(false)
                .secure(false)
                .sameSite("Lax")
                .build();

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof UserDetailsImpl) {
            UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();
            refreshTokenService.deleteByUserId(userDetails.getUserid());
            return ResponseEntity.ok()
                    .header(HttpHeaders.SET_COOKIE, cleanCookie.toString())
                    .body(new MessageResponse("Log out successful!"));
        }

        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, cleanCookie.toString())
                .body(new MessageResponse("Log out completed."));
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
}
