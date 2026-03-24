package com.cps.service;

import com.cps.model.User;
import com.cps.repository.UserRepository;
import com.cps.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * UserService - Handles user-related business logic
 * Registration, profile management, points management
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class UserService {
    
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    
    /**
     * Register a new user
     * @param user User object with email, password, fullName, etc.
     * @return Registered user (password hashed)
     * @throws IllegalArgumentException if email already exists
     */
    public User registerUser(User user) {
        log.info("Registering new user: {}", user.getEmail());
        
        // Check if email already exists
        if (userRepository.findByEmail(user.getEmail()).isPresent()) {
            log.warn("User registration failed: email {} already exists", user.getEmail());
            throw new IllegalArgumentException("Email already registered");
        }
        
        // Hash password
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        
        // Set default role
        user.setRole(User.Role.COMMUNITY_MEMBER);
        user.setPoints(0);
        
        User savedUser = userRepository.save(user);
        log.info("User registered successfully: {} with ID: {}", user.getEmail(), savedUser.getId());
        
        return savedUser;
    }
    
    /**
     * Get user by email
     * @param email User email
     * @return Optional containing user if found
     */
    @Transactional(readOnly = true)
    public Optional<User> getUserByEmail(String email) {
        return userRepository.findByEmailAndIsActiveTrue(email);
    }
    
    /**
     * Get user by ID
     * @param id User ID
     * @return User object
     * @throws ResourceNotFoundException if user not found
     */
    @Transactional(readOnly = true)
    public User getUserById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));
    }
    
    /**
     * Update user profile
     * @param id User ID
     * @param userDetails Updated user details
     * @return Updated user
     */
    public User updateUser(Long id, User userDetails) {
        log.info("Updating user profile: {}", id);
        
        User user = getUserById(id);
        
        if (userDetails.getFullName() != null) {
            user.setFullName(userDetails.getFullName());
        }
        if (userDetails.getPhone() != null) {
            user.setPhone(userDetails.getPhone());
        }
        if (userDetails.getAddress() != null) {
            user.setAddress(userDetails.getAddress());
        }
        if (userDetails.getLatitude() != null) {
            user.setLatitude(userDetails.getLatitude());
        }
        if (userDetails.getLongitude() != null) {
            user.setLongitude(userDetails.getLongitude());
        }
        if (userDetails.getProfilePhotoUrl() != null) {
            user.setProfilePhotoUrl(userDetails.getProfilePhotoUrl());
        }
        
        User updatedUser = userRepository.save(user);
        log.info("User profile updated: {}", id);
        return updatedUser;
    }
    
    /**
     * Add points to user (for achievements, problem solving, etc.)
     * @param userId User ID
     * @param points Points to add
     */
    public void addPoints(Long userId, Integer points) {
        User user = getUserById(userId);
        user.addPoints(points);
        userRepository.save(user);
        log.info("Added {} points to user: {}", points, userId);
    }
    
    /**
     * Get user leaderboard
     * @param pageable Pagination
     * @return Paginated list of top users by points
     */
    @Transactional(readOnly = true)
    public Page<User> getLeaderboard(Pageable pageable) {
        log.info("Fetching leaderboard");
        return userRepository.findTopByPoints(pageable);
    }
    
    /**
     * Get top volunteers by rating
     * @param pageable Pagination
     * @return Paginated list of top volunteers
     */
    @Transactional(readOnly = true)
    public Page<User> getTopVolunteers(Pageable pageable) {
        return userRepository.findTopVolunteers(pageable);
    }
    
    /**
     * Find nearby users
     * @param latitude User latitude
     * @param longitude User longitude
     * @param radiusInKm Search radius in kilometers
     * @return List of nearby users
     */
    @Transactional(readOnly = true)
    public List<User> findNearbyUsers(Double latitude, Double longitude, Double radiusInKm) {
        // Convert km to degrees (approximately 1 degree = 111 km)
        Double radiusInDegrees = radiusInKm / 111.0;
        return userRepository.findNearbyUsers(latitude, longitude, radiusInDegrees);
    }
    
    /**
     * Change user password
     * @param userId User ID
     * @param oldPassword Old password
     * @param newPassword New password
     */
    public void changePassword(Long userId, String oldPassword, String newPassword) {
        User user = getUserById(userId);
        
        // Verify old password
        if (!passwordEncoder.matches(oldPassword, user.getPassword())) {
            throw new IllegalArgumentException("Old password is incorrect");
        }
        
        // Set new password
        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);
        
        log.info("Password changed for user: {}", userId);
    }
    
    /**
     * Deactivate user account
     * @param userId User ID
     */
    public void deactivateUser(Long userId) {
        User user = getUserById(userId);
        user.setIsActive(false);
        userRepository.save(user);
        log.info("User account deactivated: {}", userId);
    }
    
    /**
     * Activate user account
     * @param userId User ID
     */
    public void activateUser(Long userId) {
        User user = getUserById(userId);
        user.setIsActive(true);
        userRepository.save(user);
        log.info("User account activated: {}", userId);
    }
    
    /**
     * Get total user count
     * @return Total number of users
     */
    @Transactional(readOnly = true)
    public Long getTotalUserCount() {
        return userRepository.count();
    }
    
    /**
     * Get count by role
     * @param role User role
     * @return Count of users with that role
     */
    @Transactional(readOnly = true)
    public Long getUserCountByRole(User.Role role) {
        return userRepository.countByRole(role);
    }
    
    /**
     * Promote user to volunteer
     * @param userId User ID
     */
    public void promoteToVolunteer(Long userId) {
        User user = getUserById(userId);
        user.setRole(User.Role.VOLUNTEER);
        userRepository.save(user);
        log.info("User promoted to VOLUNTEER: {}", userId);
    }
    
    /**
     * Promote user to admin
     * @param userId User ID
     */
    public void promoteToAdmin(Long userId) {
        User user = getUserById(userId);
        user.setRole(User.Role.ADMIN);
        userRepository.save(user);
        log.info("User promoted to ADMIN: {}", userId);
    }
    
    /**
     * Verify user email (can be implemented with email verification)
     * @param userId User ID
     */
    public void verifyEmail(Long userId) {
        User user = getUserById(userId);
        user.setIsActive(true);
        userRepository.save(user);
        log.info("Email verified for user: {}", userId);
    }
}
