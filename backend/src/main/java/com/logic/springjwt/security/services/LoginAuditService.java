package com.logic.springjwt.security.services;

import com.logic.springjwt.models.SecurityModel.LoginAuditLog;
import com.logic.springjwt.repository.Securityrepo.LoginAuditLogRepository;
import com.logic.springjwt.services.TransactionLogServices;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.text.SimpleDateFormat;
import java.util.Date;

@Service
public class LoginAuditService {

    private static final Logger SECURITY_LOGGER = LoggerFactory.getLogger("SECURITY_AUDIT");
    private static final String DATE_FORMAT = "yyyy-MM-dd HH:mm:ss";

    @Autowired
    private LoginAuditLogRepository loginAuditLogRepository;

    @Autowired(required = false)
    private TransactionLogServices transactionLogServices;

    @Autowired(required = false)
    private AuditLogService auditLogService;

    public void logAttempt(String username, String ip, String userAgent, String status, String details) {
        String timestamp = new SimpleDateFormat(DATE_FORMAT).format(new Date());
        String cleanUser = username != null ? username.trim() : "unknown";
        String cleanIp = ip != null ? ip.trim() : "unknown";
        String cleanAgent = userAgent != null ? userAgent.trim() : "unknown";

        // 1. Application Security Log (SLF4J)
        if ("SUCCESS".equalsIgnoreCase(status)) {
            SECURITY_LOGGER.info("LOGIN_AUDIT: SUCCESS - Username: [{}] from IP: [{}] | Agent: [{}]", cleanUser, cleanIp, cleanAgent);
        } else if ("LOCKED".equalsIgnoreCase(status)) {
            SECURITY_LOGGER.warn("LOGIN_AUDIT: LOCKED - Username: [{}] from IP: [{}] | Details: [{}] | Agent: [{}]", cleanUser, cleanIp, details, cleanAgent);
        } else {
            SECURITY_LOGGER.warn("LOGIN_AUDIT: FAILED - Username: [{}] from IP: [{}] | Details: [{}] | Agent: [{}]", cleanUser, cleanIp, details, cleanAgent);
        }

        // 2. Database Table: audit_logs
        if (auditLogService != null) {
            String auditAction = "LOGIN_SUCCESS";
            String auditStatus = "SUCCESS";
            if ("LOCKED".equalsIgnoreCase(status)) {
                auditAction = "ACCOUNT_LOCKED";
                auditStatus = "WARNING";
            } else if ("FAILED".equalsIgnoreCase(status)) {
                auditAction = "LOGIN_FAILED";
                auditStatus = "FAILED";
            }
            auditLogService.record(cleanUser, auditAction, "AUTH", details, cleanIp, cleanAgent, auditStatus);
        }

        // 3. Database Table: login_audit_logs
        try {
            LoginAuditLog log = new LoginAuditLog(cleanUser, cleanIp, cleanAgent, status, timestamp, details);
            loginAuditLogRepository.save(log);
        } catch (Exception e) {
            SECURITY_LOGGER.error("Failed to save LoginAuditLog to database: {}", e.getMessage());
        }

        // 3. Database Table: log_transaction (for admin UI view compatibility)
        if (transactionLogServices != null) {
            try {
                String safeAffectedId = ("STATUS=" + status).replaceAll("[^a-zA-Z0-9_-]", "");
                transactionLogServices.TransactionLog("auth", "LOGIN_" + status, cleanUser, safeAffectedId);
            } catch (Exception ignored) {
            }
        }
    }
}
