package com.logic.springjwt.models;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.logic.springjwt.utils.LanguageUtils;
import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "schemes")
public class Scheme {

    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    @Column(name = "title_si")
    private String titleSi;

    @Column(name = "title_ta")
    private String titleTa;

    @Column(nullable = false)
    private String category;

    @Column(name = "category_si")
    private String categorySi;

    @Column(name = "category_ta")
    private String categoryTa;

    @Column(length = 50)
    private String schemeType = "LOAN"; // "LOAN" or "SERVICE"

    private String maxAmount;

    @Column(name = "max_amount_si")
    private String maxAmountSi;

    @Column(name = "max_amount_ta")
    private String maxAmountTa;

    private String interestRate;

    @Column(name = "interest_rate_si")
    private String interestRateSi;

    @Column(name = "interest_rate_ta")
    private String interestRateTa;

    private String natureOfLoan; // e.g. "Working Capital", "Investment & Combined"

    @Column(name = "nature_of_loan_si")
    private String natureOfLoanSi;

    @Column(name = "nature_of_loan_ta")
    private String natureOfLoanTa;

    private String subsidyDetails; // e.g. "4% Govt. Subsidy (12% Total)"

    @Column(name = "subsidy_details_si")
    private String subsidyDetailsSi;

    @Column(name = "subsidy_details_ta")
    private String subsidyDetailsTa;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(name = "description_si", columnDefinition = "TEXT")
    private String descriptionSi;

    @Column(name = "description_ta", columnDefinition = "TEXT")
    private String descriptionTa;

    @Column(name = "terms", columnDefinition = "TEXT")
    private String terms;

    @Column(name = "terms_si", columnDefinition = "TEXT")
    private String termsSi;

    @Column(name = "terms_ta", columnDefinition = "TEXT")
    private String termsTa;

    @Transient
    private String activeLang;

    private String icon;

    @Column(nullable = false)
    private boolean active = true;

    @Column(length = 20)
    private String status = "ACTIVE"; // "ACTIVE", "COMING_SOON", "DRAFT"

    @Column(name = "show_other_badge")
    private Boolean showOtherBadge = false;

    private String repaymentPeriod;

    @Column(name = "repayment_period_si")
    private String repaymentPeriodSi;

    @Column(name = "repayment_period_ta")
    private String repaymentPeriodTa;

    private String gracePeriod; // Optional/nullable

    @Column(name = "grace_period_si")
    private String gracePeriodSi;

    @Column(name = "grace_period_ta")
    private String gracePeriodTa;

    @Column(columnDefinition = "TEXT")
    private String purpose;

    @Column(name = "purpose_si", columnDefinition = "TEXT")
    private String purposeSi;

    @Column(name = "purpose_ta", columnDefinition = "TEXT")
    private String purposeTa;

    @Column(columnDefinition = "TEXT")
    private String eligibility;

    @Column(name = "eligibility_si", columnDefinition = "TEXT")
    private String eligibilitySi;

    @Column(name = "eligibility_ta", columnDefinition = "TEXT")
    private String eligibilityTa;

    @Column(columnDefinition = "TEXT")
    private String participatingBanks;

    @Column(name = "participating_banks_si", columnDefinition = "TEXT")
    private String participatingBanksSi;

    @Column(name = "participating_banks_ta", columnDefinition = "TEXT")
    private String participatingBanksTa;

    @Column(columnDefinition = "TEXT")
    private String beneficiaries;

    @Column(name = "beneficiaries_si", columnDefinition = "TEXT")
    private String beneficiariesSi;

    @Column(name = "beneficiaries_ta", columnDefinition = "TEXT")
    private String beneficiariesTa;

    @Column(columnDefinition = "TEXT")
    private String requirements;

    @Column(name = "requirements_si", columnDefinition = "TEXT")
    private String requirementsSi;

    @Column(name = "requirements_ta", columnDefinition = "TEXT")
    private String requirementsTa;

    @Column(columnDefinition = "TEXT")
    private String locations; // JSON or text

    @Column(name = "locations_si", columnDefinition = "TEXT")
    private String locationsSi;

    @Column(name = "locations_ta", columnDefinition = "TEXT")
    private String locationsTa;

    @Column(columnDefinition = "TEXT")
    private String servicesProvided; // JSON or text

    @Column(name = "services_provided_si", columnDefinition = "TEXT")
    private String servicesProvidedSi;

    @Column(name = "services_provided_ta", columnDefinition = "TEXT")
    private String servicesProvidedTa;

    @Column(columnDefinition = "TEXT")
    private String centerLocationsTable; // JSON array or text

    @Column(columnDefinition = "TEXT")
    private String operationalArrangements; // TEXT

    @Column(columnDefinition = "TEXT")
    private String implementationArrangements;

    @Column(name = "implementation_arrangements_si", columnDefinition = "TEXT")
    private String implementationArrangementsSi;

    @Column(name = "implementation_arrangements_ta", columnDefinition = "TEXT")
    private String implementationArrangementsTa;

    @Column(columnDefinition = "TEXT")
    private String otherInitiatives;

    @Column(name = "other_initiatives_si", columnDefinition = "TEXT")
    private String otherInitiativesSi;

    @Column(name = "other_initiatives_ta", columnDefinition = "TEXT")
    private String otherInitiativesTa;

    @Column(columnDefinition = "TEXT")
    private String contactInfo;

    @Column(name = "contact_info_si", columnDefinition = "TEXT")
    private String contactInfoSi;

    @Column(name = "contact_info_ta", columnDefinition = "TEXT")
    private String contactInfoTa;

    @Column(columnDefinition = "TEXT")
    private String operationalGuidelineUrl;

    private String operationalGuidelineFileName;

    @Column(columnDefinition = "TEXT")
    private String maxLoanSubtext;

    @Column(name = "max_loan_subtext_si", columnDefinition = "TEXT")
    private String maxLoanSubtextSi;

    @Column(name = "max_loan_subtext_ta", columnDefinition = "TEXT")
    private String maxLoanSubtextTa;

    @Column(columnDefinition = "TEXT")
    private String interestSubtext;

    @Column(name = "interest_subtext_si", columnDefinition = "TEXT")
    private String interestSubtextSi;

    @Column(name = "interest_subtext_ta", columnDefinition = "TEXT")
    private String interestSubtextTa;

