package com.logic.springjwt.services;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.logic.springjwt.DTO.TranslationResponse;
import com.logic.springjwt.utils.LanguageUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.*;
import java.util.regex.Pattern;

/**
 * Provides trilingual auto-translation (English <-> Sinhala / Tamil) for CMS editors.
 * Uses official Sri Lankan Government / DFD glossary for institutional terms,
 * Google Cloud Translation API (if API key configured), LibreTranslate (if configured),
 * Google Translate public GTX & clients5 endpoints (with chunking and browser headers),
 * MyMemory API, and structured financial metric fallback.
 *
 * Crucially, never pretends an untranslated English string is a valid Sinhala/Tamil translation:
 * failed targets are explicitly reported in failedTargets / warnings so the CMS shows an error
 * instead of silently saving English text into *_si / *_ta columns.
 */
@Service
public class TranslationService {

    private static final Logger logger = LoggerFactory.getLogger(TranslationService.class);
    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    private static final String BROWSER_USER_AGENT =
            "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/126.0.0.0 Safari/537.36";

    private static final Pattern HAS_LATIN_WORDS = Pattern.compile("[A-Za-z]{2,}");
    private static final Pattern HAS_SINHALA_SCRIPT = Pattern.compile("[\\u0D80-\\u0DFF]");
    private static final Pattern HAS_TAMIL_SCRIPT = Pattern.compile("[\\u0B80-\\u0BFF]");
    private static final Pattern PURE_NUMERIC_SYMBOLIC = Pattern.compile("^[\\d,.\\s+%/:()\\-]+$");

    private static final Map<String, Map<String, String>> DOMAIN_GLOSSARY = buildGlossary();

    @Value("${dfd.translation.enabled:true}")
    private boolean enabled = true;

    @Value("${dfd.translation.provider:auto}")
    private String configuredProvider = "auto";

    @Value("${dfd.translation.google-api-key:}")
    private String googleApiKey = "";

    @Value("${dfd.translation.libretranslate-url:}")
    private String libreTranslateUrl = "";

    @Value("${dfd.translation.libretranslate-api-key:}")
    private String libreTranslateApiKey = "";

    @Value("${dfd.translation.timeout-ms:10000}")
    private int timeoutMs = 10000;

    private final HttpClient httpClient;

