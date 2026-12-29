package com.northstars.user.service;

import com.northstars.user.domain.User;
import com.northstars.user.dto.LoginRequest;
import com.northstars.user.dto.LoginResponse;
import com.northstars.user.dto.RegisterRequest;
import com.northstars.user.dto.TokenValidationResponse;
import com.northstars.user.dto.UpdateProfileRequest;
import com.northstars.user.dto.UserResponse;
import io.jsonwebtoken.Claims;
import com.northstars.user.repository.UserRepository;
import com.northstars.user.security.JwtUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class UserService {

    private static final Logger logger = LoggerFactory.getLogger(UserService.class);

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder, JwtUtil jwtUtil) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
    }

    /**
     * Register a new user
     */
    @Transactional
    public UserResponse register(RegisterRequest request) {
        logger.info("Registering user: {}", request.getUsername());

        // Check if username already exists
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new IllegalArgumentException("Username already exists");
        }

        // Check if email already exists
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new IllegalArgumentException("Email already exists");
        }

        // Create user with hashed password
        String hashedPassword = passwordEncoder.encode(request.getPassword());
        User user = new User(request.getUsername(), request.getEmail(), hashedPassword);
        User savedUser = userRepository.save(user);

        logger.info("User registered successfully: {}", savedUser.getId());
        return toResponse(savedUser);
    }

    /**
     * Authenticate user and return JWT token
     */
    public LoginResponse login(LoginRequest request) {
        logger.info("Login attempt for user: {}", request.getUsername());

        // Find user by username
        User user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new IllegalArgumentException("Invalid username or password"));

        // Verify password using BCrypt
        if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            throw new IllegalArgumentException("Invalid username or password");
        }

        // Generate JWT token
        String token = jwtUtil.generateToken(user.getId(), user.getUsername(), user.getRoles());

        logger.info("User logged in successfully: {}", user.getId());
        return new LoginResponse(token, jwtUtil.getExpirationMs() / 1000);
    }

    /**
     * Get user by ID
     */
    public Optional<UserResponse> getUserById(UUID userId) {
        return userRepository.findById(userId)
                .map(this::toResponse);
    }

    /**
     * Get user by username
     */
    public Optional<UserResponse> getUserByUsername(String username) {
        return userRepository.findByUsername(username)
                .map(this::toResponse);
    }

    /**
     * Validate JWT token and return user info
     */
    public TokenValidationResponse validateToken(String token) {
        try {
            if (!jwtUtil.validateToken(token)) {
                return new TokenValidationResponse(false, null, null, null);
            }
            Claims claims = jwtUtil.getClaims(token);
            UUID userId = UUID.fromString(claims.getSubject());
            String username = claims.get("username", String.class);
            String roles = claims.get("roles", String.class);
            return new TokenValidationResponse(true, userId, username, roles);
        } catch (Exception e) {
            logger.error("Token validation failed: {}", e.getMessage());
            return new TokenValidationResponse(false, null, null, null);
        }
    }

    /**
     * Update user profile (email and/or password)
     */
    @Transactional
    public UserResponse updateProfile(UUID userId, UpdateProfileRequest request) {
        logger.info("Updating profile for user: {}", userId);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        // Update email if provided
        if (request.getEmail() != null && !request.getEmail().isEmpty()) {
            // Check if email is already taken by another user
            if (userRepository.existsByEmail(request.getEmail())) {
                Optional<User> existingUser = userRepository.findByEmail(request.getEmail());
                if (existingUser.isPresent() && !existingUser.get().getId().equals(userId)) {
                    throw new IllegalArgumentException("Email already in use");
                }
            }
            user.setEmail(request.getEmail());
        }

        // Update password if both current and new passwords are provided
        if (request.getCurrentPassword() != null && !request.getCurrentPassword().isEmpty() &&
            request.getNewPassword() != null && !request.getNewPassword().isEmpty()) {

            // Verify current password
            if (!passwordEncoder.matches(request.getCurrentPassword(), user.getPasswordHash())) {
                throw new IllegalArgumentException("Current password is incorrect");
            }

            // Hash and set new password
            user.setPasswordHash(passwordEncoder.encode(request.getNewPassword()));
        }

        User savedUser = userRepository.save(user);
        logger.info("Profile updated successfully for user: {}", userId);
        return toResponse(savedUser);
    }

    /**
     * Get all users (Admin only)
     */
    public List<UserResponse> getAllUsers() {
        return userRepository.findAll().stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    /**
     * Delete user by ID (Admin only)
     */
    @Transactional
    public void deleteUser(UUID userId) {
        logger.info("Deleting user: {}", userId);
        userRepository.deleteById(userId);
    }

    /**
     * Convert User entity to UserResponse DTO
     */
    private UserResponse toResponse(User user) {
        return new UserResponse(
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                user.getRoles(),
                user.getCreatedAt()
        );
    }
}
