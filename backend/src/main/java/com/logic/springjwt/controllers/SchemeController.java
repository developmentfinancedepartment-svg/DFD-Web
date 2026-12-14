package com.logic.springjwt.controllers;

import com.logic.springjwt.models.Scheme;
import com.logic.springjwt.repository.SchemeRepository;
import com.logic.springjwt.security.services.AuditLogService;
import com.logic.springjwt.utils.LanguageUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping({"/api/schemes", "/api/v1/services"})
public class SchemeController {

    private final SchemeRepository schemeRepository;

    @Autowired(required = false)
    private AuditLogService auditLogService;

    public SchemeController(SchemeRepository schemeRepository) {
        this.schemeRepository = schemeRepository;
    }

    @GetMapping("/public")
    public ResponseEntity<List<Scheme>> getActiveSchemes(
            @RequestParam(value = "lang", required = false) String lang,
            @RequestHeader(value = "Accept-Language", required = false) String acceptLanguage
    ) {
        String resolvedLang = LanguageUtils.resolveLanguage(lang, acceptLanguage);
        List<Scheme> schemes = schemeRepository.findPublicSchemes();
        schemes.forEach(s -> s.applyLanguage(resolvedLang));
        return ResponseEntity.ok(schemes);
    }

    public ResponseEntity<List<Scheme>> getActiveSchemes() {
        return getActiveSchemes(null, null);
    }

