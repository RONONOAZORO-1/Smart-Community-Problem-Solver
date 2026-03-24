package com.cps.controller;

import com.cps.dto.AuthRequest;
import com.cps.dto.AuthResponse;
import com.cps.model.User;
import com.cps.service.UserService;
import com.cps.service.JwtService;
import com.cps.util.ApiResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

/**
 * AuthController - Handles authentication endpoints
 * Register, login, logout, token refresh
 */
@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = {"http://localhost:3000", "http://localhost:5173"})
public class AuthController {
    
    private final UserService userService;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;
    
    /**
     * Register a new user
     * POST /auth/register
     * 
     * @param user User registration data
     * @return Registered user details
     */
    @PostMapping("/register")
    public ResponseEntity<?> register(@Valid @RequestBody User user) {
        try {
            log.info("New registration attempt: {}", user.getEmail());
            
            User registeredUser = userService.registerUser(user);
            
            // Remove password from response
            registeredUser.setPassword(null);
            
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(ApiResponse.success("User registered successfully", registeredUser));
                    
        } catch (IllegalArgumentException e) {
            log.warn("Registration failed: {}", e.getMessage());
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(e.getMessage()));
        } catch (Exception e) {
            log.error("Registration error", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Registration failed: " + e.getMessage()));
        }
    }
    
    /**
     * Login user
     * POST /auth/login
     * 
     * @param authRequest Email and password
     * @return JWT token and user details
     */
    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody AuthRequest authRequest) {
        try {
            log.info("Login attempt: {}", authRequest.getEmail());
            
            // Authenticate user
            Authentication auth = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                    authRequest.getEmail(),
                    authRequest.getPassword()
                )
            );
            
            // Get user
            User user = userService.getUserByEmail(authRequest.getEmail())
                    .orElseThrow(() -> new RuntimeException("User not found"));
            
            // Generate tokens
            String accessToken = jwtService.generateToken(user);
            String refreshToken = jwtService.generateRefreshToken(user);
            
            // Remove password from response
            user.setPassword(null);
            
            AuthResponse response = AuthResponse.builder()
                    .accessToken(accessToken)
                    .refreshToken(refreshToken)
                    .tokenType("Bearer")
                    .expiresIn(3600) // 1 hour
                    .user(user)
                    .build();
            
            log.info("Login successful: {}", authRequest.getEmail());
            
            return ResponseEntity.ok(
                    ApiResponse.success("Login successful", response)
            );
            
        } catch (AuthenticationException e) {
            log.warn("Login failed for: {} - Invalid credentials", authRequest.getEmail());
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(ApiResponse.error("Invalid email or password"));
        } catch (Exception e) {
            log.error("Login error", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Login failed: " + e.getMessage()));
        }
    }
    
    /**
     * Refresh access token
     * POST /auth/refresh-token
     * 
     * @param refreshToken Refresh token
     * @return New access token
     */
    @PostMapping("/refresh-token")
    public ResponseEntity<?> refreshToken(
            @RequestHeader("Authorization") String bearerToken) {
        try {
            if (bearerToken == null || !bearerToken.startsWith("Bearer ")) {
                return ResponseEntity.badRequest()
                        .body(ApiResponse.error("Invalid token format"));
            }
            
            String token = bearerToken.substring(7);
            
            if (!jwtService.isRefreshTokenValid(token)) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(ApiResponse.error("Refresh token expired"));
            }
            
            String userEmail = jwtService.extractUserEmail(token);
            User user = userService.getUserByEmail(userEmail)
                    .orElseThrow(() -> new RuntimeException("User not found"));
            
            String newAccessToken = jwtService.generateToken(user);
            
            return ResponseEntity.ok(ApiResponse.success(
                    "Token refreshed",
                    new TokenRefreshResponse(newAccessToken, "Bearer", 3600)
            ));
            
        } catch (Exception e) {
            log.error("Token refresh error", e);
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(ApiResponse.error("Token refresh failed"));
        }
    }
    
    /**
     * Logout user
     * POST /auth/logout
     * 
     * @return Success message
     */
    @PostMapping("/logout")
    public ResponseEntity<?> logout() {
        // In a real implementation, you might invalidate the token
        // by adding it to a blacklist or removing it from cache
        return ResponseEntity.ok(
                ApiResponse.success("Logged out successfully", null)
        );
    }
    
    /**
     * Verify token
     * GET /auth/verify-token
     * 
     * @param bearerToken JWT token
     * @return Token validity
     */
    @GetMapping("/verify-token")
    public ResponseEntity<?> verifyToken(
            @RequestHeader("Authorization") String bearerToken) {
        try {
            if (bearerToken == null || !bearerToken.startsWith("Bearer ")) {
                return ResponseEntity.badRequest()
                        .body(ApiResponse.error("Invalid token format"));
            }
            
            String token = bearerToken.substring(7);
            
            if (jwtService.isTokenValid(token)) {
                String userEmail = jwtService.extractUserEmail(token);
                return ResponseEntity.ok(ApiResponse.success(
                        "Token is valid",
                        new TokenVerificationResponse(true, userEmail)
                ));
            } else {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(ApiResponse.error("Token is invalid or expired"));
            }
            
        } catch (Exception e) {
            log.error("Token verification error", e);
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(ApiResponse.error("Token verification failed"));
        }
    }
    
    /**
     * Helper DTOs
     */
    @lombok.Data
    @lombok.AllArgsConstructor
    public static class TokenRefreshResponse {
        private String accessToken;
        private String tokenType;
        private Integer expiresIn;
    }
    
    @lombok.Data
    @lombok.AllArgsConstructor
    public static class TokenVerificationResponse {
        private Boolean valid;
        private String userEmail;
    }
}
