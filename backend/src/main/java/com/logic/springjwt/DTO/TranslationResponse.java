package com.logic.springjwt.DTO;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class TranslationResponse {

    private String sourceLang;
    private String sourceText;
    private Map<String, String> translations = new LinkedHashMap<>();
    private String provider;
    private boolean partial;
    private boolean success = true;
    private List<String> failedTargets = new ArrayList<>();
    private List<String> warnings = new ArrayList<>();

    public TranslationResponse() {
    }

    public TranslationResponse(String sourceLang, String sourceText, Map<String, String> translations, String provider, boolean partial, List<String> warnings) {
        this(sourceLang, sourceText, translations, provider, partial, !partial, List.of(), warnings);
    }

    public TranslationResponse(
            String sourceLang,
            String sourceText,
            Map<String, String> translations,
            String provider,
            boolean partial,
            boolean success,
            List<String> failedTargets,
            List<String> warnings
    ) {
        this.sourceLang = sourceLang;
        this.sourceText = sourceText;
        if (translations != null) {
            this.translations = translations;
        }
        this.provider = provider;
        this.partial = partial;
        this.success = success;
        if (failedTargets != null) {
            this.failedTargets = new ArrayList<>(failedTargets);
        }
        if (warnings != null) {
            this.warnings = new ArrayList<>(warnings);
        }
    }

    public String getSourceLang() {
        return sourceLang;
    }

    public void setSourceLang(String sourceLang) {
        this.sourceLang = sourceLang;
    }

    public String getSourceText() {
        return sourceText;
    }

    public void setSourceText(String sourceText) {
        this.sourceText = sourceText;
    }

    public Map<String, String> getTranslations() {
        return translations;
    }

    public void setTranslations(Map<String, String> translations) {
        this.translations = translations != null ? translations : new LinkedHashMap<>();
    }

    @JsonInclude(JsonInclude.Include.NON_NULL)
    public String getSi() {
        return translations != null ? translations.get("si") : null;
    }

    @JsonInclude(JsonInclude.Include.NON_NULL)
    public String getTa() {
        return translations != null ? translations.get("ta") : null;
    }

    @JsonInclude(JsonInclude.Include.NON_NULL)
    public String getEn() {
        return translations != null ? translations.get("en") : null;
    }

    public String getProvider() {
        return provider;
    }

    public void setProvider(String provider) {
        this.provider = provider;
    }

    public boolean isPartial() {
        return partial;
    }

    public void setPartial(boolean partial) {
        this.partial = partial;
    }

    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    public List<String> getFailedTargets() {
        return failedTargets;
    }

    public void setFailedTargets(List<String> failedTargets) {
        this.failedTargets = failedTargets != null ? failedTargets : new ArrayList<>();
    }

    public List<String> getWarnings() {
        return warnings;
    }

    public void setWarnings(List<String> warnings) {
        this.warnings = warnings != null ? warnings : new ArrayList<>();
    }
}
