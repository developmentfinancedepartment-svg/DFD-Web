package com.logic.springjwt.response;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class LoginSecurityResponse {
    private String message;
    private Boolean locked;
    private Long remainingLockoutSeconds;
    private Integer remainingAttempts;

    public LoginSecurityResponse() {
    }

    public LoginSecurityResponse(String message) {
        this.message = message;
    }

    public LoginSecurityResponse(String message, Integer remainingAttempts) {
        this.message = message;
        this.remainingAttempts = remainingAttempts;
        this.locked = false;
    }

    public LoginSecurityResponse(String message, boolean locked, Long remainingLockoutSeconds) {
        this.message = message;
        this.locked = locked;
        this.remainingLockoutSeconds = remainingLockoutSeconds;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public Boolean getLocked() {
        return locked;
    }

    public void setLocked(Boolean locked) {
        this.locked = locked;
    }

    public Long getRemainingLockoutSeconds() {
        return remainingLockoutSeconds;
    }

    public void setRemainingLockoutSeconds(Long remainingLockoutSeconds) {
        this.remainingLockoutSeconds = remainingLockoutSeconds;
    }

    public Integer getRemainingAttempts() {
        return remainingAttempts;
    }

    public void setRemainingAttempts(Integer remainingAttempts) {
        this.remainingAttempts = remainingAttempts;
    }
}
