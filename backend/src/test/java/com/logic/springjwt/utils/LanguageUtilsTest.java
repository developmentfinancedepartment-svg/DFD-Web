package com.logic.springjwt.utils;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class LanguageUtilsTest {

    @Test
    void testResolveLanguageFromQueryParam() {
        assertEquals("si", LanguageUtils.resolveLanguage("si", "en-US,en;q=0.9"));
        assertEquals("ta", LanguageUtils.resolveLanguage("ta-LK", "si-LK"));
        assertEquals("en", LanguageUtils.resolveLanguage("en", "si-LK,si;q=0.9"));
    }

    @Test
    void testResolveLanguageFromAcceptLanguageHeader() {
        assertEquals("si", LanguageUtils.resolveLanguage(null, "si-LK,si;q=0.9,en-US;q=0.8"));
        assertEquals("ta", LanguageUtils.resolveLanguage("", "en-US;q=0.5,ta-LK;q=0.9,si;q=0.7"));
        assertEquals("en", LanguageUtils.resolveLanguage(null, "fr-FR,de;q=0.8"));
        assertEquals("en", LanguageUtils.resolveLanguage(null, null));
    }

    @Test
    void testPickLocalizedWithCleanEnglishFallback() {
        assertEquals("Sinhala Title", LanguageUtils.pickLocalized("si", "English Title", "Sinhala Title", "Tamil Title"));
        assertEquals("Tamil Title", LanguageUtils.pickLocalized("ta", "English Title", "Sinhala Title", "Tamil Title"));
        assertEquals("English Title", LanguageUtils.pickLocalized("en", "English Title", "Sinhala Title", "Tamil Title"));
        assertEquals("English Title", LanguageUtils.pickLocalized("si", "English Title", null, "Tamil Title"));
        assertEquals("English Title", LanguageUtils.pickLocalized("ta", "English Title", "Sinhala Title", "   "));
    }
}
