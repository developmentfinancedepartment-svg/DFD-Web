package com.logic.springjwt.DTO.SecurityDTO;

import jakarta.validation.constraints.NotBlank;

public class AdminResetPasswordRequest {

    @NotBlank(message = "Temporary password is required.")
    private String temporaryPassword;

    public String getTemporaryPassword() {
        return temporaryPassword;
    }

    public void setTemporaryPassword(String temporaryPassword) {
        this.temporaryPassword = temporaryPassword;
    }
}
