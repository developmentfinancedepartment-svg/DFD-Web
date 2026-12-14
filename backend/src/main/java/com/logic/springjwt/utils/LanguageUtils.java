package com.logic.springjwt.utils;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

/**
 * Utility for resolving trilingual language preferences (en, si, ta)
 * from query parameters and Accept-Language HTTP headers, and selecting
 * localized text with clean English fallback.
 */
public final class LanguageUtils {

    public static final String LANG_EN = "en";
    public static final String LANG_SI = "si";
    public static final String LANG_TA = "ta";

    private LanguageUtils() {
    }

    /**
     * Normalizes a single language token (e.g., "si", "si-LK", "sinhala", "ta-IN")
     * to one of "en", "si", "ta", or null if unsupported/blank.
     */
    public static String normalizeLanguage(String raw) {
        if (raw == null) {
            return null;
        }
        String token = raw.trim().toLowerCase(Locale.ROOT);
        if (token.isEmpty()) {
            return null;
        }
        // Strip regional subtags or parameters if present
        int semi = token.indexOf(';');
        if (semi >= 0) {
            token = token.substring(0, semi).trim();
        }
        if (token.equals("si") || token.startsWith("si-") || token.startsWith("si_") || token.equals("sin") || token.equals("sinhala")) {
            return LANG_SI;
        }
        if (token.equals("ta") || token.startsWith("ta-") || token.startsWith("ta_") || token.equals("tam") || token.equals("tamil")) {
            return LANG_TA;
        }
        if (token.equals("en") || token.startsWith("en-") || token.startsWith("en_") || token.equals("eng") || token.equals("english")) {
            return LANG_EN;
        }
        return null;
    }

    /**
     * Returns a guaranteed supported language code ("en", "si", or "ta").
     */
    public static String effectiveLanguage(String lang) {
        String normalized = normalizeLanguage(lang);
        return normalized != null ? normalized : LANG_EN;
    }

    /**
     * Resolves the effective language from an explicit query parameter (highest priority)
     * and the HTTP Accept-Language header (secondary priority), defaulting to "en".
     */
    public static String resolveLanguage(String langParam, String acceptLanguageHeader) {
        if (langParam != null && !langParam.trim().isEmpty()) {
            String normalized = normalizeLanguage(langParam);
            return normalized != null ? normalized : LANG_EN;
        }

        if (acceptLanguageHeader != null && !acceptLanguageHeader.trim().isEmpty()) {
            String fromHeader = parseAcceptLanguage(acceptLanguageHeader);
            if (fromHeader != null) {
                return fromHeader;
            }
        }

        return LANG_EN;
    }

    /**
     * Parses an Accept-Language header (e.g., "si-LK,si;q=0.9,en-US;q=0.8")
     * respecting q-values and returns the highest-priority supported language.
     */
    public static String parseAcceptLanguage(String header) {
        if (header == null || header.trim().isEmpty()) {
            return null;
        }

        String[] parts = header.split(",");
        List<WeightedLang> candidates = new ArrayList<>();
        int index = 0;

        for (String part : parts) {
            String trimmed = part.trim();
            if (trimmed.isEmpty()) {
                continue;
            }
            String[] segments = trimmed.split(";");
            String langTag = segments[0].trim();
            double weight = 1.0;

            for (int i = 1; i < segments.length; i++) {
                String param = segments[i].trim().toLowerCase(Locale.ROOT);
                if (param.startsWith("q=")) {
                    try {
                        weight = Double.parseDouble(param.substring(2).trim());
                    } catch (NumberFormatException ignored) {
                        weight = 0.0;
                    }
                }
            }

            if (weight <= 0.0) {
                continue;
            }

            String normalized = normalizeLanguage(langTag);
            if (normalized != null) {
                candidates.add(new WeightedLang(normalized, weight, index++));
            }
        }

        if (candidates.isEmpty()) {
            return null;
        }

        candidates.sort(Comparator
                .comparingDouble((WeightedLang w) -> w.weight).reversed()
                .thenComparingInt(w -> w.order));

        return candidates.get(0).lang;
    }

    /**
     * Selects the localized value for the given active language,
     * falling back cleanly to English if the Sinhala or Tamil value is null or blank.
     */
    public static String pickLocalized(String activeLang, String en, String si, String ta) {
        String lang = effectiveLanguage(activeLang);
        if (LANG_SI.equals(lang) && hasText(si)) {
            return si;
        }
        if (LANG_TA.equals(lang) && hasText(ta)) {
            return ta;
        }
        return en;
    }

    public static boolean hasText(String value) {
        return value != null && !value.trim().isEmpty();
    }

    private static final class WeightedLang {
        final String lang;
        final double weight;
        final int order;

        WeightedLang(String lang, double weight, int order) {
            this.lang = lang;
            this.weight = weight;
            this.order = order;
        }
    }
}
