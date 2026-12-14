package com.logic.springjwt.controllers;

import com.logic.springjwt.DTO.TranslationRequest;
import com.logic.springjwt.DTO.TranslationResponse;
import com.logic.springjwt.services.TranslationService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@CrossOrigin(originPatterns = "*", allowCredentials = "true", maxAge = 3600)
@RestController
@RequestMapping({"/api/admin", "/api/v1/admin"})
public class TranslationController {

    private static final int MAX_TEXT_LENGTH = 5000;

    private final TranslationService translationService;

    public TranslationController(TranslationService translationService) {
        this.translationService = translationService;
    }

    @PostMapping("/translate")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'CONTENT_ADMIN', 'CONTENT_EDITOR', 'MEDIA_OFFICER')")
    public ResponseEntity<?> translate(@RequestBody TranslationRequest request) {
        if (request == null || request.getText() == null || request.getText().trim().isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("message", "Text to translate must not be empty"));
        }

        String text = request.getText().trim();
        if (text.length() > MAX_TEXT_LENGTH) {
            return ResponseEntity.badRequest().body(Map.of("message", "Text exceeds maximum length of " + MAX_TEXT_LENGTH + " characters"));
        }

        TranslationResponse response = translationService.translate(
                text,
                request.getSourceLang(),
                request.getTargetLangs()
        );
        return ResponseEntity.ok(response);
    }
}