    public TranslationService() {
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(8))
                .followRedirects(HttpClient.Redirect.NORMAL)
                .build();
    }

    TranslationService(HttpClient httpClient) {
        this.httpClient = httpClient;
    }

    public TranslationResponse translate(String text, String sourceLangRaw, List<String> targetLangsRaw) {
        String sourceLang = LanguageUtils.effectiveLanguage(sourceLangRaw);
        List<String> targetLangs = normalizeTargets(targetLangsRaw);

        Map<String, String> translations = new LinkedHashMap<>();
        List<String> warnings = new ArrayList<>();
        List<String> failedTargets = new ArrayList<>();
        String usedProvider = "none";
        int succeededCount = 0;

        for (String target : targetLangs) {
            if (target.equals(sourceLang)) {
                translations.put(target, text);
                succeededCount++;
                continue;
            }

            // 1. Exact official Sri Lankan Government / DFD glossary match (ensures exact institutional terminology)
            String exactGlossary = lookupGlossary(text, target);
            if (exactGlossary != null) {
                translations.put(target, exactGlossary);
                if ("none".equals(usedProvider)) {
                    usedProvider = "glossary";
                }
                succeededCount++;
                continue;
            }

            // 2. Pure numeric / symbolic counters (e.g. "25,400+", "14+", "8%")
            if (PURE_NUMERIC_SYMBOLIC.matcher(text.trim()).matches()) {
                translations.put(target, text.trim());
                if ("none".equals(usedProvider)) {
                    usedProvider = "metric";
                }
                succeededCount++;
                continue;
            }

            if (!enabled) {
                String metricFallback = translateMetricExpression(text, target);
                if (metricFallback != null) {
                    translations.put(target, metricFallback);
                    if ("none".equals(usedProvider)) {
                        usedProvider = "glossary";
                    }
                    succeededCount++;
                } else {
                    failedTargets.add(target);
                    warnings.add("Auto-translation is disabled in server configuration for target '" + target + "'.");
                }
                continue;
            }

            // 3. Online translation providers (Google Cloud -> LibreTranslate -> Google GTX -> Google Clients5 -> MyMemory)
            TranslationAttempt attempt = translateSingle(text, sourceLang, target);
            if (attempt.success && isValidTranslation(text, attempt.translatedText, target)) {
                translations.put(target, attempt.translatedText);
                usedProvider = attempt.provider;
                succeededCount++;
            } else {
                // 4. Structured financial metric fallback (e.g. "Up to Rs. 25M", "60 Months", "5% p.a.")
                String metricFallback = translateMetricExpression(text, target);
                if (metricFallback != null) {
                    translations.put(target, metricFallback);
                    if ("none".equals(usedProvider)) {
                        usedProvider = "glossary";
                    }
                    succeededCount++;
                } else {
                    // Do NOT put original English text into si/ta — report explicit failure!
                    failedTargets.add(target);
                    warnings.add("Could not auto-translate to '" + target + "'. Please verify internet connectivity or enter manually.");
                }
            }
        }

        boolean anyFailed = !failedTargets.isEmpty();
        boolean overallSuccess = succeededCount > 0 && !anyFailed;

        if ("none".equals(usedProvider)) {
            usedProvider = anyFailed ? "failed" : "identity";
        }

        return new TranslationResponse(
                sourceLang,
                text,
                translations,
                usedProvider,
                anyFailed,
                overallSuccess,
                failedTargets,
                warnings
        );
    }

    protected TranslationAttempt translateSingle(String text, String sourceLang, String targetLang) {
        String mode = configuredProvider != null ? configuredProvider.trim().toLowerCase(Locale.ROOT) : "auto";

        if ("google-cloud".equals(mode) || ("auto".equals(mode) && LanguageUtils.hasText(googleApiKey))) {
            TranslationAttempt res = callGoogleCloudTranslate(text, sourceLang, targetLang);
            if ((res.success && isValidTranslation(text, res.translatedText, targetLang)) || "google-cloud".equals(mode)) {
                return res;
            }
        }

        if ("libretranslate".equals(mode) || ("auto".equals(mode) && LanguageUtils.hasText(libreTranslateUrl))) {
            TranslationAttempt res = callLibreTranslate(text, sourceLang, targetLang);
            if ((res.success && isValidTranslation(text, res.translatedText, targetLang)) || "libretranslate".equals(mode)) {
                return res;
            }
        }

        if ("google-free".equals(mode) || "auto".equals(mode)) {
            TranslationAttempt res = callGoogleFreeTranslate(text, sourceLang, targetLang);
            if (res.success && isValidTranslation(text, res.translatedText, targetLang)) {
                return res;
            }
            TranslationAttempt altRes = callGoogleClients5Translate(text, sourceLang, targetLang);
            if ((altRes.success && isValidTranslation(text, altRes.translatedText, targetLang)) || "google-free".equals(mode)) {
                return altRes;
            }
        }

        if ("mymemory".equals(mode) || "auto".equals(mode)) {
            TranslationAttempt res = callMyMemoryTranslate(text, sourceLang, targetLang);
            if ((res.success && isValidTranslation(text, res.translatedText, targetLang)) || "mymemory".equals(mode)) {
                return res;
            }
        }

        return TranslationAttempt.failed("none");
    }

    /**
     * Ensures the returned string is genuinely translated into the requested target language
     * (prevents echoing back untranslated English text or provider error banners).
     */
    boolean isValidTranslation(String sourceText, String translatedText, String targetLang) {
        if (!LanguageUtils.hasText(translatedText)) {
            return false;
        }
        String src = sourceText != null ? sourceText.trim() : "";
        String out = translatedText.trim();

        // Reject MyMemory rate-limit/error banners
        String upperOut = out.toUpperCase(Locale.ROOT);
        if (upperOut.contains("MYMEMORY WARNING") || upperOut.contains("QUERY LENGTH LIMIT") || upperOut.contains("PLEASE SELECT TWO DISTINCT LANGUAGES")) {
            return false;
        }

        if (!HAS_LATIN_WORDS.matcher(src).find()) {
            // Pure numbers/punctuation: unchanged output is acceptable
            return true;
        }

        if (LanguageUtils.LANG_SI.equals(targetLang)) {
            return HAS_SINHALA_SCRIPT.matcher(out).find();
        }
        if (LanguageUtils.LANG_TA.equals(targetLang)) {
            return HAS_TAMIL_SCRIPT.matcher(out).find();
        }

        return !out.equalsIgnoreCase(src);
    }

    private TranslationAttempt callGoogleCloudTranslate(String text, String sourceLang, String targetLang) {
        if (!LanguageUtils.hasText(googleApiKey)) {
            return TranslationAttempt.failed("google-cloud");
        }
        try {
            String url = "https://translation.googleapis.com/language/translate/v2?key="
                    + URLEncoder.encode(googleApiKey.trim(), StandardCharsets.UTF_8);

            Map<String, Object> payload = new LinkedHashMap<>();
            payload.put("q", text);
            payload.put("source", sourceLang);
            payload.put("target", targetLang);
            payload.put("format", "text");

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .timeout(Duration.ofMillis(timeoutMs))
                    .header("Content-Type", "application/json; charset=UTF-8")
                    .header("User-Agent", BROWSER_USER_AGENT)
                    .POST(HttpRequest.BodyPublishers.ofString(OBJECT_MAPPER.writeValueAsString(payload), StandardCharsets.UTF_8))
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
            if (response.statusCode() >= 200 && response.statusCode() < 300) {
                JsonNode root = OBJECT_MAPPER.readTree(response.body());
                JsonNode translations = root.path("data").path("translations");
                if (translations.isArray() && !translations.isEmpty()) {
                    String translated = translations.get(0).path("translatedText").asText(null);
                    if (LanguageUtils.hasText(translated)) {
                        return TranslationAttempt.ok(translated.trim(), "google-cloud");
                    }
                }
            }
        } catch (Exception e) {
            logger.warn("Google Cloud Translation failed for target {}: {}", targetLang, e.getMessage());
        }
        return TranslationAttempt.failed("google-cloud");
    }

    private TranslationAttempt callLibreTranslate(String text, String sourceLang, String targetLang) {
        if (!LanguageUtils.hasText(libreTranslateUrl)) {
            return TranslationAttempt.failed("libretranslate");
        }
        try {
            String base = libreTranslateUrl.trim();
            String url = base.endsWith("/translate") ? base : (base.endsWith("/") ? base + "translate" : base + "/translate");

            Map<String, Object> payload = new LinkedHashMap<>();
            payload.put("q", text);
            payload.put("source", sourceLang);
            payload.put("target", targetLang);
            payload.put("format", "text");
            if (LanguageUtils.hasText(libreTranslateApiKey)) {
                payload.put("api_key", libreTranslateApiKey.trim());
            }

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .timeout(Duration.ofMillis(timeoutMs))
                    .header("Content-Type", "application/json; charset=UTF-8")
                    .header("User-Agent", BROWSER_USER_AGENT)
                    .POST(HttpRequest.BodyPublishers.ofString(OBJECT_MAPPER.writeValueAsString(payload), StandardCharsets.UTF_8))
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
            if (response.statusCode() >= 200 && response.statusCode() < 300) {
                JsonNode root = OBJECT_MAPPER.readTree(response.body());
                String translated = root.path("translatedText").asText(null);
                if (LanguageUtils.hasText(translated)) {
                    return TranslationAttempt.ok(translated.trim(), "libretranslate");
                }
            }
        } catch (Exception e) {
            logger.warn("LibreTranslate failed for target {}: {}", targetLang, e.getMessage());
        }
        return TranslationAttempt.failed("libretranslate");
    }

    private TranslationAttempt callGoogleFreeTranslate(String text, String sourceLang, String targetLang) {
        try {
            List<String> chunks = chunkText(text, 1400);
            StringBuilder combined = new StringBuilder();

            for (int i = 0; i < chunks.size(); i++) {
                String chunk = chunks.get(i);
                if (!LanguageUtils.hasText(chunk)) {
                    if (i > 0) combined.append("\n");
                    continue;
                }

                String encoded = URLEncoder.encode(chunk, StandardCharsets.UTF_8);
                HttpRequest request;
                if (encoded.length() <= 1600) {
                    String url = "https://translate.googleapis.com/translate_a/single?client=gtx&sl="
                            + sourceLang + "&tl=" + targetLang + "&dt=t&q=" + encoded;
                    request = HttpRequest.newBuilder()
                            .uri(URI.create(url))
                            .timeout(Duration.ofMillis(timeoutMs))
                            .header("User-Agent", BROWSER_USER_AGENT)
                            .header("Accept", "application/json, text/plain, */*")
                            .header("Accept-Language", "en-US,en;q=0.9")
                            .GET()
                            .build();
                } else {
                    String url = "https://translate.googleapis.com/translate_a/single?client=gtx&sl="
                            + sourceLang + "&tl=" + targetLang + "&dt=t";
                    request = HttpRequest.newBuilder()
                            .uri(URI.create(url))
                            .timeout(Duration.ofMillis(timeoutMs))
                            .header("User-Agent", BROWSER_USER_AGENT)
                            .header("Accept", "application/json, text/plain, */*")
                            .header("Content-Type", "application/x-www-form-urlencoded; charset=UTF-8")
                            .POST(HttpRequest.BodyPublishers.ofString("q=" + encoded, StandardCharsets.UTF_8))
                            .build();
                }

                HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
                if (response.statusCode() < 200 || response.statusCode() >= 300) {
                    logger.warn("Google Translate GTX returned HTTP {} for target {}", response.statusCode(), targetLang);
                    return TranslationAttempt.failed("google-translate");
                }

                String chunkTranslated = parseGoogleGtxResponse(response.body());
                if (!LanguageUtils.hasText(chunkTranslated)) {
                    return TranslationAttempt.failed("google-translate");
                }
                if (i > 0) combined.append("\n");
                combined.append(chunkTranslated);
            }

            String translated = combined.toString().trim();
            if (LanguageUtils.hasText(translated)) {
                return TranslationAttempt.ok(translated, "google-translate");
            }
        } catch (Exception e) {
            logger.warn("Google Translate GTX endpoint failed for target {}: {}", targetLang, e.getMessage());
        }
        return TranslationAttempt.failed("google-translate");
    }

    private String parseGoogleGtxResponse(String body) throws Exception {
        JsonNode root = OBJECT_MAPPER.readTree(body);
        JsonNode segments = root.get(0);
        if (segments != null && segments.isArray()) {
            StringBuilder sb = new StringBuilder();
            for (JsonNode segment : segments) {
                if (segment != null && segment.isArray() && !segment.isEmpty() && !segment.get(0).isNull()) {
                    sb.append(segment.get(0).asText());
                }
            }
            return sb.toString().trim();
        }
        return null;
    }

    private TranslationAttempt callGoogleClients5Translate(String text, String sourceLang, String targetLang) {
        try {
            List<String> chunks = chunkText(text, 1200);
            StringBuilder combined = new StringBuilder();

            for (int i = 0; i < chunks.size(); i++) {
                String chunk = chunks.get(i);
                if (!LanguageUtils.hasText(chunk)) {
                    if (i > 0) combined.append("\n");
                    continue;
                }

                String encoded = URLEncoder.encode(chunk, StandardCharsets.UTF_8);
                String url = "https://clients5.google.com/translate_a/t?client=dict-chrome-ex&sl="
                        + sourceLang + "&tl=" + targetLang + "&q=" + encoded;

                HttpRequest request = HttpRequest.newBuilder()
                        .uri(URI.create(url))
                        .timeout(Duration.ofMillis(timeoutMs))
                        .header("User-Agent", BROWSER_USER_AGENT)
                        .header("Accept", "application/json, text/plain, */*")
                        .GET()
                        .build();

                HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
                if (response.statusCode() < 200 || response.statusCode() >= 300) {
                    return TranslationAttempt.failed("google-clients5");
                }

                JsonNode root = OBJECT_MAPPER.readTree(response.body());
                String chunkTranslated = null;
                if (root.isArray() && !root.isEmpty()) {
                    JsonNode first = root.get(0);
                    if (first.isTextual()) {
                        chunkTranslated = first.asText();
                    } else if (first.isArray() && !first.isEmpty() && first.get(0).isTextual()) {
                        chunkTranslated = first.get(0).asText();
                    }
                }
                if (!LanguageUtils.hasText(chunkTranslated)) {
                    return TranslationAttempt.failed("google-clients5");
                }
                if (i > 0) combined.append("\n");
                combined.append(chunkTranslated.trim());
            }

            String translated = combined.toString().trim();
            if (LanguageUtils.hasText(translated)) {
                return TranslationAttempt.ok(translated, "google-translate");
            }
        } catch (Exception e) {
            logger.warn("Google Clients5 endpoint failed for target {}: {}", targetLang, e.getMessage());
        }
        return TranslationAttempt.failed("google-clients5");
    }

    private TranslationAttempt callMyMemoryTranslate(String text, String sourceLang, String targetLang) {
        try {
            // MyMemory limits query length to ~500 chars; chunk by lines if longer
            List<String> chunks = chunkText(text, 450);
            StringBuilder combined = new StringBuilder();
            for (int i = 0; i < chunks.size(); i++) {
                String chunk = chunks.get(i);
                if (!LanguageUtils.hasText(chunk)) {
                    if (i > 0) combined.append("\n");
                    continue;
                }
                String encoded = URLEncoder.encode(chunk, StandardCharsets.UTF_8);
                String langPair = URLEncoder.encode(sourceLang + "|" + targetLang, StandardCharsets.UTF_8);
                String url = "https://api.mymemory.translated.net/get?q=" + encoded + "&langpair=" + langPair;

                HttpRequest request = HttpRequest.newBuilder()
                        .uri(URI.create(url))
                        .timeout(Duration.ofMillis(timeoutMs))
                        .header("User-Agent", BROWSER_USER_AGENT)
                        .header("Accept", "application/json")
                        .GET()
                        .build();

                HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
                if (response.statusCode() >= 200 && response.statusCode() < 300) {
                    JsonNode root = OBJECT_MAPPER.readTree(response.body());
                    int responseStatus = root.path("responseStatus").asInt(0);
                    String translated = root.path("responseData").path("translatedText").asText(null);
                    if (responseStatus == 200 && LanguageUtils.hasText(translated)) {
                        if (i > 0) combined.append("\n");
                        combined.append(translated.trim());
                        continue;
                    }
                }
                return TranslationAttempt.failed("mymemory");
            }
            String result = combined.toString().trim();
            if (LanguageUtils.hasText(result)) {
                return TranslationAttempt.ok(result, "mymemory");
            }
        } catch (Exception e) {
            logger.warn("MyMemory translation failed for target {}: {}", targetLang, e.getMessage());
        }
        return TranslationAttempt.failed("mymemory");
    }

    /**
     * Handles structured financial metric strings offline (e.g., "Rs. 4,850M+", "Up to Rs. 25M",
     * "60 Months", "5% p.a.", "12 Months Grace Period"). Returns null if non-metric English prose remains.
     */
    String translateMetricExpression(String text, String targetLang) {
        if (!LanguageUtils.hasText(text)) return null;
        String work = text.trim();
        boolean isSi = LanguageUtils.LANG_SI.equals(targetLang);
        boolean isTa = LanguageUtils.LANG_TA.equals(targetLang);
        if (!isSi && !isTa) return null;

        String replaced = work;
        replaced = replaced.replaceAll("(?i)\\bUp to\\s+", isSi ? "උපරිම " : "அதிகபட்சம் ");
        replaced = replaced.replaceAll("(?i)\\bMaximum\\s+", isSi ? "උපරිම " : "அதிகபட்சம் ");
        replaced = replaced.replaceAll("(?i)\\bRs\\.\\s*", isSi ? "රු. " : "ரூ. ");
        replaced = replaced.replaceAll("(?i)\\bLKR\\s*", isSi ? "රු. " : "ரூ. ");
        replaced = replaced.replaceAll("(?i)(\\d[\\d,.]*)\\s*Million\\b", isSi ? "$1 මිලියන" : "$1 மில்லியன்");
        replaced = replaced.replaceAll("(?i)(\\d[\\d,.]*)\\s*Billion\\b", isSi ? "$1 බිලියන" : "$1 பில்லியன்");
        replaced = replaced.replaceAll("(?i)(\\d[\\d,.]*)\\s*M\\b", isSi ? "$1 මිලියන" : "$1 மில்லியன்");
        replaced = replaced.replaceAll("(?i)(\\d[\\d,.]*)\\s*B\\b", isSi ? "$1 බිලියන" : "$1 பில்லியன்");
        replaced = replaced.replaceAll("(?i)\\bMonths\\b", isSi ? "මාස" : "மாதங்கள்");
        replaced = replaced.replaceAll("(?i)\\bMonth\\b", isSi ? "මාසය" : "மாதம்");
        replaced = replaced.replaceAll("(?i)\\bYears\\b", isSi ? "වසර" : "ஆண்டுகள்");
        replaced = replaced.replaceAll("(?i)\\bYear\\b", isSi ? "වසර" : "ஆண்டு");
        replaced = replaced.replaceAll("(?i)\\bp\\.a\\.", isSi ? "වාර්ෂිකව" : "ஆண்டுக்கு");
        replaced = replaced.replaceAll("(?i)\\bper annum\\b", isSi ? "වාර්ෂිකව" : "ஆண்டுக்கு");
        replaced = replaced.replaceAll("(?i)\\bGrace Period\\b", isSi ? "සහන කාලය" : "சலுகைக் காலம்");

        // Accept ONLY if something actually translated AND no leftover Latin words remain
        if (!replaced.equals(work) && !HAS_LATIN_WORDS.matcher(replaced).find()) {
            return replaced;
        }
        return null;
    }

    private List<String> normalizeTargets(List<String> raw) {
        List<String> targets = new ArrayList<>();
        if (raw == null || raw.isEmpty()) {
            targets.add(LanguageUtils.LANG_SI);
            targets.add(LanguageUtils.LANG_TA);
            return targets;
        }
        for (String lang : raw) {
            String normalized = LanguageUtils.normalizeLanguage(lang);
            if (normalized != null && !targets.contains(normalized)) {
                targets.add(normalized);
            }
        }
        if (targets.isEmpty()) {
            targets.add(LanguageUtils.LANG_SI);
            targets.add(LanguageUtils.LANG_TA);
        }
        return targets;
    }

    private List<String> chunkText(String text, int maxLen) {
        if (text.length() <= maxLen) {
            return List.of(text);
        }
        List<String> chunks = new ArrayList<>();
        String[] lines = text.split("\\r?\\n");
        StringBuilder current = new StringBuilder();
        for (String line : lines) {
            if (current.length() + line.length() + 1 > maxLen && current.length() > 0) {
                chunks.add(current.toString());
                current.setLength(0);
            }
            if (line.length() > maxLen) {
                int start = 0;
                while (start < line.length()) {
                    int end = Math.min(start + maxLen, line.length());
                    chunks.add(line.substring(start, end));
                    start = end;
                }
            } else {
                if (current.length() > 0) current.append("\n");
                current.append(line);
            }
        }
        if (current.length() > 0) {
            chunks.add(current.toString());
        }
        return chunks;
    }

    String lookupGlossary(String text, String targetLang) {
        if (text == null) return null;
        Map<String, String> entry = DOMAIN_GLOSSARY.get(text.trim().toLowerCase(Locale.ROOT));
        return entry != null ? entry.get(targetLang) : null;
    }

    private static Map<String, Map<String, String>> buildGlossary() {
        Map<String, Map<String, String>> g = new HashMap<>();

        // Official Sri Lankan Government & DFD Institutional Names
        g.put("department of development finance", Map.of(
                "si", "සංවර්ධන මූල්‍ය දෙපාර්තමේන්තුව",
                "ta", "அபிவிருத்தி நிதித் திணைக்களம்"
        ));
        g.put("ministry of finance, planning and economic development", Map.of(
                "si", "මුදල්, ක්‍රමසම්පාදන සහ ආර්ථික සංවර්ධන අමාත්‍යාංශය",
                "ta", "நிதி, திட்டமிடல் மற்றும் பொருளாதார அபிவிருத்தி அமைச்சு"
        ));
        g.put("general treasury", Map.of(
                "si", "මහා භාණ්ඩාගාරය",
                "ta", "பொதுத் திறைசேரி"
        ));

        // Portal Section Titles & Categories
        g.put("publications & reports", Map.of(
                "si", "ප්‍රකාශන සහ වාර්තා",
                "ta", "வெளியீடுகள் மற்றும் அறிக்கைகள்"
        ));
        g.put("loan schemes", Map.of(
                "si", "ණය යෝජනා ක්‍රම",
                "ta", "கடன் திட்டங்கள்"
        ));
        g.put("loan schemes & financial services", Map.of(
                "si", "ණය යෝජනා ක්‍රම සහ මූල්‍ය සේවා",
                "ta", "கடன் திட்டங்கள் மற்றும் நிதிச் சேவைகள்"
        ));
        g.put("our team", Map.of(
                "si", "අපගේ කණ්ඩායම",
                "ta", "எமது குழு"
        ));
        g.put("photo gallery", Map.of(
                "si", "ඡායාරූප ගැලරිය",
                "ta", "புகைப்படக் காட்சியகம்"
        ));
        g.put("latest news & announcements", Map.of(
                "si", "නවතම පුවත් සහ නිවේදන",
                "ta", "சமீபத்திய செய்திகள் மற்றும் அறிவிப்புகள்"
        ));
        g.put("key impact metrics", Map.of(
                "si", "ප්‍රධාන ප්‍රතිඵල දර්ශක",
                "ta", "முக்கிய தாக்க அளவீடுகள்"
        ));
        g.put("right to information", Map.of(
                "si", "තොරතුරු දැනගැනීමේ අයිතිය (RTI)",
                "ta", "தகவல் அறியும் உரிமை (RTI)"
        ));
        g.put("rti", Map.of(
                "si", "තොරතුරු දැනගැනීමේ අයිතිය (RTI)",
                "ta", "தகவல் அறியும் உரிமை (RTI)"
        ));

        // Gallery Categories
        g.put("workshops", Map.of(
                "si", "වැඩමුළු",
                "ta", "பயிற்சிப் பட்டறைகள்"
        ));
        g.put("field visits", Map.of(
                "si", "ක්ෂේත්‍ර චාරිකා",
                "ta", "கள விஜயங்கள்"
        ));
        g.put("institutional", Map.of(
                "si", "ආයතනික",
                "ta", "நிறுவன நிகழ்வுகள்"
        ));

        // Publication Types
        g.put("annual report", Map.of(
                "si", "වාර්ෂික වාර්තාව",
                "ta", "வருடாந்த அறிக்கை"
        ));
        g.put("annual performance report", Map.of(
                "si", "වාර්ෂික කාර්ය සාධන වාර්තාව",
                "ta", "வருடாந்த செயலாற்றுகை அறிக்கை"
        ));
        g.put("action plan", Map.of(
                "si", "ක්‍රියාකාරී සැලැස්ම",
                "ta", "செயல் திட்டம்"
        ));
        g.put("circular", Map.of(
                "si", "චක්‍රලේඛය",
                "ta", "சுற்றறிக்கை"
        ));

        // Scheme Categories & Financial Terms
        g.put("interest subsidy loan schemes", Map.of(
                "si", "පොලී සහනාධාර ණය යෝජනා ක්‍රම",
                "ta", "வட்டி மானியக் கடன் திட்டங்கள்"
        ));
        g.put("msme revitalization", Map.of(
                "si", "සුළු හා මධ්‍ය පරිමාණ ව්‍යවසාය පුනර්ජීවනය",
                "ta", "நுண், சிறு மற்றும் நடுத்தர தொழில் முயற்சி புத்துயிர்ப்பு"
        ));
        g.put("agriculture & livestock", Map.of(
                "si", "කෘෂිකර්ම සහ පශු සම්පත්",
                "ta", "விவசாயம் மற்றும் கால்நடை வளர்ப்பு"
        ));
        g.put("green energy", Map.of(
                "si", "හරිත බලශක්ති",
                "ta", "பசுமை எரிசக்தி"
        ));
        g.put("preservation & storage", Map.of(
                "si", "සංරක්ෂණ සහ ගබඩා පහසුකම්",
                "ta", "பாதுகாப்பு மற்றும் களஞ்சியசாலை வசதிகள்"
        ));
        g.put("working capital", Map.of(
                "si", "කාරක ප්‍රාග්ධනය",
                "ta", "நடைமுறை மூலதனம்"
        ));
        g.put("investment & combined", Map.of(
                "si", "ආයෝජන සහ ඒකාබද්ධ",
                "ta", "முதலீடு மற்றும் இணைந்த கடன்"
        ));
        g.put("grace period", Map.of(
                "si", "සහන කාලය",
                "ta", "சலுகைக் காலம்"
        ));
        g.put("repayment period", Map.of(
                "si", "ආපසු ගෙවීමේ කාලය",
                "ta", "மீளச் செலுத்தும் காலம்"
        ));
        g.put("interest subsidy", Map.of(
                "si", "පොලී සහනාධාරය",
                "ta", "வட்டி மானியம்"
        ));
        g.put("refinance loan scheme", Map.of(
                "si", "ප්‍රතිමූල්‍ය ණය යෝජනා ක්‍රමය",
                "ta", "மறுநிதியளிப்பு கடன் திட்டம்"
        ));
        g.put("coverage / locations", Map.of(
                "si", "ආවරණය / ස්ථාන",
                "ta", "பரப்பளவு / இடங்கள்"
        ));
        g.put("managing partner", Map.of(
                "si", "කළමනාකරණ හවුල්කරු",
                "ta", "முகாமைத்துவ பங்காளர்"
        ));
        g.put("supervision", Map.of(
                "si", "අධීක්ෂණය",
                "ta", "மேற்பார்வை"
        ));
        g.put("core facilities", Map.of(
                "si", "ප්‍රධාන පහසුකම්",
                "ta", "முக்கிய வசதிகள்"
        ));
        g.put("island-wide", Map.of(
                "si", "දිවයින පුරා",
                "ta", "நாடு முழுவதும்"
        ));

        // Team Designations
        g.put("director general", Map.of(
                "si", "අධ්‍යක්ෂ ජනරාල්",
                "ta", "பணிப்பாளர் நாயகம்"
        ));
        g.put("additional director general", Map.of(
                "si", "අතිරේක අධ්‍යක්ෂ ජනරාල්",
                "ta", "மேலதிக பணிப்பாளர் நாயகம்"
        ));
        g.put("director", Map.of(
                "si", "අධ්‍යක්ෂ",
                "ta", "பணிப்பாளர்"
        ));
        g.put("director (acting)", Map.of(
                "si", "අධ්‍යක්ෂ (වැඩබලන)",
                "ta", "பணிப்பாளர் (பதில்)"
        ));
        g.put("deputy director", Map.of(
                "si", "නියෝජ්‍ය අධ්‍යක්ෂ",
                "ta", "பிரதிப் பணிப்பாளர்"
        ));
        g.put("assistant director", Map.of(
                "si", "සහකාර අධ්‍යක්ෂ",
                "ta", "உதவிப் பணிப்பாளர்"
        ));
        g.put("director admin", Map.of(
                "si", "අධ්‍යක්ෂ (පරිපාලන)",
                "ta", "பணிப்பாளர் (நிர்வாகம்)"
        ));
        g.put("director finance", Map.of(
                "si", "අධ්‍යක්ෂ (මූල්‍ය)",
                "ta", "பணிப்பாளர் (நிதி)"
        ));
        g.put("deputy director finance", Map.of(
                "si", "නියෝජ්‍ය අධ්‍යක්ෂ (මූල්‍ය)",
                "ta", "பிரதிப் பணிப்பாளர் (நிதி)"
        ));
        g.put("development officer", Map.of(
                "si", "සංවර්ධන නිලධාරී",
                "ta", "அபிவிருத்தி உத்தியோகத்தர்"
        ));
        g.put("chief management service officer", Map.of(
                "si", "ප්‍රධාන කළමනාකරණ සේවා නිලධාරී",
                "ta", "பிரதம முகாமைத்துவ சேவை உத்தியோகத்தர்"
        ));
        g.put("information officer", Map.of(
                "si", "තොරතුරු නිලධාරී",
                "ta", "தகவல் உத்தியோகத்தர்"
        ));

        // Team Divisions
        g.put("executive directorate", Map.of(
                "si", "විධායක අධ්‍යක්ෂක කාර්යාලය",
                "ta", "நிறைவேற்றுப் பணிப்பாளர் பிரிவு"
        ));
        g.put("financial solution", Map.of(
                "si", "මූල්‍ය විසඳුම් අංශය",
                "ta", "நிதித் தீர்வுப் பிரிவு"
        ));
        g.put("market access & development", Map.of(
                "si", "වෙළඳපොළ ප්‍රවේශ සහ සංවර්ධන අංශය",
                "ta", "சந்தை அணுகல் மற்றும் அபிவிருத்திப் பிரிவு"
        ));
        g.put("admin and accounts", Map.of(
                "si", "පරිපාලන සහ ගිණුම් අංශය",
                "ta", "நிர்வாகம் மற்றும் கணக்குப் பிரிவு"
        ));

        // Homepage Metrics Labels
        g.put("refinance beneficiaries", Map.of(
                "si", "ප්‍රතිමූල්‍ය ප්‍රතිලාභීන්",
                "ta", "மறுநிதியளிப்பு பயனாளிகள்"
        ));
        g.put("interest subsidies", Map.of(
                "si", "පොලී සහනාධාර",
                "ta", "வட்டி மானியங்கள்"
        ));
        g.put("partner banks", Map.of(
                "si", "හවුල්කාර බැංකු",
                "ta", "பங்குதாரர் வங்கிகள்"
        ));
        g.put("active loan schemes", Map.of(
                "si", "සක්‍රිය ණය යෝජනා ක්‍රම",
                "ta", "செயலில் உள்ள கடன் திட்டங்கள்"
        ));
        g.put("total funds disbursed", Map.of(
                "si", "මුදාහළ මුළු අරමුදල්",
                "ta", "வழங்கப்பட்ட மொத்த நிதி"
        ));

        return Collections.unmodifiableMap(g);
    }

    static final class TranslationAttempt {
        final boolean success;
        final String translatedText;
        final String provider;

        private TranslationAttempt(boolean success, String translatedText, String provider) {
            this.success = success;
            this.translatedText = translatedText;
            this.provider = provider;
        }

        static TranslationAttempt ok(String text, String provider) {
            return new TranslationAttempt(true, text, provider);
        }

        static TranslationAttempt failed(String provider) {
            return new TranslationAttempt(false, null, provider);
        }
    }
}
