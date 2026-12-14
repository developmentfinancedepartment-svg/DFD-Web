package com.logic.springjwt.services;

import com.logic.springjwt.models.HomeStats;
import com.logic.springjwt.repository.HomeStatsRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class HomeStatsService {

    private static final Logger logger = LoggerFactory.getLogger(HomeStatsService.class);

    private final HomeStatsRepository homeStatsRepository;

    public HomeStatsService(HomeStatsRepository homeStatsRepository) {
        this.homeStatsRepository = homeStatsRepository;
    }

    public HomeStats getHomeStats() {
        return homeStatsRepository.findFirstByOrderByIdAsc().orElseGet(this::initDefaultStats);
    }

    public HomeStats initDefaultStats() {
        HomeStats defaultStats = new HomeStats(
                "25,400+",
                "18,250+",
                "14+",
                "8+",
                "Rs. 4,850M+"
        );
        HomeStats saved = homeStatsRepository.save(defaultStats);
        logger.info("Initialized default HomeStats: ID={}", saved.getId());
        return saved;
    }

    public HomeStats updateHomeStats(HomeStats updated) {
        HomeStats stats = homeStatsRepository.findFirstByOrderByIdAsc().orElseGet(this::initDefaultStats);

        if (updated.getRefinanceBeneficiariesRaw() != null && !updated.getRefinanceBeneficiariesRaw().trim().isEmpty()) {
            stats.setRefinanceBeneficiaries(updated.getRefinanceBeneficiariesRaw().trim());
        }
        if (updated.getRefinanceBeneficiariesSi() != null) {
            stats.setRefinanceBeneficiariesSi(updated.getRefinanceBeneficiariesSi().trim());
        }
        if (updated.getRefinanceBeneficiariesTa() != null) {
            stats.setRefinanceBeneficiariesTa(updated.getRefinanceBeneficiariesTa().trim());
        }

        if (updated.getInterestSubsidiesRaw() != null && !updated.getInterestSubsidiesRaw().trim().isEmpty()) {
            stats.setInterestSubsidies(updated.getInterestSubsidiesRaw().trim());
        }
        if (updated.getInterestSubsidiesSi() != null) {
            stats.setInterestSubsidiesSi(updated.getInterestSubsidiesSi().trim());
        }
        if (updated.getInterestSubsidiesTa() != null) {
            stats.setInterestSubsidiesTa(updated.getInterestSubsidiesTa().trim());
        }

        if (updated.getPartnerBanksRaw() != null && !updated.getPartnerBanksRaw().trim().isEmpty()) {
            stats.setPartnerBanks(updated.getPartnerBanksRaw().trim());
        }
        if (updated.getPartnerBanksSi() != null) {
            stats.setPartnerBanksSi(updated.getPartnerBanksSi().trim());
        }
        if (updated.getPartnerBanksTa() != null) {
            stats.setPartnerBanksTa(updated.getPartnerBanksTa().trim());
        }

        if (updated.getActiveLoanSchemesRaw() != null && !updated.getActiveLoanSchemesRaw().trim().isEmpty()) {
            stats.setActiveLoanSchemes(updated.getActiveLoanSchemesRaw().trim());
        }
        if (updated.getActiveLoanSchemesSi() != null) {
            stats.setActiveLoanSchemesSi(updated.getActiveLoanSchemesSi().trim());
        }
        if (updated.getActiveLoanSchemesTa() != null) {
            stats.setActiveLoanSchemesTa(updated.getActiveLoanSchemesTa().trim());
        }

        String funds = updated.getTotalFundsDisbursedRaw();
        if (funds != null && !funds.trim().isEmpty()) {
            stats.setTotalFundsDisbursed(funds.trim());
        }
        if (updated.getTotalFundsDisbursedSi() != null) {
            stats.setTotalFundsDisbursedSi(updated.getTotalFundsDisbursedSi().trim());
        }
        if (updated.getTotalFundsDisbursedTa() != null) {
            stats.setTotalFundsDisbursedTa(updated.getTotalFundsDisbursedTa().trim());
        }

        // Update optional localized section title and metric labels
        if (updated.getSectionTitleRaw() != null) {
            stats.setSectionTitle(updated.getSectionTitleRaw().trim());
        }
        if (updated.getSectionTitleSi() != null) {
            stats.setSectionTitleSi(updated.getSectionTitleSi().trim());
        }
        if (updated.getSectionTitleTa() != null) {
            stats.setSectionTitleTa(updated.getSectionTitleTa().trim());
        }

        if (updated.getRefinanceBeneficiariesLabelRaw() != null) {
            stats.setRefinanceBeneficiariesLabel(updated.getRefinanceBeneficiariesLabelRaw().trim());
        }
        if (updated.getRefinanceBeneficiariesLabelSi() != null) {
            stats.setRefinanceBeneficiariesLabelSi(updated.getRefinanceBeneficiariesLabelSi().trim());
        }
        if (updated.getRefinanceBeneficiariesLabelTa() != null) {
            stats.setRefinanceBeneficiariesLabelTa(updated.getRefinanceBeneficiariesLabelTa().trim());
        }

        if (updated.getInterestSubsidiesLabelRaw() != null) {
            stats.setInterestSubsidiesLabel(updated.getInterestSubsidiesLabelRaw().trim());
        }
        if (updated.getInterestSubsidiesLabelSi() != null) {
            stats.setInterestSubsidiesLabelSi(updated.getInterestSubsidiesLabelSi().trim());
        }
        if (updated.getInterestSubsidiesLabelTa() != null) {
            stats.setInterestSubsidiesLabelTa(updated.getInterestSubsidiesLabelTa().trim());
        }

        if (updated.getPartnerBanksLabelRaw() != null) {
            stats.setPartnerBanksLabel(updated.getPartnerBanksLabelRaw().trim());
        }
        if (updated.getPartnerBanksLabelSi() != null) {
            stats.setPartnerBanksLabelSi(updated.getPartnerBanksLabelSi().trim());
        }
        if (updated.getPartnerBanksLabelTa() != null) {
            stats.setPartnerBanksLabelTa(updated.getPartnerBanksLabelTa().trim());
        }

        if (updated.getActiveLoanSchemesLabelRaw() != null) {
            stats.setActiveLoanSchemesLabel(updated.getActiveLoanSchemesLabelRaw().trim());
        }
        if (updated.getActiveLoanSchemesLabelSi() != null) {
            stats.setActiveLoanSchemesLabelSi(updated.getActiveLoanSchemesLabelSi().trim());
        }
        if (updated.getActiveLoanSchemesLabelTa() != null) {
            stats.setActiveLoanSchemesLabelTa(updated.getActiveLoanSchemesLabelTa().trim());
        }

        if (updated.getTotalFundsDisbursedLabelRaw() != null) {
            stats.setTotalFundsDisbursedLabel(updated.getTotalFundsDisbursedLabelRaw().trim());
        }
        if (updated.getTotalFundsDisbursedLabelSi() != null) {
            stats.setTotalFundsDisbursedLabelSi(updated.getTotalFundsDisbursedLabelSi().trim());
        }
        if (updated.getTotalFundsDisbursedLabelTa() != null) {
            stats.setTotalFundsDisbursedLabelTa(updated.getTotalFundsDisbursedLabelTa().trim());
        }

        stats.setUpdatedAt(LocalDateTime.now());
        return homeStatsRepository.save(stats);
    }
}
