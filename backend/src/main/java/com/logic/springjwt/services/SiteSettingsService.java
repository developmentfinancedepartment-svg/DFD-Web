package com.logic.springjwt.services;

import com.logic.springjwt.models.HomeStats;
import com.logic.springjwt.models.SiteSettings;
import com.logic.springjwt.repository.SiteSettingsRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class SiteSettingsService {

    private static final Logger logger = LoggerFactory.getLogger(SiteSettingsService.class);

    private final SiteSettingsRepository siteSettingsRepository;
    private final HomeStatsService homeStatsService;

    public SiteSettingsService(SiteSettingsRepository siteSettingsRepository, HomeStatsService homeStatsService) {
        this.siteSettingsRepository = siteSettingsRepository;
        this.homeStatsService = homeStatsService;
    }

    public SiteSettings getSiteSettings() {
        SiteSettings settings = siteSettingsRepository.findFirstByOrderByIdAsc()
                .orElseGet(this::initDefaultSettings);
        if (homeStatsService != null) {
            HomeStats stats = homeStatsService.getHomeStats();
            settings.setHomepageMetrics(stats);
        }
        return settings;
    }

    public SiteSettings initDefaultSettings() {
        SiteSettings defaults = new SiteSettings();
        defaults.setSiteTitle("Department of Development Finance");
        defaults.setSiteSubtitle("Ministry of Finance, Planning and Economic Development");
        defaults.setSchemesSectionTitle("Loan Schemes & Financial Services");
        defaults.setPublicationsSectionTitle("Publications & Reports");
        defaults.setNewsSectionTitle("Latest News & Announcements");
        defaults.setGallerySectionTitle("Photo Gallery");
        defaults.setTeamSectionTitle("Our Team");
        defaults.setMetricsSectionTitle("Key Impact Metrics");
        defaults.setUpdatedAt(LocalDateTime.now());
        SiteSettings saved = siteSettingsRepository.save(defaults);
        logger.info("Initialized default SiteSettings: ID={}", saved.getId());
        return saved;
    }

    public SiteSettings updateSiteSettings(SiteSettings updated) {
        SiteSettings existing = siteSettingsRepository.findFirstByOrderByIdAsc()
                .orElseGet(this::initDefaultSettings);

        if (updated.getSiteTitleRaw() != null) existing.setSiteTitle(updated.getSiteTitleRaw().trim());
        if (updated.getSiteTitleSi() != null) existing.setSiteTitleSi(updated.getSiteTitleSi().trim());
        if (updated.getSiteTitleTa() != null) existing.setSiteTitleTa(updated.getSiteTitleTa().trim());

        if (updated.getSiteSubtitleRaw() != null) existing.setSiteSubtitle(updated.getSiteSubtitleRaw().trim());
        if (updated.getSiteSubtitleSi() != null) existing.setSiteSubtitleSi(updated.getSiteSubtitleSi().trim());
        if (updated.getSiteSubtitleTa() != null) existing.setSiteSubtitleTa(updated.getSiteSubtitleTa().trim());

        if (updated.getHeroTitleRaw() != null) existing.setHeroTitle(updated.getHeroTitleRaw().trim());
        if (updated.getHeroTitleSi() != null) existing.setHeroTitleSi(updated.getHeroTitleSi().trim());
        if (updated.getHeroTitleTa() != null) existing.setHeroTitleTa(updated.getHeroTitleTa().trim());

        if (updated.getHeroSubtitleRaw() != null) existing.setHeroSubtitle(updated.getHeroSubtitleRaw().trim());
        if (updated.getHeroSubtitleSi() != null) existing.setHeroSubtitleSi(updated.getHeroSubtitleSi().trim());
        if (updated.getHeroSubtitleTa() != null) existing.setHeroSubtitleTa(updated.getHeroSubtitleTa().trim());

        if (updated.getSchemesSectionTitleRaw() != null) existing.setSchemesSectionTitle(updated.getSchemesSectionTitleRaw().trim());
        if (updated.getSchemesSectionTitleSi() != null) existing.setSchemesSectionTitleSi(updated.getSchemesSectionTitleSi().trim());
        if (updated.getSchemesSectionTitleTa() != null) existing.setSchemesSectionTitleTa(updated.getSchemesSectionTitleTa().trim());

        if (updated.getPublicationsSectionTitleRaw() != null) existing.setPublicationsSectionTitle(updated.getPublicationsSectionTitleRaw().trim());
        if (updated.getPublicationsSectionTitleSi() != null) existing.setPublicationsSectionTitleSi(updated.getPublicationsSectionTitleSi().trim());
        if (updated.getPublicationsSectionTitleTa() != null) existing.setPublicationsSectionTitleTa(updated.getPublicationsSectionTitleTa().trim());

        if (updated.getNewsSectionTitleRaw() != null) existing.setNewsSectionTitle(updated.getNewsSectionTitleRaw().trim());
        if (updated.getNewsSectionTitleSi() != null) existing.setNewsSectionTitleSi(updated.getNewsSectionTitleSi().trim());
        if (updated.getNewsSectionTitleTa() != null) existing.setNewsSectionTitleTa(updated.getNewsSectionTitleTa().trim());

        if (updated.getGallerySectionTitleRaw() != null) existing.setGallerySectionTitle(updated.getGallerySectionTitleRaw().trim());
        if (updated.getGallerySectionTitleSi() != null) existing.setGallerySectionTitleSi(updated.getGallerySectionTitleSi().trim());
        if (updated.getGallerySectionTitleTa() != null) existing.setGallerySectionTitleTa(updated.getGallerySectionTitleTa().trim());

        if (updated.getTeamSectionTitleRaw() != null) existing.setTeamSectionTitle(updated.getTeamSectionTitleRaw().trim());
        if (updated.getTeamSectionTitleSi() != null) existing.setTeamSectionTitleSi(updated.getTeamSectionTitleSi().trim());
        if (updated.getTeamSectionTitleTa() != null) existing.setTeamSectionTitleTa(updated.getTeamSectionTitleTa().trim());

        if (updated.getMetricsSectionTitleRaw() != null) existing.setMetricsSectionTitle(updated.getMetricsSectionTitleRaw().trim());
        if (updated.getMetricsSectionTitleSi() != null) existing.setMetricsSectionTitleSi(updated.getMetricsSectionTitleSi().trim());
        if (updated.getMetricsSectionTitleTa() != null) existing.setMetricsSectionTitleTa(updated.getMetricsSectionTitleTa().trim());

        if (updated.getFooterNoteRaw() != null) existing.setFooterNote(updated.getFooterNoteRaw().trim());
        if (updated.getFooterNoteSi() != null) existing.setFooterNoteSi(updated.getFooterNoteSi().trim());
        if (updated.getFooterNoteTa() != null) existing.setFooterNoteTa(updated.getFooterNoteTa().trim());

        if (updated.getCustomLabelsRaw() != null) existing.setCustomLabelsRaw(updated.getCustomLabelsRaw());
        if (updated.getCustomLabelsSiRaw() != null) existing.setCustomLabelsSiRaw(updated.getCustomLabelsSiRaw());
        if (updated.getCustomLabelsTaRaw() != null) existing.setCustomLabelsTaRaw(updated.getCustomLabelsTaRaw());

        existing.setUpdatedAt(LocalDateTime.now());
        SiteSettings saved = siteSettingsRepository.save(existing);
        if (homeStatsService != null) {
            saved.setHomepageMetrics(homeStatsService.getHomeStats());
        }
        return saved;
    }
}
