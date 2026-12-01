package com.logic.springjwt.models.SecurityModel;

import java.util.List;

public enum UserRole {
    SUPER_ADMIN,
    CONTENT_ADMIN,
    CONTENT_EDITOR,
    MEDIA_OFFICER,

    // Legacy role constants kept for safe deserialization of pre-migration DB rows
    ROLE_USER,
    ROLE_ADMIN,
    ROLE_SUPERADMIN;

    /**
     * Resolves any legacy role constant to one of the four canonical CMS roles.
     */
    public UserRole canonical() {
        return switch (this) {
            case SUPER_ADMIN, ROLE_SUPERADMIN -> SUPER_ADMIN;
            case CONTENT_ADMIN, ROLE_ADMIN -> CONTENT_ADMIN;
            case CONTENT_EDITOR -> CONTENT_EDITOR;
            case MEDIA_OFFICER, ROLE_USER -> MEDIA_OFFICER;
        };
    }

    /**
     * Spring Security authority string (ROLE_*).
     */
    public String springAuthority() {
        return "ROLE_" + canonical().name();
    }

    public boolean isSuperAdmin() {
        return canonical() == SUPER_ADMIN;
    }

    public boolean canDeleteContent() {
        UserRole c = canonical();
        return c == SUPER_ADMIN || c == CONTENT_ADMIN;
    }

    public String displayName() {
        return switch (canonical()) {
            case SUPER_ADMIN -> "Super Admin";
            case CONTENT_ADMIN -> "Content Admin";
            case CONTENT_EDITOR -> "Content Editor";
            case MEDIA_OFFICER -> "Media Officer";
            default -> canonical().name();
        };
    }

    public List<String> permissions() {
        return switch (canonical()) {
            case SUPER_ADMIN -> List.of(
                    "users:manage",
                    "audit:view",
                    "metrics:write",
                    "publications:write", "publications:delete",
                    "gallery:write", "gallery:delete",
                    "team:write", "team:delete",
                    "news:write", "news:delete",
                    "schemes:write", "schemes:delete",
                    "field_visits:write", "field_visits:delete"
            );
            case CONTENT_ADMIN -> List.of(
                    "metrics:write",
                    "publications:write", "publications:delete",
                    "gallery:write", "gallery:delete",
                    "team:write", "team:delete",
                    "news:write", "news:delete",
                    "schemes:write", "schemes:delete",
                    "field_visits:write", "field_visits:delete"
            );
            case CONTENT_EDITOR -> List.of(
                    "publications:write",
                    "gallery:write",
                    "news:write",
                    "schemes:write",
                    "field_visits:write"
            );
            case MEDIA_OFFICER -> List.of(
                    "gallery:write",
                    "news:write"
            );
            default -> List.of();
        };
    }

    public static UserRole parseCmsRole(String raw) {
        if (raw == null || raw.isBlank()) {
            throw new IllegalArgumentException("Role is required.");
        }
        String normalized = raw.trim().toUpperCase().replace("-", "_").replace(" ", "_");
        if (normalized.startsWith("ROLE_")) {
            normalized = normalized.substring(5);
        }
        return switch (normalized) {
            case "SUPER_ADMIN", "SUPERADMIN" -> SUPER_ADMIN;
            case "CONTENT_ADMIN", "ADMIN" -> CONTENT_ADMIN;
            case "CONTENT_EDITOR", "EDITOR" -> CONTENT_EDITOR;
            case "MEDIA_OFFICER", "USER" -> MEDIA_OFFICER;
            default -> throw new IllegalArgumentException("Invalid CMS role: " + raw);
        };
    }
}
