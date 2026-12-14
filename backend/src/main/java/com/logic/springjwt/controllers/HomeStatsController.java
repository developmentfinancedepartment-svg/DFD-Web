package com.logic.springjwt.controllers;

import com.logic.springjwt.models.HomeStats;
import com.logic.springjwt.services.HomeStatsService;
import com.logic.springjwt.utils.LanguageUtils;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@CrossOrigin(originPatterns = "*", allowCredentials = "true", maxAge = 3600)
@RestController
public class HomeStatsController {

    private final HomeStatsService homeStatsService;

    public HomeStatsController(HomeStatsService homeStatsService) {
        this.homeStatsService = homeStatsService;
    }

    @GetMapping({"/api/public/home-stats", "/api/home-stats"})
    public ResponseEntity<HomeStats> getPublicHomeStats(
            @RequestParam(value = "lang", required = false) String lang,
            @RequestHeader(value = "Accept-Language", required = false) String acceptLanguage
    ) {
        String resolvedLang = LanguageUtils.resolveLanguage(lang, acceptLanguage);
        return ResponseEntity.ok(homeStatsService.getHomeStats().applyLanguage(resolvedLang));
    }

    @GetMapping("/api/admin/home-stats")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'CONTENT_ADMIN')")
    public ResponseEntity<HomeStats> getAdminHomeStats(
            @RequestParam(value = "lang", required = false) String lang,
            @RequestHeader(value = "Accept-Language", required = false) String acceptLanguage
    ) {
        String resolvedLang = LanguageUtils.resolveLanguage(lang, acceptLanguage);
        return ResponseEntity.ok(homeStatsService.getHomeStats().applyLanguage(resolvedLang));
    }

    @PutMapping("/api/admin/home-stats")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'CONTENT_ADMIN')")
    public ResponseEntity<HomeStats> updateHomeStats(@RequestBody HomeStats homeStats) {
        return ResponseEntity.ok(homeStatsService.updateHomeStats(homeStats));
    }
}