    @Column(columnDefinition = "TEXT")
    private String subsidyBadge;

    @Column(name = "subsidy_badge_si", columnDefinition = "TEXT")
    private String subsidyBadgeSi;

    @Column(name = "subsidy_badge_ta", columnDefinition = "TEXT")
    private String subsidyBadgeTa;

    @Column(columnDefinition = "TEXT")
    private String rateFootnote;

    @Column(name = "rate_footnote_si", columnDefinition = "TEXT")
    private String rateFootnoteSi;

    @Column(name = "rate_footnote_ta", columnDefinition = "TEXT")
    private String rateFootnoteTa;

    @Column(columnDefinition = "TEXT")
    private String repaymentSubtext;

    @Column(name = "repayment_subtext_si", columnDefinition = "TEXT")
    private String repaymentSubtextSi;

    @Column(name = "repayment_subtext_ta", columnDefinition = "TEXT")
    private String repaymentSubtextTa;

    @Column(columnDefinition = "TEXT")
    private String graceSubtext;

    @Column(name = "grace_subtext_si", columnDefinition = "TEXT")
    private String graceSubtextSi;

    @Column(name = "grace_subtext_ta", columnDefinition = "TEXT")
    private String graceSubtextTa;

    @Column(columnDefinition = "TEXT")
    private String gracePeriodLabel; // Optional custom label for Card 4 (defaults to "GRACE PERIOD")

    @Column(name = "grace_period_label_si", columnDefinition = "TEXT")
    private String gracePeriodLabelSi;

    @Column(name = "grace_period_label_ta", columnDefinition = "TEXT")
    private String gracePeriodLabelTa;

    @Column(columnDefinition = "TEXT")
    private String customMetrics; // JSON array of { label, value, subtext, icon }

    @Column(columnDefinition = "TEXT")
    private String locationsTable; // JSON array of { district, facilityName, address, capacity, contactNumber }

    @Column(columnDefinition = "TEXT")
    private String operationalCostNote; // Highlighted operational cost callout note

    @Column(columnDefinition = "TEXT")
    private String customSections; // JSON array of { title, type, items, content }

    public Scheme() {
    }

    public Scheme(Long id, String title, String category, String maxAmount, String interestRate, String description, String icon, boolean active) {
        this.id = id;
        this.title = title;
        this.category = category;
        this.maxAmount = maxAmount;
        this.interestRate = interestRate;
        this.description = description;
        this.icon = icon;
        this.active = active;
        this.schemeType = "LOAN";
        this.status = active ? "ACTIVE" : "DRAFT";
    }

    public Scheme(String title, String category, String maxAmount, String interestRate, String description, String icon, boolean active) {
        this.title = title;
        this.category = category;
        this.maxAmount = maxAmount;
        this.interestRate = interestRate;
        this.description = description;
        this.icon = icon;
        this.active = active;
        this.schemeType = "LOAN";
        this.status = active ? "ACTIVE" : "DRAFT";
    }

