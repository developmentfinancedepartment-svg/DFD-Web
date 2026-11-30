package com.logic.springjwt.security;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;

import static org.junit.jupiter.api.Assertions.*;

class CorsConfigurationTest {

    @Test
    void testCorsConfigurationAllowsPort5174() {
        WebSecurityConfig config = new WebSecurityConfig(null, null);
        CorsConfigurationSource source = config.corsConfigurationSource();

        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setRequestURI("/api/auth/login");
        request.setMethod("OPTIONS");
        request.addHeader("Origin", "http://localhost:5174");
        request.addHeader("Access-Control-Request-Method", "POST");
        request.addHeader("Access-Control-Request-Headers", "authorization,content-type");

        CorsConfiguration cors = source.getCorsConfiguration(request);
        assertNotNull(cors, "CorsConfiguration should be mapped for /**");

        // Verify allowed origins contains http://localhost:5174
        assertTrue(cors.getAllowedOrigins().contains("http://localhost:5174"),
                "Allowed origins must include http://localhost:5174");
        assertTrue(cors.getAllowedOrigins().contains("http://127.0.0.1:5174"),
                "Allowed origins must include http://127.0.0.1:5174");
        assertTrue(cors.getAllowedOrigins().contains("http://localhost:5173"),
                "Allowed origins must include http://localhost:5173");
        assertTrue(cors.getAllowedOrigins().contains("https://dfd.treasury.gov.lk"),
                "Allowed origins must include https://dfd.treasury.gov.lk");

        // Verify credentials allowed
        assertTrue(Boolean.TRUE.equals(cors.getAllowCredentials()), "AllowCredentials must be true");

        // Verify allowed methods includes OPTIONS and POST
        assertTrue(cors.getAllowedMethods().contains("OPTIONS"));
        assertTrue(cors.getAllowedMethods().contains("POST"));
        assertTrue(cors.getAllowedMethods().contains("GET"));

        // Verify checkOrigin
        String matchedOrigin = cors.checkOrigin("http://localhost:5174");
        assertEquals("http://localhost:5174", matchedOrigin, "checkOrigin must match http://localhost:5174");
    }
}
