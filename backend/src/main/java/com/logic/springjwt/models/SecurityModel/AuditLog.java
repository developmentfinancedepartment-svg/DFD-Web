package com.logic.springjwt.models.SecurityModel;

import jakarta.persistence.*;
import java.util.UUID;

@Entity
@Table(name = "audit_logs")
public class AuditLog {

    @Id
    @Column(name = "id", length = 50, nullable = false, updatable = false)
    private String id;

    @Column(name = "timestamp", length = 50, nullable = false)
    private String timestamp;

    @Column(name = "username", length = 100, nullable = false)
    private String username;

    @Column(name = "action", length = 100, nullable = false)
    private String action;

    @Column(name = "entity_type", length = 100)
    private String entityType;

    @Column(name = "details", length = 1000)
    private String details;

    @Column(name = "ip_address", length = 100)
    private String ipAddress;

    @Column(name = "user_agent", length = 500)
    private String userAgent;

    @Column(name = "status", length = 50, nullable = false)
    private String status; // SUCCESS, FAILED, WARNING

    public AuditLog() {
        this.id = UUID.randomUUID().toString();
    }

    public AuditLog(String timestamp, String username, String action, String entityType,
                    String details, String ipAddress, String userAgent, String status) {
        this.id = UUID.randomUUID().toString();
        this.timestamp = timestamp;
        this.username = username != null ? username : "anonymous";
        this.action = action;
        this.entityType = entityType;
        this.details = details != null && details.length() > 1000 ? details.substring(0, 1000) : details;
        this.ipAddress = ipAddress;
        this.userAgent = userAgent != null && userAgent.length() > 500 ? userAgent.substring(0, 500) : userAgent;
        this.status = status != null ? status : "SUCCESS";
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(String timestamp) {
        this.timestamp = timestamp;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getAction() {
        return action;
    }

    public void setAction(String action) {
        this.action = action;
    }

    public String getEntityType() {
        return entityType;
    }

    public void setEntityType(String entityType) {
        this.entityType = entityType;
    }

    public String getDetails() {
        return details;
    }

    public void setDetails(String details) {
        this.details = details != null && details.length() > 1000 ? details.substring(0, 1000) : details;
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
}
