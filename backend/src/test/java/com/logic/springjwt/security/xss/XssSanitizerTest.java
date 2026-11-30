package com.logic.springjwt.security.xss;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class XssSanitizerTest {

    @Test
    void testSanitizeNullAndEmpty() {
        assertNull(XssSanitizer.sanitize(null));
        assertEquals("", XssSanitizer.sanitize(""));
    }

    @Test
    void testSanitizeCleanText() {
        String clean = "Ministry of Finance, Planning and Economic Development";
        assertEquals(clean, XssSanitizer.sanitize(clean));
    }

    @Test
    void testStripScriptTagBlocks() {
        String input = "<p>Welcome</p><script>alert('xss')</script>";
        String result = XssSanitizer.sanitize(input);
        assertEquals("<p>Welcome</p>", result);
        assertFalse(result.contains("<script"));
    }

    @Test
    void testStripStandaloneScriptTags() {
        String input = "Hello <script src='http://evil.com/malicious.js'> world";
        String result = XssSanitizer.sanitize(input);
        assertFalse(result.contains("<script"));
    }

    @Test
    void testStripInlineEventHandlers() {
        String input = "<img src='logo.png' onerror='alert(\"XSS\")' onload=executeEvil() />";
        String result = XssSanitizer.sanitize(input);
        assertFalse(result.contains("onerror"));
        assertFalse(result.contains("onload"));
        assertTrue(result.contains("src='logo.png'"));
    }

    @Test
    void testStripJavascriptProtocol() {
        String input = "<a href='javascript:alert(1)'>Click me</a>";
        String result = XssSanitizer.sanitize(input);
        assertFalse(result.contains("javascript:"));
    }

    @Test
    void testStripIframes() {
        String input = "Text <iframe src='http://phishing.com'></iframe> Content";
        String result = XssSanitizer.sanitize(input);
        assertFalse(result.contains("<iframe"));
    }
}
