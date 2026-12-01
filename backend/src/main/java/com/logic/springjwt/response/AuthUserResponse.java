package com.logic.springjwt.response;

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
    private String email;
    private String role;
    private List<String> roles;

    public AuthUserResponse(boolean authenticated, String userId, String username, String email, List<String> roles) {
        this.authenticated = authenticated;
        this.userId = userId;
        this.username = username;
        this.email = email;
        this.roles = roles != null ? roles : Collections.emptyList();
        this.role = this.roles.isEmpty() ? "" : this.roles.get(0);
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
        this.role = role;
    }

    public List<String> getRoles() {
        return roles;
    }

    public void setRoles(List<String> roles) {
        this.roles = roles != null ? roles : Collections.emptyList();
        this.role = this.roles.isEmpty() ? "" : this.roles.get(0);
    }
}
