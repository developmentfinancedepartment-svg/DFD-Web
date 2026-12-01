package com.logic.springjwt.controllers.authController;

import com.logic.springjwt.DTO.SecurityDTO.ForgotPasswordRequest;
import com.logic.springjwt.DTO.SecurityDTO.LoginRequest;
import com.logic.springjwt.DTO.SecurityDTO.ResetPasswordRequest;
import com.logic.springjwt.models.SecurityModel.RefreshToken;
import com.logic.springjwt.models.SecurityModel.User;
import com.logic.springjwt.models.SecurityModel.UserRole;
import com.logic.springjwt.response.AuthUserResponse;
import com.logic.springjwt.response.JwtResponse;
import com.logic.springjwt.security.jwt.JwtUtils;
import com.logic.springjwt.security.services.AuditLogService;
import com.logic.springjwt.security.services.AuthService;
import com.logic.springjwt.security.services.PasswordRecoveryService;
import com.logic.springjwt.security.services.RefreshTokenService;
import com.logic.springjwt.security.services.UserDetailsImpl;
import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthControllerTest {

    @Mock
    private AuthService authService;

    @Mock
    private RefreshTokenService refreshTokenService;

    @Mock
    private JwtUtils jwtUtils;

    @Mock
    private AuditLogService auditLogService;

    @Mock
    private PasswordRecoveryService passwordRecoveryService;

    @InjectMocks
    private AuthController authController;

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void testLoginSetsHttpOnlyAccessAndRefreshCookiesAndOmitsTokensFromBody() {
        LoginRequest loginRequest = new LoginRequest();
        loginRequest.setUsername("testuser");
        loginRequest.setPassword("password123");
        loginRequest.setRememberDevice(false);

        JwtResponse mockSession = new JwtResponse(
                "mock-access-token-jwt",
                "mock-refresh-token-jwt",
                "user-id-123",
                "testuser",
                "testuser@example.com",
                List.of("ROLE_ADMIN")
        );

        when(authService.authenticateUser(any(LoginRequest.class))).thenReturn(mockSession);
        when(jwtUtils.getAccessTokenMaxAgeSeconds()).thenReturn(900L);
        when(jwtUtils.getRefreshTokenMaxAgeSeconds(false)).thenReturn(1800L);

        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setScheme("http");
        request.setServerName("localhost");

        ResponseEntity<?> response = authController.authenticateUser(loginRequest, request);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertTrue(response.getBody() instanceof AuthUserResponse);

        List<String> cookies = response.getHeaders().get(HttpHeaders.SET_COOKIE);
        assertNotNull(cookies);
        assertEquals(2, cookies.size());

        String accessCookie = cookies.get(0);
        assertTrue(accessCookie.contains("dfd_access_token=mock-access-token-jwt"));
        assertTrue(accessCookie.contains("HttpOnly"));
        assertTrue(accessCookie.contains("Path=/"));
        assertTrue(accessCookie.contains("Max-Age=900"));
        assertTrue(accessCookie.contains("SameSite=Lax"));
        assertFalse(accessCookie.contains("Secure"));

        String refreshCookie = cookies.get(1);
        assertTrue(refreshCookie.contains("dfd_refresh_token=mock-refresh-token-jwt"));
        assertTrue(refreshCookie.contains("HttpOnly"));
        assertTrue(refreshCookie.contains("Path=/api/auth"));
        assertTrue(refreshCookie.contains("Max-Age=1800"));
        assertTrue(refreshCookie.contains("SameSite=Lax"));
        assertFalse(refreshCookie.contains("Secure"));

        AuthUserResponse body = (AuthUserResponse) response.getBody();
        assertTrue(body.isAuthenticated());
        assertEquals("testuser", body.getUsername());
        assertEquals("ROLE_ADMIN", body.getRole());
    }

    @Test
    void testLoginOverHttpsSetsSecureFlagAndRememberDeviceMaxAge() {
        LoginRequest loginRequest = new LoginRequest();
        loginRequest.setUsername("superadmin");
        loginRequest.setPassword("password123");
        loginRequest.setRememberDevice(true);

        JwtResponse mockSession = new JwtResponse(
                "https-access-jwt",
                "https-refresh-jwt",
                "user-id-999",
                "superadmin",
                "super@dfd.gov.lk",
                List.of("ROLE_SUPERADMIN")
        );

        when(authService.authenticateUser(any(LoginRequest.class))).thenReturn(mockSession);
        when(jwtUtils.getAccessTokenMaxAgeSeconds()).thenReturn(900L);
        when(jwtUtils.getRefreshTokenMaxAgeSeconds(true)).thenReturn(14400L);

        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setScheme("https");
        request.setSecure(true);
        request.addHeader("Host", "dfd.treasury.gov.lk");

        ResponseEntity<?> response = authController.authenticateUser(loginRequest, request);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        List<String> cookies = response.getHeaders().get(HttpHeaders.SET_COOKIE);
        assertNotNull(cookies);
        assertTrue(cookies.get(0).contains("Secure"));
        assertTrue(cookies.get(1).contains("Secure"));
        assertTrue(cookies.get(1).contains("Max-Age=14400"));
    }

    @Test
    void testRefreshTokenRotatesBothCookies() {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setCookies(new Cookie(JwtUtils.REFRESH_TOKEN_COOKIE, "valid-refresh-jwt"));

        User user = new User("user-1", "testuser", "test@example.com", "pass", UserRole.ROLE_ADMIN, true);
        RefreshToken existingToken = new RefreshToken(1L, user, "jti-old", Instant.now().plusSeconds(1200));
        RefreshToken rotatedToken = new RefreshToken(1L, user, "jti-new", Instant.now().plusSeconds(1800));

        when(jwtUtils.validateRefreshToken("valid-refresh-jwt")).thenReturn(true);
        when(jwtUtils.getTokenIdFromJwtToken("valid-refresh-jwt")).thenReturn("jti-old");
        when(jwtUtils.isRememberDeviceFromRefreshToken("valid-refresh-jwt")).thenReturn(false);
        when(refreshTokenService.findByToken("jti-old")).thenReturn(Optional.of(existingToken));
        when(refreshTokenService.verifyExpiration(existingToken)).thenReturn(existingToken);
        when(refreshTokenService.rotateRefreshToken(existingToken, false)).thenReturn(rotatedToken);
        when(jwtUtils.generateAccessTokenForUser(user)).thenReturn("rotated-access-jwt");
        when(jwtUtils.generateRefreshJwtToken("testuser", "jti-new", false)).thenReturn("rotated-refresh-jwt");
        when(jwtUtils.getAccessTokenMaxAgeSeconds()).thenReturn(900L);
        when(jwtUtils.getRefreshTokenMaxAgeSeconds(false)).thenReturn(1800L);

        ResponseEntity<?> response = authController.refreshToken(request);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertTrue(response.getBody() instanceof AuthUserResponse);

        List<String> cookies = response.getHeaders().get(HttpHeaders.SET_COOKIE);
        assertNotNull(cookies);
        assertEquals(2, cookies.size());
        assertTrue(cookies.get(0).contains("dfd_access_token=rotated-access-jwt"));
        assertTrue(cookies.get(0).contains("HttpOnly"));
        assertTrue(cookies.get(1).contains("dfd_refresh_token=rotated-refresh-jwt"));
        assertTrue(cookies.get(1).contains("HttpOnly"));
        assertTrue(cookies.get(1).contains("Path=/api/auth"));
    }

    @Test
    void testRefreshTokenMissingOrInvalidReturns401AndClearsCookies() {
        MockHttpServletRequest request = new MockHttpServletRequest();

        ResponseEntity<?> response = authController.refreshToken(request);

        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
        List<String> cookies = response.getHeaders().get(HttpHeaders.SET_COOKIE);
        assertNotNull(cookies);
        assertTrue(cookies.stream().anyMatch(c -> c.contains("dfd_access_token=") && c.contains("Max-Age=0")));
        assertTrue(cookies.stream().anyMatch(c -> c.contains("dfd_refresh_token=") && c.contains("Max-Age=0")));
    }

    @Test
    void testGetCurrentUserReturnsProfileWhenAuthenticated() {
        UserDetailsImpl principal = new UserDetailsImpl(
                "uid-1",
                "admin1",
                "admin1@dfd.gov.lk",
                "encoded",
                List.of(new SimpleGrantedAuthority("ROLE_SUPERADMIN"))
        );
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(principal, null, principal.getAuthorities())
        );

        ResponseEntity<?> response = authController.getCurrentUser();

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertTrue(response.getBody() instanceof AuthUserResponse);
        AuthUserResponse profile = (AuthUserResponse) response.getBody();
        assertEquals("admin1", profile.getUsername());
        assertEquals("ROLE_SUPERADMIN", profile.getRole());
    }

    @Test
    void testGetCurrentUserReturns401WhenUnauthenticated() {
        SecurityContextHolder.clearContext();

        ResponseEntity<?> response = authController.getCurrentUser();

        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
    }

    @Test
    void testLogoutRevokesRefreshTokenClearsCookiesAndLogsAudit() {
        UserDetailsImpl principal = new UserDetailsImpl(
                "uid-1",
                "admin1",
                "admin1@dfd.gov.lk",
                "encoded",
                List.of(new SimpleGrantedAuthority("ROLE_ADMIN"))
        );
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(principal, null, principal.getAuthorities())
        );

        ResponseEntity<?> response = authController.logoutUser();

        assertEquals(HttpStatus.OK, response.getStatusCode());
        verify(refreshTokenService).deleteByUserId("uid-1");
        verify(auditLogService).record(eq("admin1"), eq("LOGOUT"), eq("AUTH"), anyString(), anyString(), anyString(), eq("SUCCESS"));

        List<String> cookies = response.getHeaders().get(HttpHeaders.SET_COOKIE);
        assertNotNull(cookies);
        assertTrue(cookies.stream().anyMatch(c -> c.contains("dfd_access_token=") && c.contains("Max-Age=0") && c.contains("Path=/")));
        assertTrue(cookies.stream().anyMatch(c -> c.contains("dfd_refresh_token=") && c.contains("Max-Age=0") && c.contains("Path=/api/auth")));
    }

    @Test
    void testForgotPasswordReturnsUniformMessage() {
        ForgotPasswordRequest request = new ForgotPasswordRequest("admin");
        when(passwordRecoveryService.requestOtp(eq("admin"), any(), any()))
                .thenReturn(PasswordRecoveryService.RequestOtpResult.success("If an authorized account matches those details, a 6-digit verification code has been dispatched."));

        ResponseEntity<?> response = authController.forgotPassword(request);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
    }

    @Test
    void testResetPasswordReturnsSuccessMessage() {
        ResetPasswordRequest request = new ResetPasswordRequest("admin", "123456", "SecureP@ss2026!");
        when(passwordRecoveryService.resetPassword(eq("admin"), eq("123456"), eq("SecureP@ss2026!"), any(), any()))
                .thenReturn(PasswordRecoveryService.ResetPasswordResult.success("Password has been successfully reset."));

        ResponseEntity<?> response = authController.resetPassword(request);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
    }
}
