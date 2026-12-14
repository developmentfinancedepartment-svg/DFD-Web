package com.logic.springjwt.controllers;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.logic.springjwt.DTO.TranslationRequest;
import com.logic.springjwt.DTO.TranslationResponse;
import com.logic.springjwt.models.*;
import com.logic.springjwt.services.HomeStatsService;
import com.logic.springjwt.services.SiteSettingsService;
import com.logic.springjwt.services.TranslationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TrilingualSupportTest {

    private ObjectMapper objectMapper;

    @Mock
    private SiteSettingsService siteSettingsService;

    @Mock
    private HomeStatsService homeStatsService;

    @Mock
    private TranslationService translationService;

    @BeforeEach
    void setUp() {
        objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());
    }

    @Test
    void testPublicationSerializationReturnsLocalizedAndRawFields() throws Exception {
        Publication pub = new Publication();
        pub.setTitle("Annual Performance Report 2025");
        pub.setTitleSi("2025 වාර්ෂික කාර්ය සාධන වාර්තාව");
        pub.setTitleTa("2025 வருடாந்த செயலாற்றுகை அறிக்கை");
        pub.setDescription("English description");
        pub.setDescriptionSi("සිංහල විස්තරය");
        pub.setPdfEnglishUrl("/uploads/Publications/en.pdf");
        pub.setPdfSinhalaUrl("/uploads/Publications/si.pdf");

        pub.applyLanguage("si");
        JsonNode siJson = objectMapper.readTree(objectMapper.writeValueAsString(pub));
        assertEquals("si", siJson.get("lang").asText());
        assertEquals("2025 වාර්ෂික කාර්ය සාධන වාර්තාව", siJson.get("title").asText());
        assertEquals("Annual Performance Report 2025", siJson.get("titleEn").asText());
        assertEquals("2025 වාර්ෂික කාර්ය සාධන වාර්තාව", siJson.get("titleSi").asText());
        assertEquals("2025 வருடாந்த செயலாற்றுகை அறிக்கை", siJson.get("titleTa").asText());
        assertEquals("සිංහල විස්තරය", siJson.get("description").asText());
        assertEquals("/uploads/Publications/si.pdf", siJson.get("localizedPdfUrl").asText());

        // Tamil description is null -> falls back to English
        pub.applyLanguage("ta");
        JsonNode taJson = objectMapper.readTree(objectMapper.writeValueAsString(pub));
        assertEquals("2025 வருடாந்த செயலாற்றுகை அறிக்கை", taJson.get("title").asText());
        assertEquals("English description", taJson.get("description").asText());
        assertEquals("English description", taJson.get("descriptionEn").asText());
    }

    @Test
    void testSchemeAndTeamMemberLocalizationFallback() throws Exception {
        Scheme scheme = new Scheme();
        scheme.setTitle("Re-MSME Loan");
        scheme.setTitleSi("Re-MSME ණය යෝජනා ක්‍රමය");
        scheme.setCategory("MSME");
        scheme.setCategoryTa("சிறு மற்றும் நடுத்தர தொழில்");
        scheme.setDescription("English desc");
        scheme.setTerms("Standard terms");
        scheme.setTermsSi("සම්මත කොන්දේසි");

        scheme.applyLanguage("si");
        JsonNode json = objectMapper.readTree(objectMapper.writeValueAsString(scheme));
        assertEquals("Re-MSME ණය යෝජනා ක්‍රමය", json.get("title").asText());
        assertEquals("Re-MSME Loan", json.get("titleEn").asText());
        assertEquals("MSME", json.get("category").asText()); // fallback to en
        assertEquals("සම්මත කොන්දේසි", json.get("terms").asText());
        assertEquals("Standard terms", json.get("termsEn").asText());

        TeamMember member = new TeamMember();
        member.setName("Dr. Perera");
        member.setNameSi("ආචාර්ය පෙරේරා");
        member.setDesignation("Director General");
        member.setDivision("Executive Directorate");
        member.setResponsibilitySubject("Overall Policy Direction");
        member.setResponsibilitySubjectTa("ஒட்டுமொத்த கொள்கை வழிகாட்டல்");

        member.applyLanguage("ta");
        assertEquals("Dr. Perera", member.getName()); // fallback to en
        assertEquals("ஒட்டுமொத்த கொள்கை வழிகாட்டல்", member.getResponsibilitySubject());
        assertEquals("Overall Policy Direction", member.getResponsibilitySubjectEn());
    }

    @Test
    void testSiteSettingsControllerResolvesAcceptLanguage() {
        SiteSettings settings = new SiteSettings();
        settings.setSiteTitle("Department of Development Finance");
        settings.setSiteTitleSi("සංවර්ධන මූල්‍ය දෙපාර්තමේන්තුව");
        settings.setSiteTitleTa("அபிவிருத்தி நிதித் திணைக்களம்");

        HomeStats stats = new HomeStats();
        stats.setSectionTitleSi("ප්‍රධාන ප්‍රතිඵල දර්ශක");
        settings.setHomepageMetrics(stats);

        when(siteSettingsService.getSiteSettings()).thenReturn(settings);

        SiteSettingsController controller = new SiteSettingsController(siteSettingsService);
        ResponseEntity<SiteSettings> response = controller.getPublicSettings(null, "si-LK,si;q=0.9,en;q=0.8");

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("si", response.getBody().getLang());
        assertEquals("සංවර්ධන මූල්‍ය දෙපාර්තමේන්තුව", response.getBody().getSiteTitle());
        assertEquals("Department of Development Finance", response.getBody().getSiteTitleEn());
        assertEquals("ප්‍රධාන ප්‍රතිඵල දර්ශක", response.getBody().getHomepageMetrics().getSectionTitle());
    }

    @Test
    void testHomeStatsControllerResolvesLangParam() {
        HomeStats stats = new HomeStats();
        stats.setPartnerBanksLabelTa("பங்குதாரர் வங்கிகள்");

        when(homeStatsService.getHomeStats()).thenReturn(stats);

        HomeStatsController controller = new HomeStatsController(homeStatsService);
        ResponseEntity<HomeStats> response = controller.getPublicHomeStats("ta", "en-US");

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("ta", response.getBody().getLang());
        assertEquals("பங்குதாரர் வங்கிகள்", response.getBody().getPartnerBanksLabel());
        assertEquals("Partner Banks", response.getBody().getPartnerBanksLabelEn());
    }

    @Test
    void testTranslationControllerValidationAndSuccess() {
        TranslationController controller = new TranslationController(translationService);

        ResponseEntity<?> emptyRes = controller.translate(new TranslationRequest("   ", List.of("si", "ta")));
        assertEquals(HttpStatus.BAD_REQUEST, emptyRes.getStatusCode());

        TranslationResponse mockResp = new TranslationResponse(
                "en",
                "Workshops",
                Map.of("si", "වැඩමුළු", "ta", "பட்டறைகள்"),
                "google-translate",
                false,
                List.of()
        );
        when(translationService.translate("Workshops", "en", List.of("si", "ta"))).thenReturn(mockResp);

        ResponseEntity<?> okRes = controller.translate(new TranslationRequest("Workshops", "en", List.of("si", "ta")));
        assertEquals(HttpStatus.OK, okRes.getStatusCode());
        TranslationResponse body = (TranslationResponse) okRes.getBody();
        assertNotNull(body);
        assertEquals("වැඩමුළු", body.getSi());
        assertEquals("பட்டறைகள்", body.getTa());
    }
}
