package com.logic.springjwt.security.jwt;

import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import javax.crypto.SecretKey;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Component;

import com.logic.springjwt.models.SecurityModel.User;
import com.logic.springjwt.security.services.UserDetailsImpl;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.MalformedJwtException;
import io.jsonwebtoken.UnsupportedJwtException;
import io.jsonwebtoken.security.Keys;
import io.jsonwebtoken.security.SecurityException;

@Component
public class JwtUtils {
  private static final Logger logger = LoggerFactory.getLogger(JwtUtils.class);

  public static final String ACCESS_TOKEN_COOKIE = "dfd_access_token";
  public static final String REFRESH_TOKEN_COOKIE = "dfd_refresh_token";
  public static final String CLAIM_BOOT_ID = "bootId";
  public static final String CLAIM_TOKEN_TYPE = "tokenType";
  public static final String CLAIM_REMEMBER_DEVICE = "rememberDevice";
  public static final String TOKEN_TYPE_ACCESS = "access";
  public static final String TOKEN_TYPE_REFRESH = "refresh";

  public static final long ACCESS_TOKEN_EXPIRATION_MS = 15L * 60L * 1000L; // 15 minutes
  public static final long REFRESH_TOKEN_EXPIRATION_MS = 30L * 60L * 1000L; // 30 minutes
  public static final long REMEMBER_REFRESH_TOKEN_EXPIRATION_MS = 4L * 60L * 60L * 1000L; // 4 hours

  /**
   * Unique server boot epoch identifier generated on JVM / Spring Boot startup.
   * Any token issued by a previous server instance will fail validation immediately.
   */
  public static final String SERVER_BOOT_ID = UUID.randomUUID().toString();

  private String serverBootId = SERVER_BOOT_ID;

  @Value("${jwt.secret:${framework.app.jwtSecret:}}")
  private String jwtSecret;

  @Value("${jwt.expirationMs:${framework.app.jwtExpirationMs:900000}}")
  private long jwtExpirationMs = ACCESS_TOKEN_EXPIRATION_MS;

  @Value("${jwt.refreshExpirationMs:1800000}")
  private long refreshExpirationMs = REFRESH_TOKEN_EXPIRATION_MS;

  @Value("${jwt.rememberRefreshExpirationMs:14400000}")
  private long rememberRefreshExpirationMs = REMEMBER_REFRESH_TOKEN_EXPIRATION_MS;

  private SecretKey key() {
    return Keys.hmacShaKeyFor(jwtSecret.getBytes(StandardCharsets.UTF_8));
  }

  public String getServerBootId() {
    return serverBootId;
  }

  public String generateJwtToken(Authentication authentication) {
    UserDetailsImpl userPrincipal = (UserDetailsImpl) authentication.getPrincipal();
    Map<String, Object> claims = new HashMap<>();
    List<String> roles = userPrincipal.getAuthorities().stream()
        .map(GrantedAuthority::getAuthority)
        .toList();
    claims.put("roles", roles);
    if (!roles.isEmpty()) {
      claims.put("role", roles.get(0));
    }
    return generateTokenFromUsername(userPrincipal.getUsername(), claims);
  }

  public String generateAccessTokenForUser(User user) {
    Map<String, Object> claims = new HashMap<>();
    String roleName = user.getRole() != null ? user.getRole().canonical().springAuthority() : "ROLE_MEDIA_OFFICER";
    claims.put("roles", List.of(roleName));
    claims.put("role", roleName);
    return generateTokenFromUsername(user.getUsername(), claims);
  }

  public String generateTokenFromUsername(String username) {
    return generateTokenFromUsername(username, new HashMap<>());
  }

  public String generateTokenFromUsername(String username, Map<String, Object> extraClaims) {
    Map<String, Object> claims = new HashMap<>();
    if (extraClaims != null) {
      claims.putAll(extraClaims);
    }
    claims.put(CLAIM_BOOT_ID, serverBootId);
    claims.put(CLAIM_TOKEN_TYPE, TOKEN_TYPE_ACCESS);

    return Jwts.builder()
        .claims(claims)
        .subject(username)
        .issuedAt(new Date())
        .expiration(new Date(System.currentTimeMillis() + jwtExpirationMs))
        .signWith(key())
        .compact();
  }

