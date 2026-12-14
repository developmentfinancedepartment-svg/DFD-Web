package com.logic.springjwt.models;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.logic.springjwt.utils.LanguageUtils;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "home_stats")
public class HomeStats {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String refinanceBeneficiaries = "25,400+";

    @Column(name = "refinance_beneficiaries_si")
    private String refinanceBeneficiariesSi;

    @Column(name = "refinance_beneficiaries_ta")
    private String refinanceBeneficiariesTa;

    @Column(nullable = false)
    private String interestSubsidies = "18,250+";

    @Column(name = "interest_subsidies_si")
    private String interestSubsidiesSi;

    @Column(name = "interest_subsidies_ta")
    private String interestSubsidiesTa;

    @Column(nullable = false)
    private String partnerBanks = "14+";

    @Column(name = "partner_banks_si")
    private String partnerBanksSi;

    @Column(name = "partner_banks_ta")
    private String partnerBanksTa;

    @Column(nullable = false)
    private String activeLoanSchemes = "8+";

    @Column(name = "active_loan_schemes_si")
    private String activeLoanSchemesSi;

    @Column(name = "active_loan_schemes_ta")
    private String activeLoanSchemesTa;

    @Column(nullable = false)
    private String totalFundsDisbursed = "Rs. 4,850M+";

    @Column(name = "total_funds_disbursed_si")
    private String totalFundsDisbursedSi;

    @Column(name = "total_funds_disbursed_ta")
    private String totalFundsDisbursedTa;

    // Localized section title & metric labels (nullable so existing rows are preserved)
    @Column(name = "section_title")
    private String sectionTitle;

    @Column(name = "section_title_si")
    private String sectionTitleSi;

    @Column(name = "section_title_ta")
    private String sectionTitleTa;

    @Column(name = "refinance_beneficiaries_label")
    private String refinanceBeneficiariesLabel;

    @Column(name = "refinance_beneficiaries_label_si")
    private String refinanceBeneficiariesLabelSi;

    @Column(name = "refinance_beneficiaries_label_ta")
    private String refinanceBeneficiariesLabelTa;

    @Column(name = "interest_subsidies_label")
    private String interestSubsidiesLabel;

    @Column(name = "interest_subsidies_label_si")
    private String interestSubsidiesLabelSi;

    @Column(name = "interest_subsidies_label_ta")
    private String interestSubsidiesLabelTa;

    @Column(name = "partner_banks_label")
    private String partnerBanksLabel;

    @Column(name = "partner_banks_label_si")
    private String partnerBanksLabelSi;

    @Column(name = "partner_banks_label_ta")
    private String partnerBanksLabelTa;

    @Column(name = "active_loan_schemes_label")
    private String activeLoanSchemesLabel;

    @Column(name = "active_loan_schemes_label_si")
    private String activeLoanSchemesLabelSi;

    @Column(name = "active_loan_schemes_label_ta")
    private String activeLoanSchemesLabelTa;

    @Column(name = "total_funds_disbursed_label")
    private String totalFundsDisbursedLabel;

    @Column(name = "total_funds_disbursed_label_si")
    private String totalFundsDisbursedLabelSi;

    @Column(name = "total_funds_disbursed_label_ta")
    private String totalFundsDisbursedLabelTa;

    private LocalDateTime updatedAt;

    @Transient
    private String activeLang;

    public HomeStats() {
    }

    public HomeStats(String refinanceBeneficiaries, String interestSubsidies, String partnerBanks, String activeLoanSchemes, String totalFundsDisbursed) {
        this.refinanceBeneficiaries = refinanceBeneficiaries;
        this.interestSubsidies = interestSubsidies;
        this.partnerBanks = partnerBanks;
        this.activeLoanSchemes = activeLoanSchemes;
        this.totalFundsDisbursed = totalFundsDisbursed;
        this.updatedAt = LocalDateTime.now();
    }

    public HomeStats applyLanguage(String lang) {
        this.activeLang = LanguageUtils.effectiveLanguage(lang);
        return this;
    }

