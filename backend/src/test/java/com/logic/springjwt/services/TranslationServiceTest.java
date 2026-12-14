package com.logic.springjwt.services;

import com.logic.springjwt.DTO.TranslationResponse;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.IOException;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TranslationServiceTest {

    @Mock
    private HttpClient mockHttpClient;

    @Test
    void testOfficialGlossaryReturnsExactSriLankanGovernmentTerminology() {
        TranslationService service = new TranslationService(mockHttpClient);
        TranslationResponse resp = service.translate("Department of Development Finance", "en", List.of("si", "ta"));

        assertTrue(resp.isSuccess());
        assertFalse(resp.isPartial());
        assertEquals("glossary", resp.getProvider());
        assertEquals("සංවර්ධන මූල්‍ය දෙපාර්තමේන්තුව", resp.getSi());
        assertEquals("அபிவிருத்தி நிதித் திணைக்களம்", resp.getTa());
    }

    @Test
    @SuppressWarnings("unchecked")
    void testGoogleTranslateGtxReturnsRealSinhalaAndTamilUnicode() throws Exception {
        HttpResponse<String> siHttpResp = mock(HttpResponse.class);
        when(siHttpResp.statusCode()).thenReturn(200);
        when(siHttpResp.body()).thenReturn("[[[\"නව ණය යෝජනා ක්‍රමය\",\"New Loan Scheme\",null,null,10]],null,\"en\"]");

        HttpResponse<String> taHttpResp = mock(HttpResponse.class);
        when(taHttpResp.statusCode()).thenReturn(200);
        when(taHttpResp.body()).thenReturn("[[[\"புதிய கடன் திட்டம்\",\"New Loan Scheme\",null,null,10]],null,\"en\"]");

        when(mockHttpClient.send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class)))
                .thenReturn(siHttpResp)
                .thenReturn(taHttpResp);

        TranslationService service = new TranslationService(mockHttpClient);
        TranslationResponse resp = service.translate("New Loan Scheme", "en", List.of("si", "ta"));

        assertTrue(resp.isSuccess());
        assertFalse(resp.isPartial());
        assertTrue(resp.getFailedTargets().isEmpty());
        assertEquals("google-translate", resp.getProvider());
        assertEquals("නව ණය යෝජනා ක්‍රමය", resp.getSi());
        assertEquals("புதிய கடன் திட்டம்", resp.getTa());
    }

    @Test
    @SuppressWarnings("unchecked")
    void testFailedProvidersDoNotCopyOriginalEnglishText() throws Exception {
        when(mockHttpClient.send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class)))
                .thenThrow(new IOException("Network unreachable"));

        TranslationService service = new TranslationService(mockHttpClient);
        TranslationResponse resp = service.translate("Special Agricultural Modernization Initiative", "en", List.of("si", "ta"));

        assertFalse(resp.isSuccess());
        assertTrue(resp.isPartial());
        assertEquals("failed", resp.getProvider());
        assertNull(resp.getSi());
        assertNull(resp.getTa());
        assertEquals(List.of("si", "ta"), resp.getFailedTargets());
        assertFalse(resp.getWarnings().isEmpty());
    }

    @Test
    void testMetricExpressionFallbackWorksOffline() {
        TranslationService service = new TranslationService(mockHttpClient);
        assertEquals("උපරිම රු. 25 මිලියන", service.translateMetricExpression("Up to Rs. 25M", "si"));
        assertEquals("அதிகபட்சம் ரூ. 25 மில்லியன்", service.translateMetricExpression("Up to Rs. 25M", "ta"));
        assertNull(service.translateMetricExpression("Concessionary enterprise credit", "si"));
    }

    @Test
    void testIsValidTranslationRejectsUntranslatedEnglishEcho() {
        TranslationService service = new TranslationService(mockHttpClient);
        assertFalse(service.isValidTranslation("New Loan Scheme", "New Loan Scheme", "si"));
        assertFalse(service.isValidTranslation("New Loan Scheme", "MYMEMORY WARNING: YOU USED ALL AVAILABLE FREE TRANSLATIONS", "ta"));
        assertTrue(service.isValidTranslation("New Loan Scheme", "නව ණය යෝජනා ක්‍රමය", "si"));
        assertTrue(service.isValidTranslation("New Loan Scheme", "புதிய கடன் திட்டம்", "ta"));
        assertTrue(service.isValidTranslation("25,400+", "25,400+", "si"));
    }
}
