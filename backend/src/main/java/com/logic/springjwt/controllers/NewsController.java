package com.logic.springjwt.controllers;

import com.logic.springjwt.models.NewsItem;
import com.logic.springjwt.repository.NewsRepository;
import com.logic.springjwt.utils.LanguageUtils;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@CrossOrigin(originPatterns = "*", allowCredentials = "true", maxAge = 3600)
@RestController
@RequestMapping("/api/news")
public class NewsController {

    private final NewsRepository newsRepository;

    public NewsController(NewsRepository newsRepository) {
        this.newsRepository = newsRepository;
    }

    @GetMapping("/public")
    public ResponseEntity<List<NewsItem>> getActiveNews(
            @RequestParam(value = "lang", required = false) String lang,
            @RequestHeader(value = "Accept-Language", required = false) String acceptLanguage
    ) {
        String resolvedLang = LanguageUtils.resolveLanguage(lang, acceptLanguage);
        List<NewsItem> items = newsRepository.findByActiveTrueOrderByCreatedAtDesc();
        items.forEach(item -> item.applyLanguage(resolvedLang));
        return ResponseEntity.ok(items);
    }

    public ResponseEntity<List<NewsItem>> getActiveNews() {
        return getActiveNews(null, null);
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'CONTENT_ADMIN', 'CONTENT_EDITOR', 'MEDIA_OFFICER')")
    public ResponseEntity<List<NewsItem>> getAllNews(
            @RequestParam(value = "lang", required = false) String lang,
            @RequestHeader(value = "Accept-Language", required = false) String acceptLanguage
    ) {
        String resolvedLang = LanguageUtils.resolveLanguage(lang, acceptLanguage);
        List<NewsItem> items = newsRepository.findAll();
        items.forEach(item -> item.applyLanguage(resolvedLang));
        return ResponseEntity.ok(items);
    }

    public ResponseEntity<List<NewsItem>> getAllNews() {
        return getAllNews(null, null);
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'CONTENT_ADMIN', 'CONTENT_EDITOR', 'MEDIA_OFFICER')")
    public ResponseEntity<NewsItem> createNews(@RequestBody NewsItem newsItem) {
        newsItem.setId(null);
        if (newsItem.getCreatedAt() == null) {
            newsItem.setCreatedAt(LocalDateTime.now());
        }
        NewsItem savedNews = newsRepository.save(newsItem);
        return ResponseEntity.status(HttpStatus.CREATED).body(savedNews);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'CONTENT_ADMIN', 'CONTENT_EDITOR', 'MEDIA_OFFICER')")
    public ResponseEntity<NewsItem> updateNews(@PathVariable Long id, @RequestBody NewsItem newsDetails) {
        return newsRepository.findById(id)
                .map(existingNews -> {
                    existingNews.setTitle(newsDetails.getTitleRaw());
                    if (newsDetails.getTitleSi() != null) {
                        existingNews.setTitleSi(newsDetails.getTitleSi());
                    }
                    if (newsDetails.getTitleTa() != null) {
                        existingNews.setTitleTa(newsDetails.getTitleTa());
                    }
                    existingNews.setLinkUrl(newsDetails.getLinkUrl());
                    existingNews.setActive(newsDetails.isActive());
                    NewsItem updatedNews = newsRepository.save(existingNews);
                    return ResponseEntity.ok(updatedNews);
                })
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'CONTENT_ADMIN')")
    public ResponseEntity<Void> deleteNews(@PathVariable Long id) {
        if (!newsRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        newsRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