    public Scheme(String title, String category, String maxAmount, String interestRate, String description, String icon, boolean active,
                  String repaymentPeriod, String gracePeriod, String purpose, String eligibility, String participatingBanks) {
        this.title = title;
        this.category = category;
        this.maxAmount = maxAmount;
        this.interestRate = interestRate;
        this.description = description;
        this.icon = icon;
        this.active = active;
        this.repaymentPeriod = repaymentPeriod;
        this.gracePeriod = gracePeriod;
        this.purpose = purpose;
        this.eligibility = eligibility;
        this.participatingBanks = participatingBanks;
        this.schemeType = "LOAN";
        this.status = active ? "ACTIVE" : "DRAFT";
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Scheme applyLanguage(String lang) {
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

    public String getCategory() {
        return LanguageUtils.pickLocalized(this.activeLang, this.category, this.categorySi, this.categoryTa);
    }

    public void setCategory(String category) {
        this.category = category;
    }

    @JsonIgnore
    public String getCategoryRaw() {
        return this.category;
    }

    @JsonProperty("categoryEn")
    public String getCategoryEn() {
        return this.category;
    }

    @JsonProperty("categoryEn")
    public void setCategoryEn(String categoryEn) {
        if (this.category == null || this.category.isEmpty()) {
            this.category = categoryEn;
        }
    }

    public String getCategorySi() {
        return categorySi;
    }

    public void setCategorySi(String categorySi) {
        this.categorySi = categorySi;
    }

    public String getCategoryTa() {
        return categoryTa;
    }

    public void setCategoryTa(String categoryTa) {
        this.categoryTa = categoryTa;
    }

    public String getSchemeType() {
        return schemeType != null && !schemeType.trim().isEmpty() ? schemeType : "LOAN";
    }

    public void setSchemeType(String schemeType) {
        this.schemeType = schemeType != null && !schemeType.trim().isEmpty() ? schemeType : "LOAN";
    }

    public String getMaxAmount() {
        return LanguageUtils.pickLocalized(this.activeLang, this.maxAmount, this.maxAmountSi, this.maxAmountTa);
    }

    public void setMaxAmount(String maxAmount) {
        this.maxAmount = maxAmount;
    }

    @JsonIgnore
    public String getMaxAmountRaw() {
        return this.maxAmount;
    }

    @JsonProperty("maxAmountEn")
    public String getMaxAmountEn() {
        return this.maxAmount;
    }

    public String getMaxAmountSi() {
        return maxAmountSi;
    }

    public void setMaxAmountSi(String maxAmountSi) {
        this.maxAmountSi = maxAmountSi;
    }

    public String getMaxAmountTa() {
        return maxAmountTa;
    }

    public void setMaxAmountTa(String maxAmountTa) {
        this.maxAmountTa = maxAmountTa;
    }

    public String getInterestRate() {
        return LanguageUtils.pickLocalized(this.activeLang, this.interestRate, this.interestRateSi, this.interestRateTa);
    }

    public void setInterestRate(String interestRate) {
        this.interestRate = interestRate;
    }

    @JsonIgnore
    public String getInterestRateRaw() {
        return this.interestRate;
    }

    @JsonProperty("interestRateEn")
    public String getInterestRateEn() {
        return this.interestRate;
    }

    public String getInterestRateSi() {
        return interestRateSi;
    }

    public void setInterestRateSi(String interestRateSi) {
        this.interestRateSi = interestRateSi;
    }

    public String getInterestRateTa() {
        return interestRateTa;
    }

    public void setInterestRateTa(String interestRateTa) {
        this.interestRateTa = interestRateTa;
    }

    public String getNatureOfLoan() {
        return LanguageUtils.pickLocalized(this.activeLang, this.natureOfLoan, this.natureOfLoanSi, this.natureOfLoanTa);
    }

    public void setNatureOfLoan(String natureOfLoan) {
        this.natureOfLoan = natureOfLoan;
    }

    @JsonIgnore
    public String getNatureOfLoanRaw() {
        return this.natureOfLoan;
    }

    @JsonProperty("natureOfLoanEn")
    public String getNatureOfLoanEn() {
        return this.natureOfLoan;
    }

    public String getNatureOfLoanSi() {
        return natureOfLoanSi;
    }

    public void setNatureOfLoanSi(String natureOfLoanSi) {
        this.natureOfLoanSi = natureOfLoanSi;
    }

    public String getNatureOfLoanTa() {
        return natureOfLoanTa;
    }

    public void setNatureOfLoanTa(String natureOfLoanTa) {
        this.natureOfLoanTa = natureOfLoanTa;
    }

    public String getSubsidyDetails() {
        return LanguageUtils.pickLocalized(this.activeLang, this.subsidyDetails, this.subsidyDetailsSi, this.subsidyDetailsTa);
    }

    @JsonProperty("subsidyDetails")
    @JsonAlias({"subsidyDetails", "subsidy_details"})
    public void setSubsidyDetails(String subsidyDetails) {
        this.subsidyDetails = subsidyDetails;
    }

    @JsonIgnore
    public String getSubsidyDetailsRaw() {
        return this.subsidyDetails;
    }

    @JsonProperty("subsidyDetailsEn")
    public String getSubsidyDetailsEn() {
        return this.subsidyDetails;
    }

    public String getSubsidyDetailsSi() {
        return subsidyDetailsSi;
    }

    public void setSubsidyDetailsSi(String subsidyDetailsSi) {
        this.subsidyDetailsSi = subsidyDetailsSi;
    }

    public String getSubsidyDetailsTa() {
        return subsidyDetailsTa;
    }

    public void setSubsidyDetailsTa(String subsidyDetailsTa) {
        this.subsidyDetailsTa = subsidyDetailsTa;
    }

    public String getDescription() {
        return LanguageUtils.pickLocalized(this.activeLang, this.description, this.descriptionSi, this.descriptionTa);
    }

    public void setDescription(String description) {
        this.description = description;
    }

    @JsonIgnore
    public String getDescriptionRaw() {
        return this.description;
    }

    @JsonProperty("descriptionEn")
    public String getDescriptionEn() {
        return this.description;
    }

    @JsonProperty("descriptionEn")
    public void setDescriptionEn(String descriptionEn) {
        if (this.description == null || this.description.isEmpty()) {
            this.description = descriptionEn;
        }
    }

    public String getDescriptionSi() {
        return descriptionSi;
    }

    public void setDescriptionSi(String descriptionSi) {
        this.descriptionSi = descriptionSi;
    }

    public String getDescriptionTa() {
        return descriptionTa;
    }

    public void setDescriptionTa(String descriptionTa) {
        this.descriptionTa = descriptionTa;
    }

    public String getTerms() {
        return LanguageUtils.pickLocalized(this.activeLang, this.terms, this.termsSi, this.termsTa);
    }

    public void setTerms(String terms) {
        this.terms = terms;
    }

    @JsonIgnore
    public String getTermsRaw() {
        return this.terms;
    }

    @JsonProperty("termsEn")
    public String getTermsEn() {
        return this.terms;
    }

    @JsonProperty("termsEn")
    public void setTermsEn(String termsEn) {
        if (this.terms == null || this.terms.isEmpty()) {
            this.terms = termsEn;
        }
    }

    public String getTermsSi() {
        return termsSi;
    }

    public void setTermsSi(String termsSi) {
        this.termsSi = termsSi;
    }

    public String getTermsTa() {
        return termsTa;
    }

    public void setTermsTa(String termsTa) {
        this.termsTa = termsTa;
    }

    public String getIcon() {
        return icon;
    }

    public void setIcon(String icon) {
        this.icon = icon;
    }

    public boolean isActive() {
        if (this.status != null && !this.status.trim().isEmpty()) {
            return !"DRAFT".equalsIgnoreCase(this.status.trim());
        }
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
        if (!active) {
            this.status = "DRAFT";
        } else if (this.status == null || "DRAFT".equalsIgnoreCase(this.status.trim())) {
            this.status = "ACTIVE";
        }
    }

    public String getStatus() {
        if (this.status != null && !this.status.trim().isEmpty()) {
            return this.status.trim().toUpperCase();
        }
        return this.active ? "ACTIVE" : "DRAFT";
    }

    public void setStatus(String status) {
        if (status != null && !status.trim().isEmpty()) {
            this.status = status.trim().toUpperCase();
            this.active = !"DRAFT".equalsIgnoreCase(this.status);
        } else {
            this.status = this.active ? "ACTIVE" : "DRAFT";
        }
    }

    @JsonProperty("showOtherBadge")
    public Boolean getShowOtherBadge() {
        return Boolean.TRUE.equals(this.showOtherBadge);
    }

    @JsonProperty("showOtherBadge")
    @JsonAlias({"show_other_badge", "showOtherBadge"})
    public void setShowOtherBadge(Boolean showOtherBadge) {
        this.showOtherBadge = Boolean.TRUE.equals(showOtherBadge);
    }

    @JsonIgnore
    public boolean isShowOtherBadge() {
        return Boolean.TRUE.equals(this.showOtherBadge);
    }

    private String extractListOrText(JsonNode node) {
        if (node == null || node.isNull()) {
            return null;
        } else if (node.isArray()) {
            List<String> list = new ArrayList<>();
            for (JsonNode item : node) {
                if (item != null && !item.isNull()) {
                    String s = item.asText().trim();
                    if (!s.isEmpty()) list.add(s);
                }
            }
            return String.join("\n", list);
        } else {
            return node.asText();
        }
    }

    private Object parseJsonArrayOrString(String raw) {
        if (raw == null) return null;
        String trimmed = raw.trim();
        if (trimmed.startsWith("[") && trimmed.endsWith("]")) {
            try {
                return OBJECT_MAPPER.readTree(trimmed);
            } catch (Exception ignored) {}
        }
        return raw;
    }

    private String serializeJsonNodeOrText(JsonNode node) {
        if (node == null || node.isNull()) {
            return null;
        } else if (node.isTextual()) {
            return node.asText();
        } else {
            return node.toString();
        }
    }

    public String getRepaymentPeriod() {
        return LanguageUtils.pickLocalized(this.activeLang, this.repaymentPeriod, this.repaymentPeriodSi, this.repaymentPeriodTa);
    }

    public void setRepaymentPeriod(String repaymentPeriod) {
        this.repaymentPeriod = repaymentPeriod;
    }

    @JsonIgnore
    public String getRepaymentPeriodRaw() {
        return this.repaymentPeriod;
    }

    @JsonProperty("repaymentPeriodEn")
    public String getRepaymentPeriodEn() {
        return this.repaymentPeriod;
    }

    public String getRepaymentPeriodSi() {
        return repaymentPeriodSi;
    }

    public void setRepaymentPeriodSi(String repaymentPeriodSi) {
        this.repaymentPeriodSi = repaymentPeriodSi;
    }

    public String getRepaymentPeriodTa() {
        return repaymentPeriodTa;
    }

    public void setRepaymentPeriodTa(String repaymentPeriodTa) {
        this.repaymentPeriodTa = repaymentPeriodTa;
    }

    public String getGracePeriod() {
        return LanguageUtils.pickLocalized(this.activeLang, this.gracePeriod, this.gracePeriodSi, this.gracePeriodTa);
    }

    public void setGracePeriod(String gracePeriod) {
        this.gracePeriod = gracePeriod;
    }

    @JsonIgnore
    public String getGracePeriodRaw() {
        return this.gracePeriod;
    }

    @JsonProperty("gracePeriodEn")
    public String getGracePeriodEn() {
        return this.gracePeriod;
    }

    public String getGracePeriodSi() {
        return gracePeriodSi;
    }

    public void setGracePeriodSi(String gracePeriodSi) {
        this.gracePeriodSi = gracePeriodSi;
    }

    public String getGracePeriodTa() {
        return gracePeriodTa;
    }

    public void setGracePeriodTa(String gracePeriodTa) {
        this.gracePeriodTa = gracePeriodTa;
    }

    public String getPurpose() {
        return LanguageUtils.pickLocalized(this.activeLang, this.purpose, this.purposeSi, this.purposeTa);
    }

    @JsonProperty("purpose")
    public void setPurpose(JsonNode node) {
        this.purpose = extractListOrText(node);
    }

    @JsonIgnore
    public void setPurpose(String purpose) {
        this.purpose = purpose;
    }

    @JsonIgnore
    public String getPurposeRaw() {
        return this.purpose;
    }

    @JsonProperty("purposeEn")
    public String getPurposeEn() {
        return this.purpose;
    }

    public String getPurposeSi() {
        return purposeSi;
    }

    @JsonProperty("purposeSi")
    public void setPurposeSi(JsonNode node) {
        this.purposeSi = extractListOrText(node);
    }

    @JsonIgnore
    public void setPurposeSi(String purposeSi) {
        this.purposeSi = purposeSi;
    }

    public String getPurposeTa() {
        return purposeTa;
    }

    @JsonProperty("purposeTa")
    public void setPurposeTa(JsonNode node) {
        this.purposeTa = extractListOrText(node);
    }

    @JsonIgnore
    public void setPurposeTa(String purposeTa) {
        this.purposeTa = purposeTa;
    }

    public String getEligibility() {
        return LanguageUtils.pickLocalized(this.activeLang, this.eligibility, this.eligibilitySi, this.eligibilityTa);
    }

    @JsonProperty("eligibility")
    public void setEligibility(JsonNode node) {
        this.eligibility = extractListOrText(node);
    }

    @JsonIgnore
    public void setEligibility(String eligibility) {
        this.eligibility = eligibility;
    }

    @JsonIgnore
    public String getEligibilityRaw() {
        return this.eligibility;
    }

    @JsonProperty("eligibilityEn")
    public String getEligibilityEn() {
        return this.eligibility;
    }

    public String getEligibilitySi() {
        return eligibilitySi;
    }

    @JsonProperty("eligibilitySi")
    public void setEligibilitySi(JsonNode node) {
        this.eligibilitySi = extractListOrText(node);
    }

    @JsonIgnore
    public void setEligibilitySi(String eligibilitySi) {
        this.eligibilitySi = eligibilitySi;
    }

    public String getEligibilityTa() {
        return eligibilityTa;
    }

    @JsonProperty("eligibilityTa")
    public void setEligibilityTa(JsonNode node) {
        this.eligibilityTa = extractListOrText(node);
    }

    @JsonIgnore
    public void setEligibilityTa(String eligibilityTa) {
        this.eligibilityTa = eligibilityTa;
    }

    public String getParticipatingBanks() {
        return LanguageUtils.pickLocalized(this.activeLang, this.participatingBanks, this.participatingBanksSi, this.participatingBanksTa);
    }

    public void setParticipatingBanks(String participatingBanks) {
        this.participatingBanks = participatingBanks;
    }

    @JsonIgnore
    public String getParticipatingBanksRaw() {
        return this.participatingBanks;
    }

    @JsonProperty("participatingBanksEn")
    public String getParticipatingBanksEn() {
        return this.participatingBanks;
    }

    public String getParticipatingBanksSi() {
        return participatingBanksSi;
    }

    public void setParticipatingBanksSi(String participatingBanksSi) {
        this.participatingBanksSi = participatingBanksSi;
    }

    public String getParticipatingBanksTa() {
        return participatingBanksTa;
    }

    public void setParticipatingBanksTa(String participatingBanksTa) {
        this.participatingBanksTa = participatingBanksTa;
    }

    public String getBeneficiaries() {
        return LanguageUtils.pickLocalized(this.activeLang, this.beneficiaries, this.beneficiariesSi, this.beneficiariesTa);
    }

    @JsonProperty("beneficiaries")
    public void setBeneficiaries(JsonNode node) {
        this.beneficiaries = extractListOrText(node);
    }

    @JsonIgnore
    public void setBeneficiaries(String beneficiaries) {
        this.beneficiaries = beneficiaries;
    }

    @JsonIgnore
    public String getBeneficiariesRaw() {
        return this.beneficiaries;
    }

    @JsonProperty("beneficiariesEn")
    public String getBeneficiariesEn() {
        return this.beneficiaries;
    }

    public String getBeneficiariesSi() {
        return beneficiariesSi;
    }

    @JsonProperty("beneficiariesSi")
    public void setBeneficiariesSi(JsonNode node) {
        this.beneficiariesSi = extractListOrText(node);
    }

    @JsonIgnore
    public void setBeneficiariesSi(String beneficiariesSi) {
        this.beneficiariesSi = beneficiariesSi;
    }

    public String getBeneficiariesTa() {
        return beneficiariesTa;
    }

    @JsonProperty("beneficiariesTa")
    public void setBeneficiariesTa(JsonNode node) {
        this.beneficiariesTa = extractListOrText(node);
    }

    @JsonIgnore
    public void setBeneficiariesTa(String beneficiariesTa) {
        this.beneficiariesTa = beneficiariesTa;
    }

    public String getRequirements() {
        return LanguageUtils.pickLocalized(this.activeLang, this.requirements, this.requirementsSi, this.requirementsTa);
    }

    @JsonProperty("requirements")
    public void setRequirements(JsonNode node) {
        this.requirements = extractListOrText(node);
    }

    @JsonIgnore
    public void setRequirements(String requirements) {
        this.requirements = requirements;
    }

    @JsonIgnore
    public String getRequirementsRaw() {
        return this.requirements;
    }

    @JsonProperty("requirementsEn")
    public String getRequirementsEn() {
        return this.requirements;
    }

    public String getRequirementsSi() {
        return requirementsSi;
    }

    @JsonProperty("requirementsSi")
    public void setRequirementsSi(JsonNode node) {
        this.requirementsSi = extractListOrText(node);
    }

    @JsonIgnore
    public void setRequirementsSi(String requirementsSi) {
        this.requirementsSi = requirementsSi;
    }

    public String getRequirementsTa() {
        return requirementsTa;
    }

    @JsonProperty("requirementsTa")
    public void setRequirementsTa(JsonNode node) {
        this.requirementsTa = extractListOrText(node);
    }

    @JsonIgnore
    public void setRequirementsTa(String requirementsTa) {
        this.requirementsTa = requirementsTa;
    }

    @JsonProperty("locations")
    public Object getLocations() {
        String selected = LanguageUtils.pickLocalized(this.activeLang, this.locations, this.locationsSi, this.locationsTa);
        return parseJsonArrayOrString(selected);
    }

    @JsonProperty("locations")
    public void setLocations(JsonNode node) {
        this.locations = serializeJsonNodeOrText(node);
    }

    @JsonProperty("locationsEn")
    public Object getLocationsEn() {
        return parseJsonArrayOrString(this.locations);
    }

    @JsonProperty("locationsSi")
    public Object getLocationsSi() {
        return parseJsonArrayOrString(this.locationsSi);
    }

    @JsonProperty("locationsSi")
    public void setLocationsSi(JsonNode node) {
        this.locationsSi = serializeJsonNodeOrText(node);
    }

    @JsonProperty("locationsTa")
    public Object getLocationsTa() {
        return parseJsonArrayOrString(this.locationsTa);
    }

    @JsonProperty("locationsTa")
    public void setLocationsTa(JsonNode node) {
        this.locationsTa = serializeJsonNodeOrText(node);
    }

    @JsonIgnore
    public String getLocationsRaw() {
        return this.locations;
    }

    @JsonIgnore
    public void setLocationsRaw(String locations) {
        this.locations = locations;
    }

    @JsonIgnore
    public String getLocationsSiRaw() {
        return this.locationsSi;
    }

    @JsonIgnore
    public void setLocationsSiRaw(String locationsSi) {
        this.locationsSi = locationsSi;
    }

    @JsonIgnore
    public String getLocationsTaRaw() {
        return this.locationsTa;
    }

    @JsonIgnore
    public void setLocationsTaRaw(String locationsTa) {
        this.locationsTa = locationsTa;
    }

    @JsonProperty("servicesProvided")
    public Object getServicesProvided() {
        String selected = LanguageUtils.pickLocalized(this.activeLang, this.servicesProvided, this.servicesProvidedSi, this.servicesProvidedTa);
        return parseJsonArrayOrString(selected);
    }

    @JsonProperty("servicesProvided")
    public void setServicesProvided(JsonNode node) {
        this.servicesProvided = serializeJsonNodeOrText(node);
    }

    @JsonProperty("servicesProvidedEn")
    public Object getServicesProvidedEn() {
        return parseJsonArrayOrString(this.servicesProvided);
    }

    @JsonProperty("servicesProvidedSi")
    public Object getServicesProvidedSi() {
        return parseJsonArrayOrString(this.servicesProvidedSi);
    }

    @JsonProperty("servicesProvidedSi")
    public void setServicesProvidedSi(JsonNode node) {
        this.servicesProvidedSi = serializeJsonNodeOrText(node);
    }

    @JsonProperty("servicesProvidedTa")
    public Object getServicesProvidedTa() {
        return parseJsonArrayOrString(this.servicesProvidedTa);
    }

    @JsonProperty("servicesProvidedTa")
    public void setServicesProvidedTa(JsonNode node) {
        this.servicesProvidedTa = serializeJsonNodeOrText(node);
    }

    @JsonIgnore
    public String getServicesProvidedRaw() {
        return this.servicesProvided;
    }

    @JsonIgnore
    public void setServicesProvidedRaw(String servicesProvided) {
        this.servicesProvided = servicesProvided;
    }

    @JsonIgnore
    public String getServicesProvidedSiRaw() {
        return this.servicesProvidedSi;
    }

    @JsonIgnore
    public void setServicesProvidedSiRaw(String servicesProvidedSi) {
        this.servicesProvidedSi = servicesProvidedSi;
    }

    @JsonIgnore
    public String getServicesProvidedTaRaw() {
        return this.servicesProvidedTa;
    }

    @JsonIgnore
    public void setServicesProvidedTaRaw(String servicesProvidedTa) {
        this.servicesProvidedTa = servicesProvidedTa;
    }

    @JsonProperty("center_locations_table")
    public Object getCenterLocationsTable() {
        if (this.centerLocationsTable == null) return null;
        String trimmed = this.centerLocationsTable.trim();
        if (trimmed.startsWith("[") && trimmed.endsWith("]")) {
            try {
                return OBJECT_MAPPER.readTree(trimmed);
            } catch (Exception ignored) {}
        }
        return this.centerLocationsTable;
    }

    @JsonProperty("center_locations_table")
    @JsonAlias({"centerLocationsTable", "center_locations_table"})
    public void setCenterLocationsTable(JsonNode node) {
        if (node == null || node.isNull()) {
            this.centerLocationsTable = null;
        } else if (node.isTextual()) {
            this.centerLocationsTable = node.asText();
        } else {
            this.centerLocationsTable = node.toString();
        }
    }

    @JsonProperty("centerLocationsTable")
    public Object getCenterLocationsTableCamel() {
        return getCenterLocationsTable();
    }

    @JsonProperty("centerLocationsTable")
    public void setCenterLocationsTableCamel(JsonNode node) {
        setCenterLocationsTable(node);
    }

    @JsonIgnore
    public String getCenterLocationsTableRaw() {
        return this.centerLocationsTable;
    }

    @JsonIgnore
    public void setCenterLocationsTableRaw(String centerLocationsTable) {
        this.centerLocationsTable = centerLocationsTable;
    }

    @JsonProperty("operational_arrangements")
    public String getOperationalArrangements() {
        return operationalArrangements;
    }

    @JsonProperty("operational_arrangements")
    @JsonAlias({"operationalArrangements", "operational_arrangements"})
    public void setOperationalArrangements(String operationalArrangements) {
        this.operationalArrangements = operationalArrangements;
    }

    @JsonProperty("operationalArrangements")
    public String getOperationalArrangementsCamel() {
        return this.operationalArrangements;
    }

    @JsonProperty("operationalArrangements")
    public void setOperationalArrangementsCamel(String operationalArrangements) {
        if (operationalArrangements != null && !operationalArrangements.trim().isEmpty()) {
            this.operationalArrangements = operationalArrangements;
        }
    }

    public String getImplementationArrangements() {
        return LanguageUtils.pickLocalized(this.activeLang, this.implementationArrangements, this.implementationArrangementsSi, this.implementationArrangementsTa);
    }

    public void setImplementationArrangements(String implementationArrangements) {
        this.implementationArrangements = implementationArrangements;
    }

    @JsonIgnore
    public String getImplementationArrangementsRaw() {
        return this.implementationArrangements;
    }

    @JsonProperty("implementationArrangementsEn")
    public String getImplementationArrangementsEn() {
        return this.implementationArrangements;
    }

    public String getImplementationArrangementsSi() {
        return implementationArrangementsSi;
    }

    public void setImplementationArrangementsSi(String implementationArrangementsSi) {
        this.implementationArrangementsSi = implementationArrangementsSi;
    }

    public String getImplementationArrangementsTa() {
        return implementationArrangementsTa;
    }

    public void setImplementationArrangementsTa(String implementationArrangementsTa) {
        this.implementationArrangementsTa = implementationArrangementsTa;
    }

    public String getOtherInitiatives() {
        return LanguageUtils.pickLocalized(this.activeLang, this.otherInitiatives, this.otherInitiativesSi, this.otherInitiativesTa);
    }

    public void setOtherInitiatives(String otherInitiatives) {
        this.otherInitiatives = otherInitiatives;
    }

    @JsonIgnore
    public String getOtherInitiativesRaw() {
        return this.otherInitiatives;
    }

    @JsonProperty("otherInitiativesEn")
    public String getOtherInitiativesEn() {
        return this.otherInitiatives;
    }

    public String getOtherInitiativesSi() {
        return otherInitiativesSi;
    }

    public void setOtherInitiativesSi(String otherInitiativesSi) {
        this.otherInitiativesSi = otherInitiativesSi;
    }

    public String getOtherInitiativesTa() {
        return otherInitiativesTa;
    }

    public void setOtherInitiativesTa(String otherInitiativesTa) {
        this.otherInitiativesTa = otherInitiativesTa;
    }

    public String getContactInfo() {
        return LanguageUtils.pickLocalized(this.activeLang, this.contactInfo, this.contactInfoSi, this.contactInfoTa);
    }

    public void setContactInfo(String contactInfo) {
        this.contactInfo = contactInfo;
    }

    @JsonIgnore
    public String getContactInfoRaw() {
        return this.contactInfo;
    }

    @JsonProperty("contactInfoEn")
    public String getContactInfoEn() {
        return this.contactInfo;
    }

    public String getContactInfoSi() {
        return contactInfoSi;
    }

    public void setContactInfoSi(String contactInfoSi) {
        this.contactInfoSi = contactInfoSi;
    }

    public String getContactInfoTa() {
        return contactInfoTa;
    }

    public void setContactInfoTa(String contactInfoTa) {
        this.contactInfoTa = contactInfoTa;
    }

    public String getOperationalGuidelineUrl() {
        return operationalGuidelineUrl;
    }

    public void setOperationalGuidelineUrl(String operationalGuidelineUrl) {
        this.operationalGuidelineUrl = operationalGuidelineUrl;
    }

    public String getOperationalGuidelineFileName() {
        return operationalGuidelineFileName;
    }

    public void setOperationalGuidelineFileName(String operationalGuidelineFileName) {
        this.operationalGuidelineFileName = operationalGuidelineFileName;
    }

    @JsonProperty("guidelineFileUrl")
    public String getGuidelineFileUrl() {
        return this.operationalGuidelineUrl;
    }

    @JsonProperty("guidelineFileUrl")
    public void setGuidelineFileUrl(String guidelineFileUrl) {
        if (guidelineFileUrl != null && !guidelineFileUrl.trim().isEmpty()) {
            this.operationalGuidelineUrl = guidelineFileUrl;
        }
    }

    @JsonProperty("guidelineFileName")
    public String getGuidelineFileName() {
        return this.operationalGuidelineFileName;
    }

    @JsonProperty("guidelineFileName")
    public void setGuidelineFileName(String guidelineFileName) {
        if (guidelineFileName != null && !guidelineFileName.trim().isEmpty()) {
            this.operationalGuidelineFileName = guidelineFileName;
        }
    }

    // --- Metric Cards Structured Subtext & Footnote Slots ---

    @JsonProperty("maxLoanAmount")
    public String getMaxLoanAmount() {
        return getMaxAmount();
    }

    @JsonProperty("maxLoanAmount")
    public void setMaxLoanAmount(String maxLoanAmount) {
        if (maxLoanAmount != null && !maxLoanAmount.trim().isEmpty()) {
            this.maxAmount = maxLoanAmount;
        }
    }

    public String getMaxLoanSubtext() {
        return LanguageUtils.pickLocalized(this.activeLang, this.maxLoanSubtext, this.maxLoanSubtextSi, this.maxLoanSubtextTa);
    }

    @JsonProperty("maxLoanSubtext")
    @JsonAlias({"maxLoanSubtext", "max_loan_subtext"})
    public void setMaxLoanSubtext(String maxLoanSubtext) {
        this.maxLoanSubtext = maxLoanSubtext;
    }

    @JsonIgnore
    public String getMaxLoanSubtextRaw() {
        return this.maxLoanSubtext;
    }

    @JsonProperty("maxLoanSubtextEn")
    public String getMaxLoanSubtextEn() {
        return this.maxLoanSubtext;
    }

    public String getMaxLoanSubtextSi() {
        return maxLoanSubtextSi;
    }

    public void setMaxLoanSubtextSi(String maxLoanSubtextSi) {
        this.maxLoanSubtextSi = maxLoanSubtextSi;
    }

    public String getMaxLoanSubtextTa() {
        return maxLoanSubtextTa;
    }

    public void setMaxLoanSubtextTa(String maxLoanSubtextTa) {
        this.maxLoanSubtextTa = maxLoanSubtextTa;
    }

    public String getInterestSubtext() {
        return LanguageUtils.pickLocalized(this.activeLang, this.interestSubtext, this.interestSubtextSi, this.interestSubtextTa);
    }

    @JsonProperty("interestSubtext")
    @JsonAlias({"interestSubtext", "interest_subtext"})
    public void setInterestSubtext(String interestSubtext) {
        this.interestSubtext = interestSubtext;
    }

    @JsonIgnore
    public String getInterestSubtextRaw() {
        return this.interestSubtext;
    }

    @JsonProperty("interestSubtextEn")
    public String getInterestSubtextEn() {
        return this.interestSubtext;
    }

    public String getInterestSubtextSi() {
        return interestSubtextSi;
    }

    public void setInterestSubtextSi(String interestSubtextSi) {
        this.interestSubtextSi = interestSubtextSi;
    }

    public String getInterestSubtextTa() {
        return interestSubtextTa;
    }

    public void setInterestSubtextTa(String interestSubtextTa) {
        this.interestSubtextTa = interestSubtextTa;
    }

    public String getSubsidyBadge() {
        return LanguageUtils.pickLocalized(this.activeLang, this.subsidyBadge, this.subsidyBadgeSi, this.subsidyBadgeTa);
    }

    @JsonProperty("subsidyBadge")
    @JsonAlias({"subsidyBadge", "subsidy_badge"})
    public void setSubsidyBadge(String subsidyBadge) {
        this.subsidyBadge = subsidyBadge;
    }

    @JsonIgnore
    public String getSubsidyBadgeRaw() {
        return this.subsidyBadge;
    }

    @JsonProperty("subsidyBadgeEn")
    public String getSubsidyBadgeEn() {
        return this.subsidyBadge;
    }

    public String getSubsidyBadgeSi() {
        return subsidyBadgeSi;
    }

    public void setSubsidyBadgeSi(String subsidyBadgeSi) {
        this.subsidyBadgeSi = subsidyBadgeSi;
    }

    public String getSubsidyBadgeTa() {
        return subsidyBadgeTa;
    }

    public void setSubsidyBadgeTa(String subsidyBadgeTa) {
        this.subsidyBadgeTa = subsidyBadgeTa;
    }

    public String getRateFootnote() {
        return LanguageUtils.pickLocalized(this.activeLang, this.rateFootnote, this.rateFootnoteSi, this.rateFootnoteTa);
    }

    @JsonProperty("rateFootnote")
    @JsonAlias({"rateFootnote", "rate_footnote"})
    public void setRateFootnote(String rateFootnote) {
        this.rateFootnote = rateFootnote;
    }

    @JsonIgnore
    public String getRateFootnoteRaw() {
        return this.rateFootnote;
    }

    @JsonProperty("rateFootnoteEn")
    public String getRateFootnoteEn() {
        return this.rateFootnote;
    }

    public String getRateFootnoteSi() {
        return rateFootnoteSi;
    }

    public void setRateFootnoteSi(String rateFootnoteSi) {
        this.rateFootnoteSi = rateFootnoteSi;
    }

    public String getRateFootnoteTa() {
        return rateFootnoteTa;
    }

    public void setRateFootnoteTa(String rateFootnoteTa) {
        this.rateFootnoteTa = rateFootnoteTa;
    }

    public String getRepaymentSubtext() {
        return LanguageUtils.pickLocalized(this.activeLang, this.repaymentSubtext, this.repaymentSubtextSi, this.repaymentSubtextTa);
    }

    @JsonProperty("repaymentSubtext")
    @JsonAlias({"repaymentSubtext", "repayment_subtext"})
    public void setRepaymentSubtext(String repaymentSubtext) {
        this.repaymentSubtext = repaymentSubtext;
    }

    @JsonIgnore
    public String getRepaymentSubtextRaw() {
        return this.repaymentSubtext;
    }

    @JsonProperty("repaymentSubtextEn")
    public String getRepaymentSubtextEn() {
        return this.repaymentSubtext;
    }

    public String getRepaymentSubtextSi() {
        return repaymentSubtextSi;
    }

    public void setRepaymentSubtextSi(String repaymentSubtextSi) {
        this.repaymentSubtextSi = repaymentSubtextSi;
    }

    public String getRepaymentSubtextTa() {
        return repaymentSubtextTa;
    }

    public void setRepaymentSubtextTa(String repaymentSubtextTa) {
        this.repaymentSubtextTa = repaymentSubtextTa;
    }

    public String getGraceSubtext() {
        return LanguageUtils.pickLocalized(this.activeLang, this.graceSubtext, this.graceSubtextSi, this.graceSubtextTa);
    }

    @JsonProperty("graceSubtext")
    @JsonAlias({"graceSubtext", "grace_subtext"})
    public void setGraceSubtext(String graceSubtext) {
        this.graceSubtext = graceSubtext;
    }

    @JsonIgnore
    public String getGraceSubtextRaw() {
        return this.graceSubtext;
    }

    @JsonProperty("graceSubtextEn")
    public String getGraceSubtextEn() {
        return this.graceSubtext;
    }

    public String getGraceSubtextSi() {
        return graceSubtextSi;
    }

    public void setGraceSubtextSi(String graceSubtextSi) {
        this.graceSubtextSi = graceSubtextSi;
    }

    public String getGraceSubtextTa() {
        return graceSubtextTa;
    }

    public void setGraceSubtextTa(String graceSubtextTa) {
        this.graceSubtextTa = graceSubtextTa;
    }

    public String getGracePeriodLabel() {
        return LanguageUtils.pickLocalized(this.activeLang, this.gracePeriodLabel, this.gracePeriodLabelSi, this.gracePeriodLabelTa);
    }

    @JsonProperty("gracePeriodLabel")
    @JsonAlias({"gracePeriodLabel", "grace_period_label"})
    public void setGracePeriodLabel(String gracePeriodLabel) {
        this.gracePeriodLabel = gracePeriodLabel;
    }

    @JsonIgnore
    public String getGracePeriodLabelRaw() {
        return this.gracePeriodLabel;
    }

    @JsonProperty("gracePeriodLabelEn")
    public String getGracePeriodLabelEn() {
        return this.gracePeriodLabel;
    }

    public String getGracePeriodLabelSi() {
        return gracePeriodLabelSi;
    }

    public void setGracePeriodLabelSi(String gracePeriodLabelSi) {
        this.gracePeriodLabelSi = gracePeriodLabelSi;
    }

    public String getGracePeriodLabelTa() {
        return gracePeriodLabelTa;
    }

    public void setGracePeriodLabelTa(String gracePeriodLabelTa) {
        this.gracePeriodLabelTa = gracePeriodLabelTa;
    }

    // --- Custom Metrics for Institutional Services (OTHER / SERVICE) ---

    @JsonProperty("customMetrics")
    public Object getCustomMetrics() {
        if (this.customMetrics == null) return null;
        String trimmed = this.customMetrics.trim();
        if (trimmed.startsWith("[") && trimmed.endsWith("]")) {
            try {
                return OBJECT_MAPPER.readTree(trimmed);
            } catch (Exception ignored) {}
        }
        return this.customMetrics;
    }

    @JsonProperty("customMetrics")
    @JsonAlias({"customMetrics", "custom_metrics"})
    public void setCustomMetrics(JsonNode node) {
        if (node == null || node.isNull()) {
            this.customMetrics = null;
        } else if (node.isTextual()) {
            this.customMetrics = node.asText();
        } else {
            this.customMetrics = node.toString();
        }
    }

    @JsonIgnore
    public String getCustomMetricsRaw() {
        return this.customMetrics;
    }

    @JsonIgnore
    public void setCustomMetricsRaw(String customMetrics) {
        this.customMetrics = customMetrics;
    }

    // --- Dynamic Locations Table ---

    @JsonProperty("locationsTable")
    public Object getLocationsTable() {
        String val = this.locationsTable != null ? this.locationsTable : this.centerLocationsTable;
        if (val == null) return null;
        String trimmed = val.trim();
        if (trimmed.startsWith("[") && trimmed.endsWith("]")) {
            try {
                return OBJECT_MAPPER.readTree(trimmed);
            } catch (Exception ignored) {}
        }
        return val;
    }

    @JsonProperty("locationsTable")
    @JsonAlias({"locationsTable", "locations_table"})
    public void setLocationsTable(JsonNode node) {
        if (node == null || node.isNull()) {
            this.locationsTable = null;
        } else if (node.isTextual()) {
            this.locationsTable = node.asText();
            if (this.centerLocationsTable == null) {
                this.centerLocationsTable = this.locationsTable;
            }
        } else {
            this.locationsTable = node.toString();
            if (this.centerLocationsTable == null) {
                this.centerLocationsTable = this.locationsTable;
            }
        }
    }

    @JsonIgnore
    public String getLocationsTableRaw() {
        return this.locationsTable != null ? this.locationsTable : this.centerLocationsTable;
    }

    @JsonIgnore
    public void setLocationsTableRaw(String locationsTable) {
        this.locationsTable = locationsTable;
        if (this.centerLocationsTable == null) {
            this.centerLocationsTable = locationsTable;
        }
    }

    // --- Operational Cost Note ---

    @JsonProperty("operationalCostNote")
    public String getOperationalCostNote() {
        return this.operationalCostNote != null ? this.operationalCostNote : this.operationalArrangements;
    }

    @JsonProperty("operationalCostNote")
    @JsonAlias({"operationalCostNote", "operational_cost_note"})
    public void setOperationalCostNote(String operationalCostNote) {
        this.operationalCostNote = operationalCostNote;
        if (this.operationalArrangements == null) {
            this.operationalArrangements = operationalCostNote;
        }
    }

    @JsonIgnore
    public String getOperationalCostNoteRaw() {
        return this.operationalCostNote;
    }

    @JsonIgnore
    public void setOperationalCostNoteRaw(String operationalCostNote) {
        this.operationalCostNote = operationalCostNote;
        if (this.operationalArrangements == null) {
            this.operationalArrangements = operationalCostNote;
        }
    }

    // --- Custom Dynamic Sections ---

    @JsonProperty("customSections")
    public Object getCustomSections() {
        if (this.customSections == null) return null;
        String trimmed = this.customSections.trim();
        if (trimmed.startsWith("[") && trimmed.endsWith("]")) {
            try {
                return OBJECT_MAPPER.readTree(trimmed);
            } catch (Exception ignored) {}
        }
        return this.customSections;
    }

    @JsonProperty("customSections")
    @JsonAlias({"customSections", "custom_sections"})
    public void setCustomSections(JsonNode node) {
        if (node == null || node.isNull()) {
            this.customSections = null;
        } else if (node.isTextual()) {
            this.customSections = node.asText();
        } else {
            this.customSections = node.toString();
        }
    }

    @JsonIgnore
    public String getCustomSectionsRaw() {
        return this.customSections;
    }

    @JsonIgnore
    public void setCustomSectionsRaw(String customSections) {
        this.customSections = customSections;
    }
}
