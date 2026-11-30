package com.logic.springjwt.security.services;

import com.logic.springjwt.models.SecurityModel.AuditLog;
import com.logic.springjwt.repository.Securityrepo.AuditLogRepository;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

@Service
public class AuditLogService {

    private static final Logger LOGGER = LoggerFactory.getLogger(AuditLogService.class);
    private static final String DATE_FORMAT = "yyyy-MM-dd HH:mm:ss";

    @Autowired
    private AuditLogRepository auditLogRepository;

    @Autowired
    private LoginAttemptService loginAttemptService;

    public AuditLog record(String username, String action, String entityType, String details,
                           String ipAddress, String userAgent, String status) {
        String timestamp = new SimpleDateFormat(DATE_FORMAT).format(new Date());
        String cleanUser = (username != null && !username.trim().isEmpty()) ? username.trim() : "anonymous";
        String cleanIp = (ipAddress != null && !ipAddress.trim().isEmpty()) ? ipAddress.trim() : "unknown";
        String cleanStatus = (status != null && !status.trim().isEmpty()) ? status.trim().toUpperCase() : "SUCCESS";

        AuditLog log = new AuditLog(timestamp, cleanUser, action, entityType, details, cleanIp, userAgent, cleanStatus);
        try {
            AuditLog saved = auditLogRepository.save(log);
            LOGGER.info("AUDIT_LOG: [{}] user=[{}] action=[{}] entity=[{}] status=[{}] ip=[{}]",
                    timestamp, cleanUser, action, entityType, cleanStatus, cleanIp);
            return saved;
        } catch (Exception e) {
            LOGGER.error("Failed to save audit log: {}", e.getMessage());
            return log;
        }
    }

    public AuditLog recordAction(String action, String entityType, String details, String status) {
        String username = "anonymous";
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.isAuthenticated() && auth.getName() != null) {
            username = auth.getName();
        }

        String ipAddress = "127.0.0.1";
        String userAgent = "unknown";

        try {
            ServletRequestAttributes attrs = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            if (attrs != null) {
                HttpServletRequest request = attrs.getRequest();
                if (request != null) {
                    ipAddress = loginAttemptService.extractClientIp(request);
                    String ua = request.getHeader("User-Agent");
                    if (ua != null) {
                        userAgent = ua;
                    }
                }
            }
        } catch (Exception ignored) {
        }

        return record(username, action, entityType, details, ipAddress, userAgent, status);
    }

    public Page<AuditLog> getLogs(String status, String search, int page, int size) {
        Pageable pageable = PageRequest.of(Math.max(0, page), Math.max(1, Math.min(size, 100)));
        return auditLogRepository.findWithFilters(
                (status != null && !status.trim().isEmpty() && !"ALL".equalsIgnoreCase(status.trim())) ? status.trim() : null,
                (search != null && !search.trim().isEmpty()) ? search.trim() : null,
                pageable
        );
    }

    public Map<String, Object> getStats() {
        long totalEvents = auditLogRepository.count();
        long successfulLogins = auditLogRepository.countByAction("LOGIN_SUCCESS");
        long failedLogins = auditLogRepository.countByAction("LOGIN_FAILED");
        long lockedLogins = auditLogRepository.countByAction("ACCOUNT_LOCKED");

        AuditLog lastLogin = auditLogRepository.findFirstByActionOrderByTimestampDesc("LOGIN_SUCCESS");

        Map<String, Object> stats = new HashMap<>();
        stats.put("totalEvents", totalEvents);
        stats.put("successfulLogins", successfulLogins);
        stats.put("failedLogins", failedLogins + lockedLogins);
        stats.put("lockedAttempts", lockedLogins);

        if (lastLogin != null) {
            stats.put("lastLoginTimestamp", lastLogin.getTimestamp());
            stats.put("lastLoginIp", lastLogin.getIpAddress());
            stats.put("lastLoginUser", lastLogin.getUsername());
        } else {
            stats.put("lastLoginTimestamp", "N/A");
            stats.put("lastLoginIp", "N/A");
            stats.put("lastLoginUser", "N/A");
        }

        return stats;
    }
}
