package com.logic.springjwt.controllers;

import com.logic.springjwt.models.SecurityModel.AuditLog;
import com.logic.springjwt.security.services.AuditLogService;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping({"/api/admin/audit-logs", "/api/v1/admin/audit-logs"})
@PreAuthorize("hasAnyRole('ADMIN', 'SUPERADMIN')")
public class AuditLogController {

    private final AuditLogService auditLogService;

    public AuditLogController(AuditLogService auditLogService) {
        this.auditLogService = auditLogService;
    }

    @GetMapping
    public ResponseEntity<Map<String, Object>> getAuditLogs(
            @RequestParam(value = "status", required = false) String status,
            @RequestParam(value = "search", required = false) String search,
            @RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "size", defaultValue = "15") int size
    ) {
        Page<AuditLog> logPage = auditLogService.getLogs(status, search, page, size);
        Map<String, Object> stats = auditLogService.getStats();

        Map<String, Object> response = new HashMap<>();
        response.put("logs", logPage.getContent());
        response.put("content", logPage.getContent());
        response.put("currentPage", logPage.getNumber());
        response.put("totalItems", logPage.getTotalElements());
        response.put("totalElements", logPage.getTotalElements());
        response.put("totalPages", logPage.getTotalPages());
        response.put("stats", stats);

        return ResponseEntity.ok(response);
    }

    @GetMapping("/stats")
    public ResponseEntity<Map<String, Object>> getAuditStats() {
        return ResponseEntity.ok(auditLogService.getStats());
    }

    @GetMapping("/export")
    public ResponseEntity<byte[]> exportAuditLogsCsv(
            @RequestParam(value = "status", required = false) String status,
            @RequestParam(value = "search", required = false) String search
    ) {
        // Fetch up to 1000 records for CSV export
        Page<AuditLog> logPage = auditLogService.getLogs(status, search, 0, 1000);
        List<AuditLog> logs = logPage.getContent();

        StringBuilder csv = new StringBuilder();
        csv.append("Timestamp,Username,Action,EntityType,Status,IP Address,User Agent,Details\n");

        for (AuditLog log : logs) {
            csv.append(escapeCsv(log.getTimestamp())).append(",");
            csv.append(escapeCsv(log.getUsername())).append(",");
            csv.append(escapeCsv(log.getAction())).append(",");
            csv.append(escapeCsv(log.getEntityType())).append(",");
            csv.append(escapeCsv(log.getStatus())).append(",");
            csv.append(escapeCsv(log.getIpAddress())).append(",");
            csv.append(escapeCsv(log.getUserAgent())).append(",");
            csv.append(escapeCsv(log.getDetails())).append("\n");
        }

        byte[] output = csv.toString().getBytes(StandardCharsets.UTF_8);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"audit_logs_" + System.currentTimeMillis() + ".csv\"")
                .contentType(MediaType.parseMediaType("text/csv; charset=UTF-8"))
                .body(output);
    }

    private String escapeCsv(String value) {
        if (value == null) return "\"\"";
        return "\"" + value.replace("\"", "\"\"") + "\"";
    }
}
