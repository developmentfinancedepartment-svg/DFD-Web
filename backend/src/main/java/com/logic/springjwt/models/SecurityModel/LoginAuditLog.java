package com.logic.springjwt.models.SecurityModel;

import jakarta.persistence.*;
import java.util.UUID;

@Entity
@Table(name = "login_audit_logs")
public class LoginAuditLog {

    @Id
    @Column(name = "id", length = 50, nullable = false, updatable = false)
    private String id;

    @Column(name = "username", length = 100)
    private String username;

    @Column(name = "ip_address", length = 100)
    private String ipAddress;

    @Column(name = "user_agent", length = 500)
    private String userAgent;

    @Column(name = "status", length = 50)
    private String status;

    @Column(name = "timestamp", length = 50)
    private String timestamp;

    @Column(name = "details", length = 500)
    private String details;

    public LoginAuditLog() {
        this.id = UUID.randomUUID().toString();
    }

    public LoginAuditLog(String username, String ipAddress, String userAgent, String status, String timestamp, String details) {
        this.id = UUID.randomUUID().toString();
        this.username = username;
        this.ipAddress = ipAddress;
        this.userAgent = userAgent != null && userAgent.length() > 500 ? userAgent.substring(0, 500) : userAgent;
        this.status = status;
        this.timestamp = timestamp;
        this.details = details;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getIpAddress() {
        return ipAddress;
    }

    public void setIpAddress(String ipAddress) {
        this.ipAddress = ipAddress;
    }

    public String getUserAgent() {
        return userAgent;
    }

    public void setUserAgent(String userAgent) {
        this.userAgent = userAgent != null && userAgent.length() > 500 ? userAgent.substring(0, 500) : userAgent;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(String timestamp) {
        this.timestamp = timestamp;
    }

    public String getDetails() {
        return details;
    }

    public void setDetails(String details) {
        this.details = details;
    }
}
