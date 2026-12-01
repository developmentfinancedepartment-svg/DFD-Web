package com.logic.springjwt.response;

import com.logic.springjwt.models.SecurityModel.UserRole;

import java.util.Collections;
import java.util.List;

/**
 * Safe authenticated user profile response DTO.
 * Intentionally excludes all raw JWT / refresh token strings, as tokens are delivered
 * exclusively via HttpOnly cookies.
 */
public class AuthUserResponse {

    private boolean authenticated;
    private String userId;
    private String username;
    private String fullName;
    private String email;
    private String role;
    private List<String> roles;
    private boolean mustChangePassword;
    private List<String> permissions;

    public AuthUserResponse(boolean authenticated, String userId, String username, String email, List<String> roles) {
        this(authenticated, userId, username, null, email, roles, false, null);
    }

    public AuthUserResponse(boolean authenticated, String userId, String username, String fullName, String email,
                            List<String> roles, boolean mustChangePassword, List<String> permissions) {
        this.authenticated = authenticated;
        this.userId = userId;
        this.username = username;
        this.fullName = fullName;
        this.email = email;
        this.mustChangePassword = mustChangePassword;
        setRoles(roles);
        if (permissions != null) {
            this.permissions = permissions;
        } else if (this.role != null && !this.role.isBlank()) {
            try {
                this.permissions = UserRole.parseCmsRole(this.role).permissions();
            } catch (IllegalArgumentException e) {
                this.permissions = Collections.emptyList();
            }
        } else {
            this.permissions = Collections.emptyList();
        }
    }

    private String normalizeRoleName(String rawRole) {
        if (rawRole == null || rawRole.isBlank()) {
            return "";
        }
        try {
            return UserRole.parseCmsRole(rawRole).name();
        } catch (IllegalArgumentException e) {
            return rawRole;
        }
    }

    public boolean isAuthenticated() {
        return authenticated;
    }

    public void setAuthenticated(boolean authenticated) {
        this.authenticated = authenticated;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = normalizeRoleName(role);
    }

    public List<String> getRoles() {
        return roles;
    }

    public void setRoles(List<String> roles) {
        if (roles == null || roles.isEmpty()) {
            this.roles = Collections.emptyList();
            this.role = "";
        } else {
            this.roles = roles.stream().map(this::normalizeRoleName).toList();
            this.role = this.roles.get(0);
        }
    }

    public boolean isMustChangePassword() {
        return mustChangePassword;
    }

    public void setMustChangePassword(boolean mustChangePassword) {
        this.mustChangePassword = mustChangePassword;
    }

    public List<String> getPermissions() {
        return permissions;
    }

    public void setPermissions(List<String> permissions) {
        this.permissions = permissions != null ? permissions : Collections.emptyList();
    }
}
