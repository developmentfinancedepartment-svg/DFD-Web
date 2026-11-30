package com.logic.springjwt.controllers;

import com.logic.springjwt.models.SecurityModel.AuditLog;
import com.logic.springjwt.security.services.AuditLogService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuditLogControllerTest {

    @Mock
    private AuditLogService auditLogService;

    @InjectMocks
    private AuditLogController auditLogController;

    private AuditLog sampleLog;

    @BeforeEach
    void setUp() {
        sampleLog = new AuditLog(
                "2026-11-30 17:00:00",
                "admin",
                "LOGIN_SUCCESS",
                "AUTH",
                "User authenticated successfully",
                "127.0.0.1",
                "Mozilla/5.0",
                "SUCCESS"
        );
    }

    @Test
    void testGetAuditLogsReturnsPagedResult() {
        Page<AuditLog> page = new PageImpl<>(List.of(sampleLog));
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalEvents", 1L);
        stats.put("successfulLogins", 1L);

        when(auditLogService.getLogs(isNull(), isNull(), eq(0), eq(15))).thenReturn(page);
        when(auditLogService.getStats()).thenReturn(stats);

        ResponseEntity<Map<String, Object>> response = auditLogController.getAuditLogs(null, null, 0, 15);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertTrue(response.getBody().containsKey("logs"));
        assertTrue(response.getBody().containsKey("stats"));
        assertTrue(response.getBody().containsKey("totalItems"));

        @SuppressWarnings("unchecked")
        List<AuditLog> logs = (List<AuditLog>) response.getBody().get("logs");
        assertEquals(1, logs.size());
        assertEquals("LOGIN_SUCCESS", logs.get(0).getAction());
    }

    @Test
    void testGetStatsReturnsMetrics() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalEvents", 10L);
        stats.put("successfulLogins", 8L);
        stats.put("failedLogins", 2L);

        when(auditLogService.getStats()).thenReturn(stats);

        ResponseEntity<Map<String, Object>> response = auditLogController.getAuditStats();

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(10L, response.getBody().get("totalEvents"));
    }

    @Test
    void testExportCsvReturnsCsvData() {
        Page<AuditLog> page = new PageImpl<>(List.of(sampleLog));
        when(auditLogService.getLogs(isNull(), isNull(), eq(0), eq(1000))).thenReturn(page);

        ResponseEntity<byte[]> response = auditLogController.exportAuditLogsCsv(null, null);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        String csvContent = new String(response.getBody());
        assertTrue(csvContent.contains("Timestamp,Username,Action,EntityType,Status,IP Address,User Agent,Details"));
        assertTrue(csvContent.contains("LOGIN_SUCCESS"));
        assertTrue(csvContent.contains("admin"));
    }
}
