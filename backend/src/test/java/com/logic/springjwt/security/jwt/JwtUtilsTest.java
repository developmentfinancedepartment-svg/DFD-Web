package com.logic.springjwt.security.jwt;

import io.jsonwebtoken.Claims;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class JwtUtilsTest {

    private JwtUtils jwtUtils;

    private final String secret = "MotE24sAQKrFVBH2070BKHsGFw20h8kFGHhterH18566234HJ32dwe42Gv14MotE24R5QKvFVB8gotE24sAQKrFVBH2070BKHsGFw20h8kFGHhthrH18566234HJ32dwe42Gv14MotE24R5QKvFVB8";
    private final long accessExpirationMs = 900_000L; // 15 minutes
    private final long refreshExpirationMs = 1_800_000L; // 30 minutes
    private final long rememberRefreshExpirationMs = 14_400_000L; // 4 hours

    @BeforeEach
    void setUp() {
        jwtUtils = new JwtUtils();
        ReflectionTestUtils.setField(jwtUtils, "jwtSecret", secret);
        ReflectionTestUtils.setField(jwtUtils, "jwtExpirationMs", accessExpirationMs);
        ReflectionTestUtils.setField(jwtUtils, "refreshExpirationMs", refreshExpirationMs);
        ReflectionTestUtils.setField(jwtUtils, "rememberRefreshExpirationMs", rememberRefreshExpirationMs);
    }

    @Test
    void testGenerateAndValidateAccessToken() {
        String token = jwtUtils.generateTokenFromUsername("testuser");
        assertNotNull(token);
        assertTrue(jwtUtils.validateJwtToken(token));
        assertTrue(jwtUtils.validateAccessToken(token));
        assertFalse(jwtUtils.validateRefreshToken(token));
        assertEquals("testuser", jwtUtils.getUserNameFromJwtToken(token));

        Claims claims = jwtUtils.getClaimsFromJwtToken(token);
        assertEquals(jwtUtils.getServerBootId(), claims.get(JwtUtils.CLAIM_BOOT_ID));
        assertEquals(JwtUtils.TOKEN_TYPE_ACCESS, claims.get(JwtUtils.CLAIM_TOKEN_TYPE));
    }

    @Test
    void testAccessTokenExpirationTimeMatches15Minutes() {
        long before = System.currentTimeMillis();
        String token = jwtUtils.generateTokenFromUsername("testuser");
        long after = System.currentTimeMillis();

        Claims claims = jwtUtils.getClaimsFromJwtToken(token);
        Date expiration = claims.getExpiration();
        assertNotNull(expiration);

        long expSeconds = expiration.getTime() / 1000;
        long expectedSecondsMin = (before + accessExpirationMs) / 1000;
        long expectedSecondsMax = (after + accessExpirationMs) / 1000;
        assertTrue(expSeconds >= expectedSecondsMin && expSeconds <= expectedSecondsMax);
    }

    @Test
    void testGenerateAndValidateRefreshTokenWithBootIdAndRememberDevice() {
        String jti = UUID.randomUUID().toString();
        String refreshJwt = jwtUtils.generateRefreshJwtToken("admin", jti, true);

        assertNotNull(refreshJwt);
        assertTrue(jwtUtils.validateRefreshToken(refreshJwt));
        assertFalse(jwtUtils.validateAccessToken(refreshJwt));
        assertEquals("admin", jwtUtils.getUserNameFromJwtToken(refreshJwt));
        assertEquals(jti, jwtUtils.getTokenIdFromJwtToken(refreshJwt));
        assertTrue(jwtUtils.isRememberDeviceFromRefreshToken(refreshJwt));

        Claims claims = jwtUtils.getClaimsFromJwtToken(refreshJwt);
        assertEquals(jwtUtils.getServerBootId(), claims.get(JwtUtils.CLAIM_BOOT_ID));
        assertEquals(JwtUtils.TOKEN_TYPE_REFRESH, claims.get(JwtUtils.CLAIM_TOKEN_TYPE));
    }

    @Test
    void testBootIdMismatchInvalidatesBothAccessAndRefreshTokens() {
        String accessJwt = jwtUtils.generateTokenFromUsername("admin");
        String refreshJwt = jwtUtils.generateRefreshJwtToken("admin", UUID.randomUUID().toString(), false);

        assertTrue(jwtUtils.validateAccessToken(accessJwt));
        assertTrue(jwtUtils.validateRefreshToken(refreshJwt));

        // Simulate a backend server restart with a new SERVER_BOOT_ID
        ReflectionTestUtils.setField(jwtUtils, "serverBootId", UUID.randomUUID().toString());

        assertFalse(jwtUtils.validateAccessToken(accessJwt));
        assertFalse(jwtUtils.validateRefreshToken(refreshJwt));
    }

    @Test
    void testGenerateTokenWithExtraClaims() {
        Map<String, Object> claims = new HashMap<>();
        claims.put("role", "ROLE_ADMIN");
        claims.put("email", "admin@example.com");

        String token = jwtUtils.generateTokenFromUsername("adminuser", claims);
        assertNotNull(token);
        assertTrue(jwtUtils.validateJwtToken(token));
        assertEquals("adminuser", jwtUtils.getUserNameFromJwtToken(token));

        Claims parsedClaims = jwtUtils.getClaimsFromJwtToken(token);
        assertEquals("ROLE_ADMIN", parsedClaims.get("role"));
        assertEquals("admin@example.com", parsedClaims.get("email"));
    }

    @Test
    void testValidateInvalidToken() {
        assertFalse(jwtUtils.validateJwtToken("invalid.token.structure"));
        assertFalse(jwtUtils.validateJwtToken(""));
        assertFalse(jwtUtils.validateJwtToken(null));
    }

    @Test
    void testValidateExpiredToken() {
        ReflectionTestUtils.setField(jwtUtils, "jwtExpirationMs", -1000L);
        String expiredToken = jwtUtils.generateTokenFromUsername("expireduser");

        assertFalse(jwtUtils.validateJwtToken(expiredToken));
    }
}
