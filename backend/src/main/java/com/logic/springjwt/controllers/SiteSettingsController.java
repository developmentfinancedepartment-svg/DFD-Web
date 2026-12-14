package com.logic.springjwt.controllers;

import com.logic.springjwt.models.SiteSettings;
import com.logic.springjwt.services.SiteSettingsService;
import com.logic.springjwt.utils.LanguageUtils;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@CrossOrigin(originPatterns = "*", allowCredentials = "true", maxAge = 3600)
@RestController
public class SiteSettingsController {

    private final SiteSettingsService siteSettingsService;

    public SiteSettingsController(SiteSettingsService siteSettingsService) {
        this.siteSettingsService = siteSettingsService;
    }

    @GetMapping({"/api/settings", "/api/public/settings", "/api/v1/settings"})
    public ResponseEntity<SiteSettings> getPublicSettings(
            @RequestParam(value = "lang", required = false) String lang,
            @RequestHeader(value = "Accept-Language", required = false) String acceptLanguage
    ) {
        String resolvedLang = LanguageUtils.resolveLanguage(lang, acceptLanguage);
        SiteSettings settings = siteSettingsService.getSiteSettings();
        settings.applyLanguage(resolvedLang);
        return ResponseEntity.ok(settings);
    }

    @GetMapping({"/api/admin/settings", "/api/v1/admin/settings"})
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'CONTENT_ADMIN')")
    public ResponseEntity<SiteSettings> getAdminSettings(
            @RequestParam(value = "lang", required = false) String lang,
            @RequestHeader(value = "Accept-Language", required = false) String acceptLanguage
    ) {
        String resolvedLang = LanguageUtils.resolveLanguage(lang, acceptLanguage);
        SiteSettings settings = siteSettingsService.getSiteSettings();
        settings.applyLanguage(resolvedLang);
        return ResponseEntity.ok(settings);
    }

    @PutMapping({"/api/admin/settings", "/api/v1/admin/settings"})
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'CONTENT_ADMIN')")
    public ResponseEntity<SiteSettings> updateSiteSettings(@RequestBody SiteSettings siteSettings) {
        return ResponseEntity.ok(siteSettingsService.updateSiteSettings(siteSettings));
    }
}
