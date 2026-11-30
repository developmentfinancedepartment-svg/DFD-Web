package com.logic.springjwt.security.services;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Service;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

@Service
public class LoginAttemptService {

    public static final int MAX_ATTEMPTS = 5;
    public static final long LOCKOUT_DURATION_MS = 15 * 60 * 1000L; // 15 minutes = 900,000 ms

    public static class AttemptTracker {
        private int failedAttempts;
        private long lockoutExpiryTimestamp;
        private long lastAttemptTimestamp;

        public AttemptTracker() {
            this.failedAttempts = 0;
            this.lockoutExpiryTimestamp = 0;
            this.lastAttemptTimestamp = System.currentTimeMillis();
        }

        public synchronized boolean isLocked() {
            if (lockoutExpiryTimestamp == 0) {
                return false;
            }
            if (System.currentTimeMillis() >= lockoutExpiryTimestamp) {
                // Lockout expired - auto reset
                failedAttempts = 0;
                lockoutExpiryTimestamp = 0;
                return false;
            }
            return true;
        }

        public synchronized long getRemainingLockoutSeconds() {
            if (!isLocked()) {
                return 0;
            }
            long diffMs = lockoutExpiryTimestamp - System.currentTimeMillis();
            return Math.max(0, (diffMs + 999) / 1000);
        }

        public synchronized int recordFailure() {
            lastAttemptTimestamp = System.currentTimeMillis();
            if (isLocked()) {
                return failedAttempts;
            }
            failedAttempts++;
            if (failedAttempts >= MAX_ATTEMPTS) {
                lockoutExpiryTimestamp = System.currentTimeMillis() + LOCKOUT_DURATION_MS;
            }
            return failedAttempts;
        }

        public synchronized void reset() {
            failedAttempts = 0;
            lockoutExpiryTimestamp = 0;
            lastAttemptTimestamp = System.currentTimeMillis();
        }

        public synchronized int getFailedAttempts() {
            if (!isLocked() && lockoutExpiryTimestamp > 0) {
                failedAttempts = 0;
                lockoutExpiryTimestamp = 0;
            }
            return failedAttempts;
        }
    }

    private final ConcurrentMap<String, AttemptTracker> usernameAttempts = new ConcurrentHashMap<>();
    private final ConcurrentMap<String, AttemptTracker> ipAttempts = new ConcurrentHashMap<>();

    private String normalizeUsername(String username) {
        return username != null ? username.trim().toLowerCase() : "";
    }

    private String normalizeIp(String ip) {
        return ip != null ? ip.trim() : "";
    }

    public boolean isBlocked(String username, String ip) {
        String u = normalizeUsername(username);
        String i = normalizeIp(ip);

        AttemptTracker userTracker = !u.isEmpty() ? usernameAttempts.get(u) : null;
        if (userTracker != null && userTracker.isLocked()) {
            return true;
        }

        AttemptTracker ipTracker = !i.isEmpty() ? ipAttempts.get(i) : null;
        if (ipTracker != null && ipTracker.isLocked()) {
            return true;
        }

        return false;
    }

    public long getRemainingLockoutSeconds(String username, String ip) {
        String u = normalizeUsername(username);
        String i = normalizeIp(ip);

        long userLock = 0;
        if (!u.isEmpty()) {
            AttemptTracker userTracker = usernameAttempts.get(u);
            if (userTracker != null) {
                userLock = userTracker.getRemainingLockoutSeconds();
            }
        }

        long ipLock = 0;
        if (!i.isEmpty()) {
            AttemptTracker ipTracker = ipAttempts.get(i);
            if (ipTracker != null) {
                ipLock = ipTracker.getRemainingLockoutSeconds();
            }
        }

        return Math.max(userLock, ipLock);
    }

    public int getRemainingAttempts(String username, String ip) {
        String u = normalizeUsername(username);
        String i = normalizeIp(ip);

        int userFailed = 0;
        if (!u.isEmpty()) {
            AttemptTracker userTracker = usernameAttempts.get(u);
            if (userTracker != null) {
                userFailed = userTracker.getFailedAttempts();
            }
        }

        int ipFailed = 0;
        if (!i.isEmpty()) {
            AttemptTracker ipTracker = ipAttempts.get(i);
            if (ipTracker != null) {
                ipFailed = ipTracker.getFailedAttempts();
            }
        }

        int maxFailed = Math.max(userFailed, ipFailed);
        return Math.max(0, MAX_ATTEMPTS - maxFailed);
    }

    public int recordFailedAttempt(String username, String ip) {
        String u = normalizeUsername(username);
        String i = normalizeIp(ip);

        int userCount = 0;
        if (!u.isEmpty()) {
            AttemptTracker tracker = usernameAttempts.computeIfAbsent(u, k -> new AttemptTracker());
            userCount = tracker.recordFailure();
        }

        int ipCount = 0;
        if (!i.isEmpty()) {
            AttemptTracker tracker = ipAttempts.computeIfAbsent(i, k -> new AttemptTracker());
            ipCount = tracker.recordFailure();
        }

        return Math.max(userCount, ipCount);
    }

    public void resetAttempts(String username, String ip) {
        String u = normalizeUsername(username);
        String i = normalizeIp(ip);

        if (!u.isEmpty()) {
            AttemptTracker tracker = usernameAttempts.get(u);
            if (tracker != null) {
                tracker.reset();
            }
        }

        if (!i.isEmpty()) {
            AttemptTracker tracker = ipAttempts.get(i);
            if (tracker != null) {
                tracker.reset();
            }
        }
    }

    public String extractClientIp(HttpServletRequest request) {
        if (request == null) {
            return "unknown";
        }
        String[] headers = {
                "X-Forwarded-For",
                "Proxy-Client-IP",
                "WL-Proxy-Client-IP",
                "HTTP_CLIENT_IP",
                "HTTP_X_FORWARDED_FOR"
        };
        for (String header : headers) {
            String ip = request.getHeader(header);
            if (ip != null && !ip.trim().isEmpty() && !"unknown".equalsIgnoreCase(ip.trim())) {
                // If comma separated, take first
                if (ip.contains(",")) {
                    ip = ip.split(",")[0].trim();
                }
                return ip;
            }
        }
        return request.getRemoteAddr() != null ? request.getRemoteAddr() : "unknown";
    }
}
