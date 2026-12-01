package com.logic.springjwt.controllers;

import com.logic.springjwt.DTO.SecurityDTO.AdminResetPasswordRequest;
import com.logic.springjwt.DTO.SecurityDTO.CreateCmsUserRequest;
import com.logic.springjwt.DTO.SecurityDTO.UpdateCmsUserRequest;
import com.logic.springjwt.DTO.SecurityDTO.UserSummaryDTO;
import com.logic.springjwt.response.MessageResponse;
import com.logic.springjwt.security.services.AdminUserService;
import com.logic.springjwt.security.services.LoginAttemptService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping({"/api/admin/users", "/api/v1/admin/users"})
@PreAuthorize("hasRole('SUPER_ADMIN')")
public class AdminUserController {

    private final AdminUserService adminUserService;
    private final LoginAttemptService loginAttemptService;

    public AdminUserController(AdminUserService adminUserService, LoginAttemptService loginAttemptService) {
        this.adminUserService = adminUserService;
        this.loginAttemptService = loginAttemptService;
    }

    @GetMapping
    public ResponseEntity<List<UserSummaryDTO>> listUsers() {
        return ResponseEntity.ok(adminUserService.listAllUsers());
    }

    @PostMapping
    public ResponseEntity<?> createUser(
            @Valid @RequestBody CreateCmsUserRequest request,
            Authentication authentication,
            HttpServletRequest httpRequest
    ) {
        String actor = authentication != null ? authentication.getName() : "superadmin";
        String clientIp = loginAttemptService != null ? loginAttemptService.extractClientIp(httpRequest) : "127.0.0.1";
        String userAgent = httpRequest != null ? httpRequest.getHeader("User-Agent") : "unknown";
        String requestOrigin = httpRequest != null ? httpRequest.getHeader("Origin") : null;

        try {
            AdminUserService.UserOperationResult result = adminUserService.createUser(
                    request, actor, clientIp, userAgent, requestOrigin
            );
            Map<String, Object> body = new HashMap<>();
            body.put("user", result.getUser());
            body.put("emailDispatched", result.isEmailDispatched());
            body.put("message", result.isEmailDispatched()
                    ? "CMS user created and welcome credentials with verification link emailed successfully."
                    : "CMS user created. SMTP is not configured—credentials and verification link logged to server console.");
            return ResponseEntity.status(HttpStatus.CREATED).body(body);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(new MessageResponse(e.getMessage()));
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateUser(
            @PathVariable("id") String userId,
            @RequestBody UpdateCmsUserRequest request,
            Authentication authentication,
            HttpServletRequest httpRequest
    ) {
        String actor = authentication != null ? authentication.getName() : "superadmin";
        String clientIp = loginAttemptService != null ? loginAttemptService.extractClientIp(httpRequest) : "127.0.0.1";
        String userAgent = httpRequest != null ? httpRequest.getHeader("User-Agent") : "unknown";
        String requestOrigin = httpRequest != null ? httpRequest.getHeader("Origin") : null;

        try {
            UserSummaryDTO updated = adminUserService.updateUser(
                    userId, request, actor, clientIp, userAgent, requestOrigin
            );
            return ResponseEntity.ok(updated);
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(new MessageResponse(e.getMessage()));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(new MessageResponse(e.getMessage()));
        }
    }

    @PostMapping("/{id}/resend-verification")
    public ResponseEntity<?> resendVerification(
            @PathVariable("id") String userId,
            Authentication authentication,
            HttpServletRequest httpRequest
    ) {
        String actor = authentication != null ? authentication.getName() : "superadmin";
        String clientIp = loginAttemptService != null ? loginAttemptService.extractClientIp(httpRequest) : "127.0.0.1";
        String userAgent = httpRequest != null ? httpRequest.getHeader("User-Agent") : "unknown";
        String requestOrigin = httpRequest != null ? httpRequest.getHeader("Origin") : null;

        try {
            AdminUserService.UserOperationResult result = adminUserService.resendVerificationEmail(
                    userId, actor, clientIp, userAgent, requestOrigin
            );
            Map<String, Object> body = new HashMap<>();
            body.put("user", result.getUser());
            body.put("emailDispatched", result.isEmailDispatched());
            body.put("message", result.isEmailDispatched()
                    ? "Verification link resent to " + result.getUser().getEmail() + "."
                    : "Verification link regenerated and logged to server console (SMTP not configured).");
            return ResponseEntity.ok(body);
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(new MessageResponse(e.getMessage()));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(new MessageResponse(e.getMessage()));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteUnverifiedUser(
            @PathVariable("id") String userId,
            Authentication authentication,
            HttpServletRequest httpRequest
    ) {
        String actor = authentication != null ? authentication.getName() : "superadmin";
        String clientIp = loginAttemptService != null ? loginAttemptService.extractClientIp(httpRequest) : "127.0.0.1";
        String userAgent = httpRequest != null ? httpRequest.getHeader("User-Agent") : "unknown";

        try {
            UserSummaryDTO deleted = adminUserService.deleteUnverifiedUser(userId, actor, clientIp, userAgent);
            Map<String, Object> body = new HashMap<>();
            body.put("user", deleted);
            body.put("message", "Unverified invitation for '" + deleted.getUsername() + "' revoked and removed.");
            return ResponseEntity.ok(body);
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(new MessageResponse(e.getMessage()));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(new MessageResponse(e.getMessage()));
        }
    }

    @PostMapping("/{id}/reset-password")
    public ResponseEntity<?> resetUserPassword(
            @PathVariable("id") String userId,
            @Valid @RequestBody AdminResetPasswordRequest request,
            Authentication authentication,
            HttpServletRequest httpRequest
    ) {
        String actor = authentication != null ? authentication.getName() : "superadmin";
        String clientIp = loginAttemptService != null ? loginAttemptService.extractClientIp(httpRequest) : "127.0.0.1";
        String userAgent = httpRequest != null ? httpRequest.getHeader("User-Agent") : "unknown";
        String requestOrigin = httpRequest != null ? httpRequest.getHeader("Origin") : null;

        try {
            AdminUserService.UserOperationResult result = adminUserService.resetUserPassword(
                    userId, request.getTemporaryPassword(), actor, clientIp, userAgent, requestOrigin
            );
            Map<String, Object> body = new HashMap<>();
            body.put("user", result.getUser());
            body.put("emailDispatched", result.isEmailDispatched());
            body.put("message", result.isEmailDispatched()
                    ? "Temporary password reset and emailed to user."
                    : "Temporary password reset. SMTP is not configured—credentials logged to server console.");
            return ResponseEntity.ok(body);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(new MessageResponse(e.getMessage()));
        }
    }
}
