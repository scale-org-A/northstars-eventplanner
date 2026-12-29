package com.northstars.user.dto;

/**
 * DTO for user login request
 * POST /users/login
 */
public class LoginRequest {

    private String username;
    private String password;

    // Default constructor
    public LoginRequest() {
    }

    // Full constructor
    public LoginRequest(String username, String password) {
        this.username = username;
        this.password = password;
    }

    // Getters and Setters
    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}
