package com.logic.springjwt.DTO;

import java.util.Collections;
import java.util.List;

public class TranslationRequest {

    private String text;
    private String sourceLang = "en";
    private List<String> targetLangs;
    private String targetLang;

    public TranslationRequest() {
    }

    public TranslationRequest(String text, List<String> targetLangs) {
        this.text = text;
        this.targetLangs = targetLangs;
    }

    public TranslationRequest(String text, String sourceLang, List<String> targetLangs) {
        this.text = text;
        this.sourceLang = sourceLang;
        this.targetLangs = targetLangs;
    }

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }

    public String getSourceLang() {
        return sourceLang;
    }

    public void setSourceLang(String sourceLang) {
        this.sourceLang = sourceLang;
    }

    public List<String> getTargetLangs() {
        if ((targetLangs == null || targetLangs.isEmpty()) && targetLang != null && !targetLang.trim().isEmpty()) {
            return Collections.singletonList(targetLang.trim());
        }
        return targetLangs;
    }

    public void setTargetLangs(List<String> targetLangs) {
        this.targetLangs = targetLangs;
    }

    public String getTargetLang() {
        return targetLang;
    }

    public void setTargetLang(String targetLang) {
        this.targetLang = targetLang;
    }
}
