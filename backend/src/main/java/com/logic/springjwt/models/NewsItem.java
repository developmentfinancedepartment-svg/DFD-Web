package com.logic.springjwt.models;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.logic.springjwt.utils.LanguageUtils;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "news_items")
public class NewsItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 500)
    private String title;

    @Column(name = "title_si", length = 500)
    private String titleSi;

    @Column(name = "title_ta", length = 500)
    private String titleTa;

    @Transient
    private String activeLang;

    @Column(length = 500)
    private String linkUrl;

    @Column(nullable = false)
    private boolean active = true;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @PrePersist
    public void prePersist() {
        if (this.createdAt == null) {
            this.createdAt = LocalDateTime.now();
        }
    }

    public NewsItem() {
    }

    public NewsItem(Long id, String title, String linkUrl, boolean active, LocalDateTime createdAt) {
        this.id = id;
        this.title = title;
        this.linkUrl = linkUrl;
        this.active = active;
        this.createdAt = createdAt;
    }

    public NewsItem(String title, String linkUrl, boolean active, LocalDateTime createdAt) {
        this.title = title;
        this.linkUrl = linkUrl;
        this.active = active;
        this.createdAt = createdAt;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public NewsItem applyLanguage(String lang) {
        this.activeLang = LanguageUtils.effectiveLanguage(lang);
        return this;
    }

    @JsonProperty("lang")
    public String getLang() {
        return LanguageUtils.effectiveLanguage(this.activeLang);
    }

    public String getTitle() {
        return LanguageUtils.pickLocalized(this.activeLang, this.title, this.titleSi, this.titleTa);
    }

    public void setTitle(String title) {
        this.title = title;
    }

    @JsonIgnore
    public String getTitleRaw() {
        return this.title;
    }

    @JsonProperty("titleEn")
    public String getTitleEn() {
        return this.title;
    }

    @JsonProperty("titleEn")
    public void setTitleEn(String titleEn) {
        if (this.title == null || this.title.isEmpty()) {
            this.title = titleEn;
        }
    }

    public String getTitleSi() {
        return titleSi;
    }

    public void setTitleSi(String titleSi) {
        this.titleSi = titleSi;
    }

    public String getTitleTa() {
        return titleTa;
    }

    public void setTitleTa(String titleTa) {
        this.titleTa = titleTa;
    }

    public String getLinkUrl() {
        return linkUrl;
    }

    public void setLinkUrl(String linkUrl) {
        this.linkUrl = linkUrl;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
