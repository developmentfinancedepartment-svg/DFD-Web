package com.logic.springjwt.security.xss;

import java.util.regex.Pattern;

public final class XssSanitizer {

    private static final Pattern SCRIPT_TAG_BLOCK = Pattern.compile(
            "<script[^>]*>(.*?)</script>",
            Pattern.CASE_INSENSITIVE | Pattern.DOTALL
    );

    private static final Pattern SCRIPT_TAG_STANDALONE = Pattern.compile(
            "</?script[^>]*>",
            Pattern.CASE_INSENSITIVE
    );

    private static final Pattern INLINE_EVENT_HANDLERS = Pattern.compile(
            "(?i)\\bon[a-zA-Z]+\\s*=\\s*(\"[^\"]*\"|'[^']*'|[^\\s>]+)"
    );

    private static final Pattern JAVASCRIPT_PROTOCOL = Pattern.compile(
            "(?i)javascript\\s*:",
            Pattern.CASE_INSENSITIVE
    );

    private static final Pattern VBSCRIPT_PROTOCOL = Pattern.compile(
            "(?i)vbscript\\s*:",
            Pattern.CASE_INSENSITIVE
    );

    private static final Pattern IFRAME_BLOCK = Pattern.compile(
            "<iframe[^>]*>(.*?)</iframe>",
            Pattern.CASE_INSENSITIVE | Pattern.DOTALL
    );

    private static final Pattern IFRAME_STANDALONE = Pattern.compile(
            "</?iframe[^>]*>",
            Pattern.CASE_INSENSITIVE
    );

    private XssSanitizer() {
    }

    public static String sanitize(String input) {
        if (input == null || input.isEmpty()) {
            return input;
        }

        // Fast path: if there is no '<' and no 'javascript:' or 'vbscript:' and no 'on', no sanitation needed
        if (!input.contains("<") && !input.contains(":") && !input.toLowerCase().contains("on")) {
            return input;
        }

        String sanitized = input;

        // 1. Remove script blocks and tags
        sanitized = SCRIPT_TAG_BLOCK.matcher(sanitized).replaceAll("");
        sanitized = SCRIPT_TAG_STANDALONE.matcher(sanitized).replaceAll("");

        // 2. Remove iframes
        sanitized = IFRAME_BLOCK.matcher(sanitized).replaceAll("");
        sanitized = IFRAME_STANDALONE.matcher(sanitized).replaceAll("");

        // 3. Remove inline event handlers (onload, onerror, onclick, onmouseover, etc.)
        sanitized = INLINE_EVENT_HANDLERS.matcher(sanitized).replaceAll("");

        // 4. Remove javascript: and vbscript: pseudoprotocols
        sanitized = JAVASCRIPT_PROTOCOL.matcher(sanitized).replaceAll("");
        sanitized = VBSCRIPT_PROTOCOL.matcher(sanitized).replaceAll("");

        return sanitized;
    }
}
