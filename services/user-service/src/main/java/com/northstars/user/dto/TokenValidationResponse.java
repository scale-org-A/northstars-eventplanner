package com.northstars.user.dto;

import java.util.UUID;

public class TokenValidationResponse {
    private boolean valid;
    private UUID userId;
    private String username;
    private String roles;

    public TokenValidationResponse() {}

    public TokenValidationResponse(boolean valid, UUID userId, String username, String roles) {
        this.valid = valid;
        this.userId = userId;
        this.username = username;
        this.roles = roles;
    }

    public boolean isValid() {
        return valid;
    }

    public void setValid(boolean valid) {
        this.valid = valid;
    }

    public UUID getUserId() {
        return userId;
    }

    public void setUserId(UUID userId) {
        this.userId = userId;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getRoles() {
        return roles;
    }

    public void setRoles(String roles) {
        this.roles = roles;
    }
}
