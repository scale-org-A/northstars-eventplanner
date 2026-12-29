package com.northstars.user.web;

import com.northstars.user.dto.LoginRequest;
import com.northstars.user.dto.LoginResponse;
import com.northstars.user.dto.RegisterRequest;
import com.northstars.user.dto.UpdateProfileRequest;
import com.northstars.user.dto.UserResponse;
import com.northstars.user.dto.TokenValidationResponse;
import com.northstars.user.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    // =========================================================
    // Health Check Endpoint
    // =========================================================
    @GetMapping("/ping")
    public ResponseEntity<String> ping() {
        return ResponseEntity.ok("user-ok");
    }

    // =========================================================
    // User Endpoints (per System Design Draft Section 6.1)
    // =========================================================

    /**
     * Register a new user
     * POST /users/register
     * Request: { "username": "demo", "email": "demo@northstars.dev", "password": "P@ssw0rd" }
     * Response 201: user profile
     */
    @PostMapping("/register")
    public ResponseEntity<UserResponse> register(@RequestBody RegisterRequest request) {
        try {
            UserResponse response = userService.register(request);
            return ResponseEntity.status(201).body(response);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * User login
     * POST /users/login
     * Request: { "username": "demo", "password": "P@ssw0rd" }
     * Response 200: { "token": "<jwt>", "expiresIn": 3600 }
     */
    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@RequestBody LoginRequest request) {
        try {
            LoginResponse response = userService.login(request);
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(401).build();
        }
    }

    /**
     * Get current user profile (requires auth header in production)
     * GET /users/me
     * For demo: accepts userId as query param
     */
    @GetMapping("/me")
    public ResponseEntity<UserResponse> getCurrentUser(@RequestParam(required = false) UUID userId) {
        if (userId == null) {
            return ResponseEntity.badRequest().build();
        }
        return userService.getUserById(userId)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    /**
     * Get user by ID
     * GET /users/{id}
     */
    @GetMapping("/{id}")
    public ResponseEntity<UserResponse> getUserById(@PathVariable UUID id) {
        return userService.getUserById(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    /**
     * Update user profile (email and/or password)
     * PUT /users/{id}
     * Request: { "email": "newemail@example.com", "currentPassword": "oldpass", "newPassword": "newpass" }
     * Response 200: updated user profile
     */
    @PutMapping("/{id}")
    public ResponseEntity<UserResponse> updateProfile(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateProfileRequest request) {
        try {
            UserResponse response = userService.updateProfile(id, request);
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * Get all users (Admin only)
     * GET /users?excludeMe=false
     */
    @GetMapping
    public ResponseEntity<List<UserResponse>> getAllUsers() {
        return ResponseEntity.ok(userService.getAllUsers());
    }

    /**
     * Get admin statistics
     * GET /users/admin/stats
     */
    @GetMapping("/admin/stats")
    public ResponseEntity<java.util.Map<String, Object>> getAdminStats() {
        long totalUsers = userService.getAllUsers().size();
        return ResponseEntity.ok(java.util.Map.of(
            "totalUsers", totalUsers
        ));
    }

    /**
     * Delete user by ID (Admin only)
     * DELETE /users/{id}
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUser(@PathVariable UUID id) {
        userService.deleteUser(id);
        return ResponseEntity.noContent().build();
    }

    /**
     * Validate JWT token (used internally by Gateway)
     * POST /users/validate-token
     */
    @PostMapping("/validate-token")
    public ResponseEntity<TokenValidationResponse> validateToken(@RequestHeader("Authorization") String authHeader) {
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return ResponseEntity.ok(new TokenValidationResponse(false, null, null, null));
        }
        String token = authHeader.substring(7);
        TokenValidationResponse response = userService.validateToken(token);
        return ResponseEntity.ok(response);
    }
}
