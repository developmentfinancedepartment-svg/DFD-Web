package com.logic.springjwt.models;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.logic.springjwt.utils.LanguageUtils;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "site_settings")
public class SiteSettings {

    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "site_title")
    private String siteTitle = "Department of Development Finance";

    @Column(name = "site_title_si")
    private String siteTitleSi;

    @Column(name = "site_title_ta")
    private String siteTitleTa;

    @Column(name = "site_subtitle")
    private String siteSubtitle = "Ministry of Finance, Planning and Economic Development";

    @Column(name = "site_subtitle_si")
    private String siteSubtitleSi;

    @Column(name = "site_subtitle_ta")
    private String siteSubtitleTa;

    @Column(name = "hero_title")
    private String heroTitle;

    @Column(name = "hero_title_si")
    private String heroTitleSi;

    @Column(name = "hero_title_ta")
    private String heroTitleTa;

    @Column(name = "hero_subtitle", columnDefinition = "TEXT")
    private String heroSubtitle;

    @Column(name = "hero_subtitle_si", columnDefinition = "TEXT")
    private String heroSubtitleSi;

    @Column(name = "hero_subtitle_ta", columnDefinition = "TEXT")
    private String heroSubtitleTa;

    @Column(name = "schemes_section_title")
    private String schemesSectionTitle = "Loan Schemes & Financial Services";

    @Column(name = "schemes_section_title_si")
    private String schemesSectionTitleSi;

    @Column(name = "schemes_section_title_ta")
    private String schemesSectionTitleTa;

    @Column(name = "publications_section_title")
    private String publicationsSectionTitle = "Publications & Reports";

    @Column(name = "publications_section_title_si")
    private String publicationsSectionTitleSi;

    @Column(name = "publications_section_title_ta")
    private String publicationsSectionTitleTa;

    @Column(name = "news_section_title")
    private String newsSectionTitle = "Latest News & Announcements";

    @Column(name = "news_section_title_si")
    private String newsSectionTitleSi;

    @Column(name = "news_section_title_ta")
    private String newsSectionTitleTa;

    @Column(name = "gallery_section_title")
    private String gallerySectionTitle = "Photo Gallery";

    @Column(name = "gallery_section_title_si")
    private String gallerySectionTitleSi;

    @Column(name = "gallery_section_title_ta")
    private String gallerySectionTitleTa;

    @Column(name = "team_section_title")
    private String teamSectionTitle = "Our Team";

    @Column(name = "team_section_title_si")
    private String teamSectionTitleSi;

    @Column(name = "team_section_title_ta")
    private String teamSectionTitleTa;

    @Column(name = "metrics_section_title")
    private String metricsSectionTitle = "Key Impact Metrics";

    @Column(name = "metrics_section_title_si")
    private String metricsSectionTitleSi;

    @Column(name = "metrics_section_title_ta")
    private String metricsSectionTitleTa;

    @Column(name = "footer_note", columnDefinition = "TEXT")
    private String footerNote;

    @Column(name = "footer_note_si", columnDefinition = "TEXT")
    private String footerNoteSi;

    @Column(name = "footer_note_ta", columnDefinition = "TEXT")
    private String footerNoteTa;

    @Column(name = "custom_labels", columnDefinition = "TEXT")
    private String customLabels;

    @Column(name = "custom_labels_si", columnDefinition = "TEXT")
    private String customLabelsSi;

    @Column(name = "custom_labels_ta", columnDefinition = "TEXT")
    private String customLabelsTa;

    private LocalDateTime updatedAt;

    @Transient
    private String activeLang;

    @Transient
    private HomeStats homepageMetrics;

    public SiteSettings() {
    }

    public SiteSettings applyLanguage(String lang) {
        this.activeLang = LanguageUtils.effectiveLanguage(lang);
        if (this.homepageMetrics != null) {
            this.homepageMetrics.applyLanguage(this.activeLang);
        }
        return this;
    }

    @JsonProperty("lang")
    public String getLang() {
        return LanguageUtils.effectiveLanguage(this.activeLang);
    }

    @JsonProperty(value = "homepageMetrics", access = JsonProperty.Access.READ_ONLY)
    public HomeStats getHomepageMetrics() {
        return homepageMetrics;
    }

    @JsonIgnore
    public void setHomepageMetrics(HomeStats homepageMetrics) {
        this.homepageMetrics = homepageMetrics;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    // --- Site Title ---

    public String getSiteTitle() {
        return LanguageUtils.pickLocalized(this.activeLang, this.siteTitle, this.siteTitleSi, this.siteTitleTa);
    }

    public void setSiteTitle(String siteTitle) {
        this.siteTitle = siteTitle;
    }

    @JsonIgnore
    public String getSiteTitleRaw() {
        return this.siteTitle;
    }

    @JsonProperty("siteTitleEn")
    public String getSiteTitleEn() {
        return this.siteTitle;
    }

    @JsonProperty("siteTitleEn")
    public void setSiteTitleEn(String siteTitleEn) {
        if (this.siteTitle == null || this.siteTitle.isEmpty()) {
            this.siteTitle = siteTitleEn;
        }
    }

    public String getSiteTitleSi() {
        return siteTitleSi;
    }

    public void setSiteTitleSi(String siteTitleSi) {
        this.siteTitleSi = siteTitleSi;
    }

    public String getSiteTitleTa() {
        return siteTitleTa;
    }

    public void setSiteTitleTa(String siteTitleTa) {
        this.siteTitleTa = siteTitleTa;
    }

    // --- Site Subtitle ---

    public String getSiteSubtitle() {
        return LanguageUtils.pickLocalized(this.activeLang, this.siteSubtitle, this.siteSubtitleSi, this.siteSubtitleTa);
    }

    public void setSiteSubtitle(String siteSubtitle) {
        this.siteSubtitle = siteSubtitle;
    }

    @JsonIgnore
    public String getSiteSubtitleRaw() {
        return this.siteSubtitle;
    }

    @JsonProperty("siteSubtitleEn")
    public String getSiteSubtitleEn() {
        return this.siteSubtitle;
    }

    @JsonProperty("siteSubtitleEn")
    public void setSiteSubtitleEn(String siteSubtitleEn) {
        if (this.siteSubtitle == null || this.siteSubtitle.isEmpty()) {
            this.siteSubtitle = siteSubtitleEn;
        }
    }

    public String getSiteSubtitleSi() {
        return siteSubtitleSi;
    }

    public void setSiteSubtitleSi(String siteSubtitleSi) {
        this.siteSubtitleSi = siteSubtitleSi;
    }

    public String getSiteSubtitleTa() {
        return siteSubtitleTa;
    }

    public void setSiteSubtitleTa(String siteSubtitleTa) {
        this.siteSubtitleTa = siteSubtitleTa;
    }

    // --- Hero Title ---

    public String getHeroTitle() {
        return LanguageUtils.pickLocalized(this.activeLang, this.heroTitle, this.heroTitleSi, this.heroTitleTa);
    }

    public void setHeroTitle(String heroTitle) {
        this.heroTitle = heroTitle;
    }

    @JsonIgnore
    public String getHeroTitleRaw() {
        return this.heroTitle;
    }

    @JsonProperty("heroTitleEn")
    public String getHeroTitleEn() {
        return this.heroTitle;
    }

    @JsonProperty("heroTitleEn")
    public void setHeroTitleEn(String heroTitleEn) {
        if (this.heroTitle == null || this.heroTitle.isEmpty()) {
            this.heroTitle = heroTitleEn;
        }
    }

    public String getHeroTitleSi() {
        return heroTitleSi;
    }

    public void setHeroTitleSi(String heroTitleSi) {
        this.heroTitleSi = heroTitleSi;
    }

    public String getHeroTitleTa() {
        return heroTitleTa;
    }

    public void setHeroTitleTa(String heroTitleTa) {
        this.heroTitleTa = heroTitleTa;
    }

    // --- Hero Subtitle ---

    public String getHeroSubtitle() {
        return LanguageUtils.pickLocalized(this.activeLang, this.heroSubtitle, this.heroSubtitleSi, this.heroSubtitleTa);
    }

    public void setHeroSubtitle(String heroSubtitle) {
        this.heroSubtitle = heroSubtitle;
    }

    @JsonIgnore
    public String getHeroSubtitleRaw() {
        return this.heroSubtitle;
    }

    @JsonProperty("heroSubtitleEn")
    public String getHeroSubtitleEn() {
        return this.heroSubtitle;
    }

    @JsonProperty("heroSubtitleEn")
    public void setHeroSubtitleEn(String heroSubtitleEn) {
        if (this.heroSubtitle == null || this.heroSubtitle.isEmpty()) {
            this.heroSubtitle = heroSubtitleEn;
        }
    }

    public String getHeroSubtitleSi() {
        return heroSubtitleSi;
    }

    public void setHeroSubtitleSi(String heroSubtitleSi) {
        this.heroSubtitleSi = heroSubtitleSi;
    }

    public String getHeroSubtitleTa() {
        return heroSubtitleTa;
    }

    public void setHeroSubtitleTa(String heroSubtitleTa) {
        this.heroSubtitleTa = heroSubtitleTa;
    }

    // --- Schemes Section Title ---

    public String getSchemesSectionTitle() {
        return LanguageUtils.pickLocalized(this.activeLang, this.schemesSectionTitle, this.schemesSectionTitleSi, this.schemesSectionTitleTa);
    }

    public void setSchemesSectionTitle(String schemesSectionTitle) {
        this.schemesSectionTitle = schemesSectionTitle;
    }

    @JsonIgnore
    public String getSchemesSectionTitleRaw() {
        return this.schemesSectionTitle;
    }

    @JsonProperty("schemesSectionTitleEn")
    public String getSchemesSectionTitleEn() {
        return this.schemesSectionTitle;
    }

    @JsonProperty("schemesSectionTitleEn")
    public void setSchemesSectionTitleEn(String titleEn) {
        if (this.schemesSectionTitle == null || this.schemesSectionTitle.isEmpty()) {
            this.schemesSectionTitle = titleEn;
        }
    }

    public String getSchemesSectionTitleSi() {
        return schemesSectionTitleSi;
    }

    public void setSchemesSectionTitleSi(String schemesSectionTitleSi) {
        this.schemesSectionTitleSi = schemesSectionTitleSi;
    }

    public String getSchemesSectionTitleTa() {
        return schemesSectionTitleTa;
    }

    public void setSchemesSectionTitleTa(String schemesSectionTitleTa) {
        this.schemesSectionTitleTa = schemesSectionTitleTa;
    }

    // --- Publications Section Title ---

    public String getPublicationsSectionTitle() {
        return LanguageUtils.pickLocalized(this.activeLang, this.publicationsSectionTitle, this.publicationsSectionTitleSi, this.publicationsSectionTitleTa);
    }

    public void setPublicationsSectionTitle(String publicationsSectionTitle) {
        this.publicationsSectionTitle = publicationsSectionTitle;
    }

    @JsonIgnore
    public String getPublicationsSectionTitleRaw() {
        return this.publicationsSectionTitle;
    }

    @JsonProperty("publicationsSectionTitleEn")
    public String getPublicationsSectionTitleEn() {
        return this.publicationsSectionTitle;
    }

    @JsonProperty("publicationsSectionTitleEn")
    public void setPublicationsSectionTitleEn(String titleEn) {
        if (this.publicationsSectionTitle == null || this.publicationsSectionTitle.isEmpty()) {
            this.publicationsSectionTitle = titleEn;
        }
    }

    public String getPublicationsSectionTitleSi() {
        return publicationsSectionTitleSi;
    }

    public void setPublicationsSectionTitleSi(String publicationsSectionTitleSi) {
        this.publicationsSectionTitleSi = publicationsSectionTitleSi;
    }

    public String getPublicationsSectionTitleTa() {
        return publicationsSectionTitleTa;
    }

    public void setPublicationsSectionTitleTa(String publicationsSectionTitleTa) {
        this.publicationsSectionTitleTa = publicationsSectionTitleTa;
    }

    // --- News Section Title ---

    public String getNewsSectionTitle() {
        return LanguageUtils.pickLocalized(this.activeLang, this.newsSectionTitle, this.newsSectionTitleSi, this.newsSectionTitleTa);
    }

    public void setNewsSectionTitle(String newsSectionTitle) {
        this.newsSectionTitle = newsSectionTitle;
    }

    @JsonIgnore
    public String getNewsSectionTitleRaw() {
        return this.newsSectionTitle;
    }

    @JsonProperty("newsSectionTitleEn")
    public String getNewsSectionTitleEn() {
        return this.newsSectionTitle;
    }

    @JsonProperty("newsSectionTitleEn")
    public void setNewsSectionTitleEn(String titleEn) {
        if (this.newsSectionTitle == null || this.newsSectionTitle.isEmpty()) {
            this.newsSectionTitle = titleEn;
        }
    }

    public String getNewsSectionTitleSi() {
        return newsSectionTitleSi;
    }

    public void setNewsSectionTitleSi(String newsSectionTitleSi) {
        this.newsSectionTitleSi = newsSectionTitleSi;
    }

    public String getNewsSectionTitleTa() {
        return newsSectionTitleTa;
    }

    public void setNewsSectionTitleTa(String newsSectionTitleTa) {
        this.newsSectionTitleTa = newsSectionTitleTa;
    }

    // --- Gallery Section Title ---

    public String getGallerySectionTitle() {
        return LanguageUtils.pickLocalized(this.activeLang, this.gallerySectionTitle, this.gallerySectionTitleSi, this.gallerySectionTitleTa);
    }

    public void setGallerySectionTitle(String gallerySectionTitle) {
        this.gallerySectionTitle = gallerySectionTitle;
    }

    @JsonIgnore
    public String getGallerySectionTitleRaw() {
        return this.gallerySectionTitle;
    }

    @JsonProperty("gallerySectionTitleEn")
    public String getGallerySectionTitleEn() {
        return this.gallerySectionTitle;
    }

    @JsonProperty("gallerySectionTitleEn")
    public void setGallerySectionTitleEn(String titleEn) {
        if (this.gallerySectionTitle == null || this.gallerySectionTitle.isEmpty()) {
            this.gallerySectionTitle = titleEn;
        }
    }

    public String getGallerySectionTitleSi() {
        return gallerySectionTitleSi;
    }

    public void setGallerySectionTitleSi(String gallerySectionTitleSi) {
        this.gallerySectionTitleSi = gallerySectionTitleSi;
    }

    public String getGallerySectionTitleTa() {
        return gallerySectionTitleTa;
    }

    public void setGallerySectionTitleTa(String gallerySectionTitleTa) {
        this.gallerySectionTitleTa = gallerySectionTitleTa;
    }

    // --- Team Section Title ---

    public String getTeamSectionTitle() {
        return LanguageUtils.pickLocalized(this.activeLang, this.teamSectionTitle, this.teamSectionTitleSi, this.teamSectionTitleTa);
    }

    public void setTeamSectionTitle(String teamSectionTitle) {
        this.teamSectionTitle = teamSectionTitle;
    }

    @JsonIgnore
    public String getTeamSectionTitleRaw() {
        return this.teamSectionTitle;
    }

    @JsonProperty("teamSectionTitleEn")
    public String getTeamSectionTitleEn() {
        return this.teamSectionTitle;
    }

    @JsonProperty("teamSectionTitleEn")
    public void setTeamSectionTitleEn(String titleEn) {
        if (this.teamSectionTitle == null || this.teamSectionTitle.isEmpty()) {
            this.teamSectionTitle = titleEn;
        }
    }

    public String getTeamSectionTitleSi() {
        return teamSectionTitleSi;
    }

    public void setTeamSectionTitleSi(String teamSectionTitleSi) {
        this.teamSectionTitleSi = teamSectionTitleSi;
    }

    public String getTeamSectionTitleTa() {
        return teamSectionTitleTa;
    }

    public void setTeamSectionTitleTa(String teamSectionTitleTa) {
        this.teamSectionTitleTa = teamSectionTitleTa;
    }

    // --- Metrics Section Title ---

    public String getMetricsSectionTitle() {
        return LanguageUtils.pickLocalized(this.activeLang, this.metricsSectionTitle, this.metricsSectionTitleSi, this.metricsSectionTitleTa);
    }

    public void setMetricsSectionTitle(String metricsSectionTitle) {
        this.metricsSectionTitle = metricsSectionTitle;
    }

    @JsonIgnore
    public String getMetricsSectionTitleRaw() {
        return this.metricsSectionTitle;
    }

    @JsonProperty("metricsSectionTitleEn")
    public String getMetricsSectionTitleEn() {
        return this.metricsSectionTitle;
    }

    @JsonProperty("metricsSectionTitleEn")
    public void setMetricsSectionTitleEn(String titleEn) {
        if (this.metricsSectionTitle == null || this.metricsSectionTitle.isEmpty()) {
            this.metricsSectionTitle = titleEn;
        }
    }

    public String getMetricsSectionTitleSi() {
        return metricsSectionTitleSi;
    }

    public void setMetricsSectionTitleSi(String metricsSectionTitleSi) {
        this.metricsSectionTitleSi = metricsSectionTitleSi;
    }

    public String getMetricsSectionTitleTa() {
        return metricsSectionTitleTa;
    }

    public void setMetricsSectionTitleTa(String metricsSectionTitleTa) {
        this.metricsSectionTitleTa = metricsSectionTitleTa;
    }

    // --- Footer Note ---

    public String getFooterNote() {
        return LanguageUtils.pickLocalized(this.activeLang, this.footerNote, this.footerNoteSi, this.footerNoteTa);
    }

    public void setFooterNote(String footerNote) {
        this.footerNote = footerNote;
    }

    @JsonIgnore
    public String getFooterNoteRaw() {
        return this.footerNote;
    }

    @JsonProperty("footerNoteEn")
    public String getFooterNoteEn() {
        return this.footerNote;
    }

    @JsonProperty("footerNoteEn")
    public void setFooterNoteEn(String footerNoteEn) {
        if (this.footerNote == null || this.footerNote.isEmpty()) {
            this.footerNote = footerNoteEn;
        }
    }

    public String getFooterNoteSi() {
        return footerNoteSi;
    }

    public void setFooterNoteSi(String footerNoteSi) {
        this.footerNoteSi = footerNoteSi;
    }

    public String getFooterNoteTa() {
        return footerNoteTa;
    }

    public void setFooterNoteTa(String footerNoteTa) {
        this.footerNoteTa = footerNoteTa;
    }

    // --- Custom Labels (JSON object or string) ---

    private Object parseJsonOrString(String val) {
        if (val == null) return null;
        String trimmed = val.trim();
        if ((trimmed.startsWith("{") && trimmed.endsWith("}")) || (trimmed.startsWith("[") && trimmed.endsWith("]"))) {
            try {
                return OBJECT_MAPPER.readTree(trimmed);
            } catch (Exception ignored) {
            }
        }
        return val;
    }

    private String serializeJsonNode(JsonNode node) {
        if (node == null || node.isNull()) return null;
        return node.isTextual() ? node.asText() : node.toString();
    }

    @JsonProperty("customLabels")
    public Object getCustomLabels() {
        String selected = LanguageUtils.pickLocalized(this.activeLang, this.customLabels, this.customLabelsSi, this.customLabelsTa);
        return parseJsonOrString(selected);
    }

    @JsonProperty("customLabels")
    public void setCustomLabels(JsonNode node) {
        this.customLabels = serializeJsonNode(node);
    }

    @JsonIgnore
    public String getCustomLabelsRaw() {
        return this.customLabels;
    }

    @JsonIgnore
    public void setCustomLabelsRaw(String customLabels) {
        this.customLabels = customLabels;
    }

    @JsonProperty("customLabelsEn")
    public Object getCustomLabelsEn() {
        return parseJsonOrString(this.customLabels);
    }

    @JsonProperty("customLabelsEn")
    public void setCustomLabelsEn(JsonNode node) {
        if (this.customLabels == null || this.customLabels.isEmpty()) {
            this.customLabels = serializeJsonNode(node);
        }
    }

    @JsonProperty("customLabelsSi")
    public Object getCustomLabelsSi() {
        return parseJsonOrString(this.customLabelsSi);
    }

    @JsonProperty("customLabelsSi")
    public void setCustomLabelsSi(JsonNode node) {
        this.customLabelsSi = serializeJsonNode(node);
    }

    @JsonIgnore
    public String getCustomLabelsSiRaw() {
        return this.customLabelsSi;
    }

    @JsonIgnore
    public void setCustomLabelsSiRaw(String customLabelsSi) {
        this.customLabelsSi = customLabelsSi;
    }

    @JsonProperty("customLabelsTa")
    public Object getCustomLabelsTa() {
        return parseJsonOrString(this.customLabelsTa);
    }

    @JsonProperty("customLabelsTa")
    public void setCustomLabelsTa(JsonNode node) {
        this.customLabelsTa = serializeJsonNode(node);
    }

    @JsonIgnore
    public String getCustomLabelsTaRaw() {
        return this.customLabelsTa;
    }

    @JsonIgnore
    public void setCustomLabelsTaRaw(String customLabelsTa) {
        this.customLabelsTa = customLabelsTa;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}