    @GetMapping("/public/{id}")
    public ResponseEntity<Scheme> getPublicSchemeById(
            @PathVariable Long id,
            @RequestParam(value = "lang", required = false) String lang,
            @RequestHeader(value = "Accept-Language", required = false) String acceptLanguage
    ) {
        String resolvedLang = LanguageUtils.resolveLanguage(lang, acceptLanguage);
        return schemeRepository.findById(id)
                .filter(s -> !"DRAFT".equalsIgnoreCase(s.getStatus()))
                .map(s -> ResponseEntity.ok(s.applyLanguage(resolvedLang)))
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    public ResponseEntity<Scheme> getPublicSchemeById(Long id) {
        return getPublicSchemeById(id, null, null);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Scheme> getSchemeById(
            @PathVariable Long id,
            @RequestParam(value = "lang", required = false) String lang,
            @RequestHeader(value = "Accept-Language", required = false) String acceptLanguage
    ) {
        String resolvedLang = LanguageUtils.resolveLanguage(lang, acceptLanguage);
        return schemeRepository.findById(id)
                .map(s -> ResponseEntity.ok(s.applyLanguage(resolvedLang)))
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    public ResponseEntity<Scheme> getSchemeById(Long id) {
        return getSchemeById(id, null, null);
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'CONTENT_ADMIN', 'CONTENT_EDITOR')")
    public ResponseEntity<List<Scheme>> getAllSchemes(
            @RequestParam(value = "lang", required = false) String lang,
            @RequestHeader(value = "Accept-Language", required = false) String acceptLanguage
    ) {
        String resolvedLang = LanguageUtils.resolveLanguage(lang, acceptLanguage);
        List<Scheme> schemes = schemeRepository.findAll();
        schemes.forEach(s -> s.applyLanguage(resolvedLang));
        return ResponseEntity.ok(schemes);
    }

    public ResponseEntity<List<Scheme>> getAllSchemes() {
        return getAllSchemes(null, null);
    }

    private String stripCitations(String text) {
        if (text == null) return null;
        return text.replaceAll("\\[cite:[^\\]]*\\]", "")
                   .replaceAll("【[^】]*】", "")
                   .trim();
    }

    private void sanitizeScheme(Scheme scheme) {
        if (scheme == null) return;
        scheme.setTitle(stripCitations(scheme.getTitleRaw()));
        scheme.setTitleSi(stripCitations(scheme.getTitleSi()));
        scheme.setTitleTa(stripCitations(scheme.getTitleTa()));
        scheme.setCategory(stripCitations(scheme.getCategoryRaw()));
        scheme.setCategorySi(stripCitations(scheme.getCategorySi()));
        scheme.setCategoryTa(stripCitations(scheme.getCategoryTa()));
        scheme.setDescription(stripCitations(scheme.getDescriptionRaw()));
        scheme.setDescriptionSi(stripCitations(scheme.getDescriptionSi()));
        scheme.setDescriptionTa(stripCitations(scheme.getDescriptionTa()));
        scheme.setTerms(stripCitations(scheme.getTermsRaw()));
        scheme.setTermsSi(stripCitations(scheme.getTermsSi()));
        scheme.setTermsTa(stripCitations(scheme.getTermsTa()));
        scheme.setPurpose(stripCitations(scheme.getPurposeRaw()));
        scheme.setPurposeSi(stripCitations(scheme.getPurposeSi()));
        scheme.setPurposeTa(stripCitations(scheme.getPurposeTa()));
        scheme.setEligibility(stripCitations(scheme.getEligibilityRaw()));
        scheme.setEligibilitySi(stripCitations(scheme.getEligibilitySi()));
        scheme.setEligibilityTa(stripCitations(scheme.getEligibilityTa()));
        scheme.setBeneficiaries(stripCitations(scheme.getBeneficiariesRaw()));
        scheme.setBeneficiariesSi(stripCitations(scheme.getBeneficiariesSi()));
        scheme.setBeneficiariesTa(stripCitations(scheme.getBeneficiariesTa()));
        scheme.setRequirements(stripCitations(scheme.getRequirementsRaw()));
        scheme.setRequirementsSi(stripCitations(scheme.getRequirementsSi()));
        scheme.setRequirementsTa(stripCitations(scheme.getRequirementsTa()));
        scheme.setParticipatingBanks(stripCitations(scheme.getParticipatingBanksRaw()));
        scheme.setParticipatingBanksSi(stripCitations(scheme.getParticipatingBanksSi()));
        scheme.setParticipatingBanksTa(stripCitations(scheme.getParticipatingBanksTa()));
        scheme.setMaxAmount(stripCitations(scheme.getMaxAmountRaw()));
        scheme.setMaxAmountSi(stripCitations(scheme.getMaxAmountSi()));
        scheme.setMaxAmountTa(stripCitations(scheme.getMaxAmountTa()));
        scheme.setMaxLoanSubtext(stripCitations(scheme.getMaxLoanSubtextRaw()));
        scheme.setMaxLoanSubtextSi(stripCitations(scheme.getMaxLoanSubtextSi()));
        scheme.setMaxLoanSubtextTa(stripCitations(scheme.getMaxLoanSubtextTa()));
        scheme.setInterestRate(stripCitations(scheme.getInterestRateRaw()));
        scheme.setInterestRateSi(stripCitations(scheme.getInterestRateSi()));
        scheme.setInterestRateTa(stripCitations(scheme.getInterestRateTa()));
        scheme.setInterestSubtext(stripCitations(scheme.getInterestSubtextRaw()));
        scheme.setInterestSubtextSi(stripCitations(scheme.getInterestSubtextSi()));
        scheme.setInterestSubtextTa(stripCitations(scheme.getInterestSubtextTa()));
        scheme.setSubsidyBadge(stripCitations(scheme.getSubsidyBadgeRaw()));
        scheme.setSubsidyBadgeSi(stripCitations(scheme.getSubsidyBadgeSi()));
        scheme.setSubsidyBadgeTa(stripCitations(scheme.getSubsidyBadgeTa()));
        scheme.setRateFootnote(stripCitations(scheme.getRateFootnoteRaw()));
        scheme.setRateFootnoteSi(stripCitations(scheme.getRateFootnoteSi()));
        scheme.setRateFootnoteTa(stripCitations(scheme.getRateFootnoteTa()));
        scheme.setRepaymentPeriod(stripCitations(scheme.getRepaymentPeriodRaw()));
        scheme.setRepaymentPeriodSi(stripCitations(scheme.getRepaymentPeriodSi()));
        scheme.setRepaymentPeriodTa(stripCitations(scheme.getRepaymentPeriodTa()));
        scheme.setRepaymentSubtext(stripCitations(scheme.getRepaymentSubtextRaw()));
        scheme.setRepaymentSubtextSi(stripCitations(scheme.getRepaymentSubtextSi()));
        scheme.setRepaymentSubtextTa(stripCitations(scheme.getRepaymentSubtextTa()));
        scheme.setGracePeriod(stripCitations(scheme.getGracePeriodRaw()));
        scheme.setGracePeriodSi(stripCitations(scheme.getGracePeriodSi()));
        scheme.setGracePeriodTa(stripCitations(scheme.getGracePeriodTa()));
        scheme.setGraceSubtext(stripCitations(scheme.getGraceSubtextRaw()));
        scheme.setGraceSubtextSi(stripCitations(scheme.getGraceSubtextSi()));
        scheme.setGraceSubtextTa(stripCitations(scheme.getGraceSubtextTa()));
        scheme.setGracePeriodLabel(stripCitations(scheme.getGracePeriodLabelRaw()));
        scheme.setGracePeriodLabelSi(stripCitations(scheme.getGracePeriodLabelSi()));
        scheme.setGracePeriodLabelTa(stripCitations(scheme.getGracePeriodLabelTa()));
        scheme.setNatureOfLoan(stripCitations(scheme.getNatureOfLoanRaw()));
        scheme.setNatureOfLoanSi(stripCitations(scheme.getNatureOfLoanSi()));
        scheme.setNatureOfLoanTa(stripCitations(scheme.getNatureOfLoanTa()));
        scheme.setSubsidyDetails(stripCitations(scheme.getSubsidyDetailsRaw()));
        scheme.setSubsidyDetailsSi(stripCitations(scheme.getSubsidyDetailsSi()));
        scheme.setSubsidyDetailsTa(stripCitations(scheme.getSubsidyDetailsTa()));
        scheme.setImplementationArrangements(stripCitations(scheme.getImplementationArrangementsRaw()));
        scheme.setImplementationArrangementsSi(stripCitations(scheme.getImplementationArrangementsSi()));
        scheme.setImplementationArrangementsTa(stripCitations(scheme.getImplementationArrangementsTa()));
        scheme.setOperationalArrangements(stripCitations(scheme.getOperationalArrangements()));
        scheme.setOperationalCostNote(stripCitations(scheme.getOperationalCostNote()));
        scheme.setOtherInitiatives(stripCitations(scheme.getOtherInitiativesRaw()));
        scheme.setOtherInitiativesSi(stripCitations(scheme.getOtherInitiativesSi()));
        scheme.setOtherInitiativesTa(stripCitations(scheme.getOtherInitiativesTa()));
        scheme.setContactInfo(stripCitations(scheme.getContactInfoRaw()));
        scheme.setContactInfoSi(stripCitations(scheme.getContactInfoSi()));
        scheme.setContactInfoTa(stripCitations(scheme.getContactInfoTa()));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'CONTENT_ADMIN', 'CONTENT_EDITOR')")
    public ResponseEntity<Scheme> createScheme(@RequestBody Scheme scheme) {
        scheme.setId(null);
        if (scheme.getSchemeType() == null || scheme.getSchemeType().trim().isEmpty()) {
            scheme.setSchemeType("LOAN");
        }
        if (scheme.getStatus() == null || scheme.getStatus().trim().isEmpty()) {
            scheme.setStatus(scheme.isActive() ? "ACTIVE" : "DRAFT");
        }
        if (scheme.getShowOtherBadge() == null) {
            scheme.setShowOtherBadge(false);
        }
        // Ensure subsidyBadge and legacy subsidyDetails are synchronized (EN, SI, TA)
        if (scheme.getSubsidyBadgeRaw() != null) {
            scheme.setSubsidyDetails(scheme.getSubsidyBadgeRaw());
        } else if (scheme.getSubsidyDetailsRaw() != null) {
            scheme.setSubsidyBadge(scheme.getSubsidyDetailsRaw());
        }
        if (scheme.getSubsidyBadgeSi() != null) {
            scheme.setSubsidyDetailsSi(scheme.getSubsidyBadgeSi());
        } else if (scheme.getSubsidyDetailsSi() != null) {
            scheme.setSubsidyBadgeSi(scheme.getSubsidyDetailsSi());
        }
        if (scheme.getSubsidyBadgeTa() != null) {
            scheme.setSubsidyDetailsTa(scheme.getSubsidyBadgeTa());
        } else if (scheme.getSubsidyDetailsTa() != null) {
            scheme.setSubsidyBadgeTa(scheme.getSubsidyDetailsTa());
        }
        sanitizeScheme(scheme);
        Scheme savedScheme = schemeRepository.save(scheme);
        if (auditLogService != null) {
            auditLogService.recordAction("CREATE_SCHEME", "SCHEME", "Created scheme: " + savedScheme.getTitle(), "SUCCESS");
        }
        return ResponseEntity.status(HttpStatus.CREATED).body(savedScheme);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'CONTENT_ADMIN', 'CONTENT_EDITOR')")
    public ResponseEntity<Scheme> updateScheme(@PathVariable Long id, @RequestBody Scheme schemeDetails) {
        return schemeRepository.findById(id)
                .map(existingScheme -> {
                    existingScheme.setTitle(schemeDetails.getTitleRaw());
                    if (schemeDetails.getTitleSi() != null) existingScheme.setTitleSi(schemeDetails.getTitleSi());
                    if (schemeDetails.getTitleTa() != null) existingScheme.setTitleTa(schemeDetails.getTitleTa());
                    existingScheme.setCategory(schemeDetails.getCategoryRaw());
                    if (schemeDetails.getCategorySi() != null) existingScheme.setCategorySi(schemeDetails.getCategorySi());
                    if (schemeDetails.getCategoryTa() != null) existingScheme.setCategoryTa(schemeDetails.getCategoryTa());
                    existingScheme.setSchemeType(schemeDetails.getSchemeType() != null ? schemeDetails.getSchemeType() : "LOAN");
                    existingScheme.setMaxAmount(schemeDetails.getMaxAmountRaw());
                    if (schemeDetails.getMaxAmountSi() != null) existingScheme.setMaxAmountSi(schemeDetails.getMaxAmountSi());
                    if (schemeDetails.getMaxAmountTa() != null) existingScheme.setMaxAmountTa(schemeDetails.getMaxAmountTa());
                    existingScheme.setMaxLoanSubtext(schemeDetails.getMaxLoanSubtextRaw());
                    if (schemeDetails.getMaxLoanSubtextSi() != null) existingScheme.setMaxLoanSubtextSi(schemeDetails.getMaxLoanSubtextSi());
                    if (schemeDetails.getMaxLoanSubtextTa() != null) existingScheme.setMaxLoanSubtextTa(schemeDetails.getMaxLoanSubtextTa());
                    existingScheme.setInterestRate(schemeDetails.getInterestRateRaw());
                    if (schemeDetails.getInterestRateSi() != null) existingScheme.setInterestRateSi(schemeDetails.getInterestRateSi());
                    if (schemeDetails.getInterestRateTa() != null) existingScheme.setInterestRateTa(schemeDetails.getInterestRateTa());
                    existingScheme.setInterestSubtext(schemeDetails.getInterestSubtextRaw());
                    if (schemeDetails.getInterestSubtextSi() != null) existingScheme.setInterestSubtextSi(schemeDetails.getInterestSubtextSi());
                    if (schemeDetails.getInterestSubtextTa() != null) existingScheme.setInterestSubtextTa(schemeDetails.getInterestSubtextTa());
                    // Keep subsidyBadge and legacy subsidyDetails unified and synchronized (EN, SI, TA)
                    String unifiedBadge = schemeDetails.getSubsidyBadgeRaw();
                    if (unifiedBadge != null) {
                        existingScheme.setSubsidyBadge(unifiedBadge);
                        existingScheme.setSubsidyDetails(unifiedBadge);
                    } else if (schemeDetails.getSubsidyDetailsRaw() != null) {
                        existingScheme.setSubsidyBadge(schemeDetails.getSubsidyDetailsRaw());
                        existingScheme.setSubsidyDetails(schemeDetails.getSubsidyDetailsRaw());
                    } else {
                        existingScheme.setSubsidyBadge(null);
                        existingScheme.setSubsidyDetails(null);
                    }
                    String unifiedBadgeSi = schemeDetails.getSubsidyBadgeSi() != null ? schemeDetails.getSubsidyBadgeSi() : schemeDetails.getSubsidyDetailsSi();
                    if (unifiedBadgeSi != null) {
                        existingScheme.setSubsidyBadgeSi(unifiedBadgeSi);
                        existingScheme.setSubsidyDetailsSi(unifiedBadgeSi);
                    }
                    String unifiedBadgeTa = schemeDetails.getSubsidyBadgeTa() != null ? schemeDetails.getSubsidyBadgeTa() : schemeDetails.getSubsidyDetailsTa();
                    if (unifiedBadgeTa != null) {
                        existingScheme.setSubsidyBadgeTa(unifiedBadgeTa);
                        existingScheme.setSubsidyDetailsTa(unifiedBadgeTa);
                    }
                    existingScheme.setRateFootnote(schemeDetails.getRateFootnoteRaw());
                    if (schemeDetails.getRateFootnoteSi() != null) existingScheme.setRateFootnoteSi(schemeDetails.getRateFootnoteSi());
                    if (schemeDetails.getRateFootnoteTa() != null) existingScheme.setRateFootnoteTa(schemeDetails.getRateFootnoteTa());
                    existingScheme.setNatureOfLoan(schemeDetails.getNatureOfLoanRaw());
                    if (schemeDetails.getNatureOfLoanSi() != null) existingScheme.setNatureOfLoanSi(schemeDetails.getNatureOfLoanSi());
                    if (schemeDetails.getNatureOfLoanTa() != null) existingScheme.setNatureOfLoanTa(schemeDetails.getNatureOfLoanTa());
                    existingScheme.setDescription(schemeDetails.getDescriptionRaw());
                    if (schemeDetails.getDescriptionSi() != null) existingScheme.setDescriptionSi(schemeDetails.getDescriptionSi());
                    if (schemeDetails.getDescriptionTa() != null) existingScheme.setDescriptionTa(schemeDetails.getDescriptionTa());
                    if (schemeDetails.getTermsRaw() != null) existingScheme.setTerms(schemeDetails.getTermsRaw());
                    if (schemeDetails.getTermsSi() != null) existingScheme.setTermsSi(schemeDetails.getTermsSi());
                    if (schemeDetails.getTermsTa() != null) existingScheme.setTermsTa(schemeDetails.getTermsTa());
                    existingScheme.setIcon(schemeDetails.getIcon());
                    if (schemeDetails.getStatus() != null && !schemeDetails.getStatus().trim().isEmpty()) {
                        existingScheme.setStatus(schemeDetails.getStatus());
                    } else {
                        existingScheme.setActive(schemeDetails.isActive());
                    }
                    existingScheme.setRepaymentPeriod(schemeDetails.getRepaymentPeriodRaw());
                    if (schemeDetails.getRepaymentPeriodSi() != null) existingScheme.setRepaymentPeriodSi(schemeDetails.getRepaymentPeriodSi());
                    if (schemeDetails.getRepaymentPeriodTa() != null) existingScheme.setRepaymentPeriodTa(schemeDetails.getRepaymentPeriodTa());
                    existingScheme.setRepaymentSubtext(schemeDetails.getRepaymentSubtextRaw());
                    if (schemeDetails.getRepaymentSubtextSi() != null) existingScheme.setRepaymentSubtextSi(schemeDetails.getRepaymentSubtextSi());
                    if (schemeDetails.getRepaymentSubtextTa() != null) existingScheme.setRepaymentSubtextTa(schemeDetails.getRepaymentSubtextTa());
                    existingScheme.setGracePeriod(schemeDetails.getGracePeriodRaw());
                    if (schemeDetails.getGracePeriodSi() != null) existingScheme.setGracePeriodSi(schemeDetails.getGracePeriodSi());
                    if (schemeDetails.getGracePeriodTa() != null) existingScheme.setGracePeriodTa(schemeDetails.getGracePeriodTa());
                    existingScheme.setGraceSubtext(schemeDetails.getGraceSubtextRaw());
                    if (schemeDetails.getGraceSubtextSi() != null) existingScheme.setGraceSubtextSi(schemeDetails.getGraceSubtextSi());
                    if (schemeDetails.getGraceSubtextTa() != null) existingScheme.setGraceSubtextTa(schemeDetails.getGraceSubtextTa());
                    existingScheme.setGracePeriodLabel(schemeDetails.getGracePeriodLabelRaw());
                    if (schemeDetails.getGracePeriodLabelSi() != null) existingScheme.setGracePeriodLabelSi(schemeDetails.getGracePeriodLabelSi());
                    if (schemeDetails.getGracePeriodLabelTa() != null) existingScheme.setGracePeriodLabelTa(schemeDetails.getGracePeriodLabelTa());
                    existingScheme.setPurpose(schemeDetails.getPurposeRaw());
                    if (schemeDetails.getPurposeSi() != null) existingScheme.setPurposeSi(schemeDetails.getPurposeSi());
                    if (schemeDetails.getPurposeTa() != null) existingScheme.setPurposeTa(schemeDetails.getPurposeTa());
                    existingScheme.setEligibility(schemeDetails.getEligibilityRaw());
                    if (schemeDetails.getEligibilitySi() != null) existingScheme.setEligibilitySi(schemeDetails.getEligibilitySi());
                    if (schemeDetails.getEligibilityTa() != null) existingScheme.setEligibilityTa(schemeDetails.getEligibilityTa());
                    existingScheme.setParticipatingBanks(schemeDetails.getParticipatingBanksRaw());
                    if (schemeDetails.getParticipatingBanksSi() != null) existingScheme.setParticipatingBanksSi(schemeDetails.getParticipatingBanksSi());
                    if (schemeDetails.getParticipatingBanksTa() != null) existingScheme.setParticipatingBanksTa(schemeDetails.getParticipatingBanksTa());
                    existingScheme.setBeneficiaries(schemeDetails.getBeneficiariesRaw());
                    if (schemeDetails.getBeneficiariesSi() != null) existingScheme.setBeneficiariesSi(schemeDetails.getBeneficiariesSi());
                    if (schemeDetails.getBeneficiariesTa() != null) existingScheme.setBeneficiariesTa(schemeDetails.getBeneficiariesTa());
                    existingScheme.setRequirements(schemeDetails.getRequirementsRaw());
                    if (schemeDetails.getRequirementsSi() != null) existingScheme.setRequirementsSi(schemeDetails.getRequirementsSi());
                    if (schemeDetails.getRequirementsTa() != null) existingScheme.setRequirementsTa(schemeDetails.getRequirementsTa());
                    existingScheme.setLocationsRaw(schemeDetails.getLocationsRaw());
                    if (schemeDetails.getLocationsSiRaw() != null) existingScheme.setLocationsSiRaw(schemeDetails.getLocationsSiRaw());
                    if (schemeDetails.getLocationsTaRaw() != null) existingScheme.setLocationsTaRaw(schemeDetails.getLocationsTaRaw());
                    existingScheme.setServicesProvidedRaw(schemeDetails.getServicesProvidedRaw());
                    if (schemeDetails.getServicesProvidedSiRaw() != null) existingScheme.setServicesProvidedSiRaw(schemeDetails.getServicesProvidedSiRaw());
                    if (schemeDetails.getServicesProvidedTaRaw() != null) existingScheme.setServicesProvidedTaRaw(schemeDetails.getServicesProvidedTaRaw());
                    existingScheme.setCenterLocationsTableRaw(schemeDetails.getCenterLocationsTableRaw());
                    existingScheme.setLocationsTableRaw(schemeDetails.getLocationsTableRaw());
                    existingScheme.setCustomMetricsRaw(schemeDetails.getCustomMetricsRaw());
                    existingScheme.setOperationalArrangements(schemeDetails.getOperationalArrangements());
                    existingScheme.setOperationalCostNote(schemeDetails.getOperationalCostNote());
                    existingScheme.setImplementationArrangements(schemeDetails.getImplementationArrangementsRaw());
                    if (schemeDetails.getImplementationArrangementsSi() != null) existingScheme.setImplementationArrangementsSi(schemeDetails.getImplementationArrangementsSi());
                    if (schemeDetails.getImplementationArrangementsTa() != null) existingScheme.setImplementationArrangementsTa(schemeDetails.getImplementationArrangementsTa());
                    existingScheme.setOtherInitiatives(schemeDetails.getOtherInitiativesRaw());
                    if (schemeDetails.getOtherInitiativesSi() != null) existingScheme.setOtherInitiativesSi(schemeDetails.getOtherInitiativesSi());
                    if (schemeDetails.getOtherInitiativesTa() != null) existingScheme.setOtherInitiativesTa(schemeDetails.getOtherInitiativesTa());
                    existingScheme.setContactInfo(schemeDetails.getContactInfoRaw());
                    if (schemeDetails.getContactInfoSi() != null) existingScheme.setContactInfoSi(schemeDetails.getContactInfoSi());
                    if (schemeDetails.getContactInfoTa() != null) existingScheme.setContactInfoTa(schemeDetails.getContactInfoTa());
                    existingScheme.setOperationalGuidelineUrl(schemeDetails.getOperationalGuidelineUrl());
                    existingScheme.setOperationalGuidelineFileName(schemeDetails.getOperationalGuidelineFileName());
                    existingScheme.setShowOtherBadge(schemeDetails.getShowOtherBadge());
                    existingScheme.setCustomSectionsRaw(schemeDetails.getCustomSectionsRaw());

                    sanitizeScheme(existingScheme);
                    Scheme updatedScheme = schemeRepository.save(existingScheme);
                    if (auditLogService != null) {
                        auditLogService.recordAction("UPDATE_SCHEME", "SCHEME", "Updated scheme ID " + id + ": " + updatedScheme.getTitle(), "SUCCESS");
                    }
                    return ResponseEntity.ok(updatedScheme);
                })
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping(value = "/upload-guideline", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'CONTENT_ADMIN', 'CONTENT_EDITOR')")
    public ResponseEntity<?> uploadGuideline(@RequestParam("file") MultipartFile file) {
        if (file == null || file.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("message", "File cannot be empty"));
        }

        try {
            String originalFilename = file.getOriginalFilename() != null ? file.getOriginalFilename() : "guideline.pdf";
            String cleanName = StringUtils.cleanPath(originalFilename);
            if (!cleanName.toLowerCase().endsWith(".pdf")) {
                return ResponseEntity.badRequest().body(Map.of("message", "Only PDF files are permitted for operational guidelines"));
            }

            String uploadDir = System.getProperty("user.dir") + File.separator + "uploads" + File.separator + "Guidelines";
            Path uploadPath = Paths.get(uploadDir);
            if (!Files.exists(uploadPath)) {
                Files.createDirectories(uploadPath);
            }

            String fileName = System.currentTimeMillis() + "_" + cleanName;
            Path targetLocation = uploadPath.resolve(fileName);
            Files.copy(file.getInputStream(), targetLocation, StandardCopyOption.REPLACE_EXISTING);

            String webUrl = "/uploads/Guidelines/" + fileName;

            Map<String, Object> result = new HashMap<>();
            result.put("url", webUrl);
            result.put("operationalGuidelineUrl", webUrl);
            result.put("guidelineFileUrl", webUrl);
            result.put("fileName", cleanName);
            result.put("operationalGuidelineFileName", cleanName);
            result.put("guidelineFileName", cleanName);
            result.put("size", file.getSize());

            return ResponseEntity.ok(result);
        } catch (IOException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("message", "Failed to upload file: " + e.getMessage()));
        }
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'CONTENT_ADMIN')")
    public ResponseEntity<Void> deleteScheme(@PathVariable Long id) {
        if (!schemeRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        schemeRepository.deleteById(id);
        if (auditLogService != null) {
            auditLogService.recordAction("DELETE_SCHEME", "SCHEME", "Deleted scheme ID " + id, "SUCCESS");
        }
        return ResponseEntity.noContent().build();
    }
}