    @JsonProperty("lang")
    public String getLang() {
        return LanguageUtils.effectiveLanguage(this.activeLang);
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getRefinanceBeneficiaries() {
        return LanguageUtils.pickLocalized(this.activeLang, this.refinanceBeneficiaries, this.refinanceBeneficiariesSi, this.refinanceBeneficiariesTa);
    }

    public void setRefinanceBeneficiaries(String refinanceBeneficiaries) {
        this.refinanceBeneficiaries = refinanceBeneficiaries;
    }

    @JsonIgnore
    public String getRefinanceBeneficiariesRaw() {
        return this.refinanceBeneficiaries;
    }

    @JsonProperty("refinanceBeneficiariesEn")
    public String getRefinanceBeneficiariesEn() {
        return this.refinanceBeneficiaries;
    }

    public String getRefinanceBeneficiariesSi() {
        return refinanceBeneficiariesSi;
    }

    public void setRefinanceBeneficiariesSi(String refinanceBeneficiariesSi) {
        this.refinanceBeneficiariesSi = refinanceBeneficiariesSi;
    }

    public String getRefinanceBeneficiariesTa() {
        return refinanceBeneficiariesTa;
    }

    public void setRefinanceBeneficiariesTa(String refinanceBeneficiariesTa) {
        this.refinanceBeneficiariesTa = refinanceBeneficiariesTa;
    }

    public String getInterestSubsidies() {
        return LanguageUtils.pickLocalized(this.activeLang, this.interestSubsidies, this.interestSubsidiesSi, this.interestSubsidiesTa);
    }

    public void setInterestSubsidies(String interestSubsidies) {
        this.interestSubsidies = interestSubsidies;
    }

    @JsonIgnore
    public String getInterestSubsidiesRaw() {
        return this.interestSubsidies;
    }

    @JsonProperty("interestSubsidiesEn")
    public String getInterestSubsidiesEn() {
        return this.interestSubsidies;
    }

    public String getInterestSubsidiesSi() {
        return interestSubsidiesSi;
    }

    public void setInterestSubsidiesSi(String interestSubsidiesSi) {
        this.interestSubsidiesSi = interestSubsidiesSi;
    }

    public String getInterestSubsidiesTa() {
        return interestSubsidiesTa;
    }

    public void setInterestSubsidiesTa(String interestSubsidiesTa) {
        this.interestSubsidiesTa = interestSubsidiesTa;
    }

    public String getPartnerBanks() {
        return LanguageUtils.pickLocalized(this.activeLang, this.partnerBanks, this.partnerBanksSi, this.partnerBanksTa);
    }

    public void setPartnerBanks(String partnerBanks) {
        this.partnerBanks = partnerBanks;
    }

    @JsonIgnore
    public String getPartnerBanksRaw() {
        return this.partnerBanks;
    }

    @JsonProperty("partnerBanksEn")
    public String getPartnerBanksEn() {
        return this.partnerBanks;
    }

    public String getPartnerBanksSi() {
        return partnerBanksSi;
    }

    public void setPartnerBanksSi(String partnerBanksSi) {
        this.partnerBanksSi = partnerBanksSi;
    }

    public String getPartnerBanksTa() {
        return partnerBanksTa;
    }

    public void setPartnerBanksTa(String partnerBanksTa) {
        this.partnerBanksTa = partnerBanksTa;
    }

    public String getActiveLoanSchemes() {
        return LanguageUtils.pickLocalized(this.activeLang, this.activeLoanSchemes, this.activeLoanSchemesSi, this.activeLoanSchemesTa);
    }

    public void setActiveLoanSchemes(String activeLoanSchemes) {
        this.activeLoanSchemes = activeLoanSchemes;
    }

    @JsonIgnore
    public String getActiveLoanSchemesRaw() {
        return this.activeLoanSchemes;
    }

    @JsonProperty("activeLoanSchemesEn")
    public String getActiveLoanSchemesEn() {
        return this.activeLoanSchemes;
    }

    public String getActiveLoanSchemesSi() {
        return activeLoanSchemesSi;
    }

    public void setActiveLoanSchemesSi(String activeLoanSchemesSi) {
        this.activeLoanSchemesSi = activeLoanSchemesSi;
    }

    public String getActiveLoanSchemesTa() {
        return activeLoanSchemesTa;
    }

    public void setActiveLoanSchemesTa(String activeLoanSchemesTa) {
        this.activeLoanSchemesTa = activeLoanSchemesTa;
    }

    @JsonProperty("totalFundsDisbursed")
    public String getTotalFundsDisbursed() {
        return LanguageUtils.pickLocalized(this.activeLang, this.totalFundsDisbursed, this.totalFundsDisbursedSi, this.totalFundsDisbursedTa);
    }

    @JsonProperty("totalFundsDisbursed")
    public void setTotalFundsDisbursed(String totalFundsDisbursed) {
        if (totalFundsDisbursed != null && !totalFundsDisbursed.trim().isEmpty()) {
            this.totalFundsDisbursed = totalFundsDisbursed.trim();
        }
    }

    @JsonIgnore
    public String getTotalFundsDisbursedRaw() {
        return this.totalFundsDisbursed;
    }

    @JsonProperty("totalFundsDisbursedEn")
    public String getTotalFundsDisbursedEn() {
        return this.totalFundsDisbursed;
    }

    @JsonProperty("totalFundDisbursed")
    public String getTotalFundDisbursed() {
        return getTotalFundsDisbursed();
    }

    @JsonProperty("totalFundDisbursed")
    public void setTotalFundDisbursed(String totalFundDisbursed) {
        if (totalFundDisbursed != null && !totalFundDisbursed.trim().isEmpty()) {
            this.totalFundsDisbursed = totalFundDisbursed.trim();
        }
    }

    public String getTotalFundsDisbursedSi() {
        return totalFundsDisbursedSi;
    }

    public void setTotalFundsDisbursedSi(String totalFundsDisbursedSi) {
        this.totalFundsDisbursedSi = totalFundsDisbursedSi;
    }

    @JsonProperty("totalFundDisbursedSi")
    public String getTotalFundDisbursedSi() {
        return totalFundsDisbursedSi;
    }

    @JsonProperty("totalFundDisbursedSi")
    public void setTotalFundDisbursedSi(String totalFundDisbursedSi) {
        if (this.totalFundsDisbursedSi == null || this.totalFundsDisbursedSi.isEmpty()) {
            this.totalFundsDisbursedSi = totalFundDisbursedSi;
        }
    }

    public String getTotalFundsDisbursedTa() {
        return totalFundsDisbursedTa;
    }

    public void setTotalFundsDisbursedTa(String totalFundsDisbursedTa) {
        this.totalFundsDisbursedTa = totalFundsDisbursedTa;
    }

    @JsonProperty("totalFundDisbursedTa")
    public String getTotalFundDisbursedTa() {
        return totalFundsDisbursedTa;
    }

    @JsonProperty("totalFundDisbursedTa")
    public void setTotalFundDisbursedTa(String totalFundDisbursedTa) {
        if (this.totalFundsDisbursedTa == null || this.totalFundsDisbursedTa.isEmpty()) {
            this.totalFundsDisbursedTa = totalFundDisbursedTa;
        }
    }

    // --- Localized Section Title ---

    public String getSectionTitle() {
        String baseEn = LanguageUtils.hasText(this.sectionTitle) ? this.sectionTitle : "Key Impact Metrics";
        return LanguageUtils.pickLocalized(this.activeLang, baseEn, this.sectionTitleSi, this.sectionTitleTa);
    }

    public void setSectionTitle(String sectionTitle) {
        this.sectionTitle = sectionTitle;
    }

    @JsonIgnore
    public String getSectionTitleRaw() {
        return this.sectionTitle;
    }

    @JsonProperty("sectionTitleEn")
    public String getSectionTitleEn() {
        return LanguageUtils.hasText(this.sectionTitle) ? this.sectionTitle : "Key Impact Metrics";
    }

    @JsonProperty("sectionTitleEn")
    public void setSectionTitleEn(String sectionTitleEn) {
        if (this.sectionTitle == null || this.sectionTitle.isEmpty()) {
            this.sectionTitle = sectionTitleEn;
        }
    }

    public String getSectionTitleSi() {
        return sectionTitleSi;
    }

    public void setSectionTitleSi(String sectionTitleSi) {
        this.sectionTitleSi = sectionTitleSi;
    }

    public String getSectionTitleTa() {
        return sectionTitleTa;
    }

    public void setSectionTitleTa(String sectionTitleTa) {
        this.sectionTitleTa = sectionTitleTa;
    }

    // --- Localized Metric Labels ---

    public String getRefinanceBeneficiariesLabel() {
        String baseEn = LanguageUtils.hasText(this.refinanceBeneficiariesLabel) ? this.refinanceBeneficiariesLabel : "Refinance Beneficiaries";
        return LanguageUtils.pickLocalized(this.activeLang, baseEn, this.refinanceBeneficiariesLabelSi, this.refinanceBeneficiariesLabelTa);
    }

    public void setRefinanceBeneficiariesLabel(String refinanceBeneficiariesLabel) {
        this.refinanceBeneficiariesLabel = refinanceBeneficiariesLabel;
    }

    @JsonIgnore
    public String getRefinanceBeneficiariesLabelRaw() {
        return this.refinanceBeneficiariesLabel;
    }

    @JsonProperty("refinanceBeneficiariesLabelEn")
    public String getRefinanceBeneficiariesLabelEn() {
        return LanguageUtils.hasText(this.refinanceBeneficiariesLabel) ? this.refinanceBeneficiariesLabel : "Refinance Beneficiaries";
    }

    @JsonProperty("refinanceBeneficiariesLabelEn")
    public void setRefinanceBeneficiariesLabelEn(String labelEn) {
        if (this.refinanceBeneficiariesLabel == null || this.refinanceBeneficiariesLabel.isEmpty()) {
            this.refinanceBeneficiariesLabel = labelEn;
        }
    }

    public String getRefinanceBeneficiariesLabelSi() {
        return refinanceBeneficiariesLabelSi;
    }

    public void setRefinanceBeneficiariesLabelSi(String refinanceBeneficiariesLabelSi) {
        this.refinanceBeneficiariesLabelSi = refinanceBeneficiariesLabelSi;
    }

    public String getRefinanceBeneficiariesLabelTa() {
        return refinanceBeneficiariesLabelTa;
    }

    public void setRefinanceBeneficiariesLabelTa(String refinanceBeneficiariesLabelTa) {
        this.refinanceBeneficiariesLabelTa = refinanceBeneficiariesLabelTa;
    }

    public String getInterestSubsidiesLabel() {
        String baseEn = LanguageUtils.hasText(this.interestSubsidiesLabel) ? this.interestSubsidiesLabel : "Interest Subsidies";
        return LanguageUtils.pickLocalized(this.activeLang, baseEn, this.interestSubsidiesLabelSi, this.interestSubsidiesLabelTa);
    }

    public void setInterestSubsidiesLabel(String interestSubsidiesLabel) {
        this.interestSubsidiesLabel = interestSubsidiesLabel;
    }

    @JsonIgnore
    public String getInterestSubsidiesLabelRaw() {
        return this.interestSubsidiesLabel;
    }

    @JsonProperty("interestSubsidiesLabelEn")
    public String getInterestSubsidiesLabelEn() {
        return LanguageUtils.hasText(this.interestSubsidiesLabel) ? this.interestSubsidiesLabel : "Interest Subsidies";
    }

    @JsonProperty("interestSubsidiesLabelEn")
    public void setInterestSubsidiesLabelEn(String labelEn) {
        if (this.interestSubsidiesLabel == null || this.interestSubsidiesLabel.isEmpty()) {
            this.interestSubsidiesLabel = labelEn;
        }
    }

    public String getInterestSubsidiesLabelSi() {
        return interestSubsidiesLabelSi;
    }

    public void setInterestSubsidiesLabelSi(String interestSubsidiesLabelSi) {
        this.interestSubsidiesLabelSi = interestSubsidiesLabelSi;
    }

    public String getInterestSubsidiesLabelTa() {
        return interestSubsidiesLabelTa;
    }

    public void setInterestSubsidiesLabelTa(String interestSubsidiesLabelTa) {
        this.interestSubsidiesLabelTa = interestSubsidiesLabelTa;
    }

    public String getPartnerBanksLabel() {
        String baseEn = LanguageUtils.hasText(this.partnerBanksLabel) ? this.partnerBanksLabel : "Partner Banks";
        return LanguageUtils.pickLocalized(this.activeLang, baseEn, this.partnerBanksLabelSi, this.partnerBanksLabelTa);
    }

    public void setPartnerBanksLabel(String partnerBanksLabel) {
        this.partnerBanksLabel = partnerBanksLabel;
    }

    @JsonIgnore
    public String getPartnerBanksLabelRaw() {
        return this.partnerBanksLabel;
    }

    @JsonProperty("partnerBanksLabelEn")
    public String getPartnerBanksLabelEn() {
        return LanguageUtils.hasText(this.partnerBanksLabel) ? this.partnerBanksLabel : "Partner Banks";
    }

    @JsonProperty("partnerBanksLabelEn")
    public void setPartnerBanksLabelEn(String labelEn) {
        if (this.partnerBanksLabel == null || this.partnerBanksLabel.isEmpty()) {
            this.partnerBanksLabel = labelEn;
        }
    }

    public String getPartnerBanksLabelSi() {
        return partnerBanksLabelSi;
    }

    public void setPartnerBanksLabelSi(String partnerBanksLabelSi) {
        this.partnerBanksLabelSi = partnerBanksLabelSi;
    }

    public String getPartnerBanksLabelTa() {
        return partnerBanksLabelTa;
    }

    public void setPartnerBanksLabelTa(String partnerBanksLabelTa) {
        this.partnerBanksLabelTa = partnerBanksLabelTa;
    }

    public String getActiveLoanSchemesLabel() {
        String baseEn = LanguageUtils.hasText(this.activeLoanSchemesLabel) ? this.activeLoanSchemesLabel : "Active Loan Schemes";
        return LanguageUtils.pickLocalized(this.activeLang, baseEn, this.activeLoanSchemesLabelSi, this.activeLoanSchemesLabelTa);
    }

    public void setActiveLoanSchemesLabel(String activeLoanSchemesLabel) {
        this.activeLoanSchemesLabel = activeLoanSchemesLabel;
    }

    @JsonIgnore
    public String getActiveLoanSchemesLabelRaw() {
        return this.activeLoanSchemesLabel;
    }

    @JsonProperty("activeLoanSchemesLabelEn")
    public String getActiveLoanSchemesLabelEn() {
        return LanguageUtils.hasText(this.activeLoanSchemesLabel) ? this.activeLoanSchemesLabel : "Active Loan Schemes";
    }

    @JsonProperty("activeLoanSchemesLabelEn")
    public void setActiveLoanSchemesLabelEn(String labelEn) {
        if (this.activeLoanSchemesLabel == null || this.activeLoanSchemesLabel.isEmpty()) {
            this.activeLoanSchemesLabel = labelEn;
        }
    }

    public String getActiveLoanSchemesLabelSi() {
        return activeLoanSchemesLabelSi;
    }

    public void setActiveLoanSchemesLabelSi(String activeLoanSchemesLabelSi) {
        this.activeLoanSchemesLabelSi = activeLoanSchemesLabelSi;
    }

    public String getActiveLoanSchemesLabelTa() {
        return activeLoanSchemesLabelTa;
    }

    public void setActiveLoanSchemesLabelTa(String activeLoanSchemesLabelTa) {
        this.activeLoanSchemesLabelTa = activeLoanSchemesLabelTa;
    }

    public String getTotalFundsDisbursedLabel() {
        String baseEn = LanguageUtils.hasText(this.totalFundsDisbursedLabel) ? this.totalFundsDisbursedLabel : "Total Funds Disbursed";
        return LanguageUtils.pickLocalized(this.activeLang, baseEn, this.totalFundsDisbursedLabelSi, this.totalFundsDisbursedLabelTa);
    }

    public void setTotalFundsDisbursedLabel(String totalFundsDisbursedLabel) {
        this.totalFundsDisbursedLabel = totalFundsDisbursedLabel;
    }

    @JsonIgnore
    public String getTotalFundsDisbursedLabelRaw() {
        return this.totalFundsDisbursedLabel;
    }

    @JsonProperty("totalFundsDisbursedLabelEn")
    public String getTotalFundsDisbursedLabelEn() {
        return LanguageUtils.hasText(this.totalFundsDisbursedLabel) ? this.totalFundsDisbursedLabel : "Total Funds Disbursed";
    }

    @JsonProperty("totalFundsDisbursedLabelEn")
    public void setTotalFundsDisbursedLabelEn(String labelEn) {
        if (this.totalFundsDisbursedLabel == null || this.totalFundsDisbursedLabel.isEmpty()) {
            this.totalFundsDisbursedLabel = labelEn;
        }
    }

    public String getTotalFundsDisbursedLabelSi() {
        return totalFundsDisbursedLabelSi;
    }

    public void setTotalFundsDisbursedLabelSi(String totalFundsDisbursedLabelSi) {
        this.totalFundsDisbursedLabelSi = totalFundsDisbursedLabelSi;
    }

    public String getTotalFundsDisbursedLabelTa() {
        return totalFundsDisbursedLabelTa;
    }

    public void setTotalFundsDisbursedLabelTa(String totalFundsDisbursedLabelTa) {
        this.totalFundsDisbursedLabelTa = totalFundsDisbursedLabelTa;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}
