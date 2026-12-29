package com.northstars.user.dto;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

/**
 * DTO for user response (profile data)
 */
public class UserResponse {

    private UUID id;
    private String username;
    private String email;
    private List<String> roles;
    private LocalDateTime createdAt;

    // Default constructor
    public UserResponse() {
    }

    // Full constructor
    public UserResponse(UUID id, String username, String email, String roles, LocalDateTime createdAt) {
        this.id = id;
        this.username = username;
        this.email = email;
        this.roles = roles != null ? Arrays.asList(roles.split(",")) : List.of("USER");
        this.createdAt = createdAt;
    }

    // Constructor with List<String> roles
    public UserResponse(UUID id, String username, String email, List<String> roles, LocalDateTime createdAt) {
        this.id = id;
        this.username = username;
        this.email = email;
        this.roles = roles;
        this.createdAt = createdAt;
    }

    // Getters and Setters
    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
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

    public List<String> getRoles() {
        return roles;
    }

    public void setRoles(List<String> roles) {
        this.roles = roles;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
