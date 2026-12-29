package com.northstars.user.dto;

/**
 * DTO for login response with JWT token
 * POST /users/login response
 */
public class LoginResponse {

    private String token;
    private long expiresIn; // Token expiration time in seconds

    // Default constructor
    public LoginResponse() {
    }

    // Full constructor
    public LoginResponse(String token, long expiresIn) {
        this.token = token;
        this.expiresIn = expiresIn;
    }

    // Getters and Setters
    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public long getExpiresIn() {
        return expiresIn;
    }

    public void setExpiresIn(long expiresIn) {
        this.expiresIn = expiresIn;
    }
}