  public String generateRefreshJwtToken(String username, String tokenId, boolean rememberDevice) {
    long durationMs = rememberDevice ? rememberRefreshExpirationMs : refreshExpirationMs;
    Map<String, Object> claims = new HashMap<>();
    claims.put(CLAIM_BOOT_ID, serverBootId);
    claims.put(CLAIM_TOKEN_TYPE, TOKEN_TYPE_REFRESH);
    claims.put(CLAIM_REMEMBER_DEVICE, rememberDevice);

    return Jwts.builder()
        .claims(claims)
        .id(tokenId)
        .subject(username)
        .issuedAt(new Date())
        .expiration(new Date(System.currentTimeMillis() + durationMs))
        .signWith(key())
        .compact();
  }

  public String getUserNameFromJwtToken(String token) {
    return getClaimsFromJwtToken(token).getSubject();
  }

  public String getTokenIdFromJwtToken(String token) {
    return getClaimsFromJwtToken(token).getId();
  }

  public boolean isRememberDeviceFromRefreshToken(String token) {
    Boolean remember = getClaimsFromJwtToken(token).get(CLAIM_REMEMBER_DEVICE, Boolean.class);
    return Boolean.TRUE.equals(remember);
  }

  public Claims getClaimsFromJwtToken(String token) {
    return Jwts.parser()
        .verifyWith(key())
        .build()
        .parseSignedClaims(token)
        .getPayload();
  }

  /**
   * Parses claims even if the token is expired (still verifying cryptographic signature).
   * Useful during logout to identify and revoke server-side refresh tokens.
   */
  public Claims parseClaimsAllowExpired(String token) {
    try {
      return getClaimsFromJwtToken(token);
    } catch (ExpiredJwtException e) {
      return e.getClaims();
    } catch (Exception e) {
      return null;
    }
  }

  public boolean validateJwtToken(String authToken) {
    return validateAccessToken(authToken);
  }

  public boolean validateAccessToken(String authToken) {
    return validateTokenWithType(authToken, TOKEN_TYPE_ACCESS);
  }

  public boolean validateRefreshToken(String refreshToken) {
    return validateTokenWithType(refreshToken, TOKEN_TYPE_REFRESH);
  }

  private boolean validateTokenWithType(String token, String expectedType) {
    if (token == null || token.isBlank()) {
      return false;
    }
    try {
      Claims claims = Jwts.parser()
          .verifyWith(key())
          .build()
          .parseSignedClaims(token)
          .getPayload();

      String tokenBootId = claims.get(CLAIM_BOOT_ID, String.class);
      if (tokenBootId == null || !serverBootId.equals(tokenBootId)) {
        logger.warn("JWT rejected: server bootId mismatch (session invalidated by server restart)");
        return false;
      }

      String tokenType = claims.get(CLAIM_TOKEN_TYPE, String.class);
      if (!expectedType.equals(tokenType)) {
        logger.warn("JWT rejected: unexpected tokenType [{}], expected [{}]", tokenType, expectedType);
        return false;
      }

      return true;
    } catch (SecurityException e) {
      logger.error("Invalid JWT signature: {}", e.getMessage());
    } catch (MalformedJwtException e) {
      logger.error("Invalid JWT token: {}", e.getMessage());
    } catch (ExpiredJwtException e) {
      logger.error("JWT token is expired: {}", e.getMessage());
    } catch (UnsupportedJwtException e) {
      logger.error("JWT token is unsupported: {}", e.getMessage());
    } catch (IllegalArgumentException e) {
      logger.error("JWT claims string is empty: {}", e.getMessage());
    }

    return false;
  }

  public long getJwtExpirationMs() {
    return jwtExpirationMs;
  }

  public long getAccessTokenMaxAgeSeconds() {
    return Math.max(1L, jwtExpirationMs / 1000L);
  }

  public long getRefreshTokenMaxAgeSeconds(boolean rememberDevice) {
    long durationMs = rememberDevice ? rememberRefreshExpirationMs : refreshExpirationMs;
    return Math.max(1L, durationMs / 1000L);
  }
}

