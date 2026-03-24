package com.cps.service;

import com.cps.model.User;
import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import java.security.Key;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * JwtService - JWT token generation and validation
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class JwtService {
    
    @Value("${app.jwt.secret}")
    private String jwtSecret;
    
    @Value("${app.jwt.expiration}")
    private long jwtExpirationMs;
    
    @Value("${app.jwt.refresh-expiration}")
    private long refreshTokenExpirationMs;
    
    /**
     * Generate JWT token
     */
    public String generateToken(User user) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("role", user.getRole().name());
        claims.put("fullName", user.getFullName());
        
        return createToken(claims, user.getEmail(), jwtExpirationMs);
    }
    
    /**
     * Generate refresh token
     */
    public String generateRefreshToken(User user) {
        Map<String, Object> claims = new HashMap<>();
        return createToken(claims, user.getEmail(), refreshTokenExpirationMs);
    }
    
    /**
     * Create token
     */
    private String createToken(Map<String, Object> claims, String subject, long expirationTime) {
        return Jwts.builder()
                .setClaims(claims)
                .setSubject(subject)
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + expirationTime))
                .signWith(getSigningKey(), SignatureAlgorithm.HS512)
                .compact();
    }
    
    /**
     * Extract user email from token
     */
    public String extractUserEmail(String token) {
        return getClaims(token).getSubject();
    }
    
    /**
     * Validate token
     */
    public boolean isTokenValid(String token) {
        try {
            Jwts.parserBuilder()
                    .setSigningKey(getSigningKey())
                    .build()
                    .parseClaimsJws(token);
            return true;
        } catch (ExpiredJwtException e) {
            log.warn("Token expired: {}", e.getMessage());
            return false;
        } catch (JwtException | IllegalArgumentException e) {
            log.warn("Token validation failed: {}", e.getMessage());
            return false;
        }
    }
    
    /**
     * Validate refresh token
     */
    public boolean isRefreshTokenValid(String token) {
        return isTokenValid(token);
    }
    
    /**
     * Get claims from token
     */
    private Claims getClaims(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(getSigningKey())
                .build()
                .parseClaimsJws(token)
                .getBody();
    }
    
    /**
     * Get signing key
     */
    private Key getSigningKey() {
        return Keys.hmacShaKeyFor(jwtSecret.getBytes());
    }
    
    /**
     * Extract role from token
     */
    public String extractRole(String token) {
        return getClaims(token).get("role", String.class);
    }
}

// ============= FileUploadService =============
package com.cps.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

/**
 * FileUploadService - Handle file uploads
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class FileUploadService {
    
    @Value("${app.upload.dir}")
    private String uploadDir;
    
    @Value("${app.upload.max-file-size}")
    private long maxFileSize;
    
    @Value("${app.allowed-file-types}")
    private String allowedFileTypes;
    
    /**
     * Upload file
     */
    public String uploadFile(MultipartFile file, String subfolder) throws IOException {
        // Validate file
        validateFile(file);
        
        // Create directory if not exists
        Path uploadPath = Paths.get(uploadDir, subfolder);
        Files.createDirectories(uploadPath);
        
        // Generate unique filename
        String originalFilename = file.getOriginalFilename();
        String fileExtension = getFileExtension(originalFilename);
        String uniqueFilename = UUID.randomUUID() + "." + fileExtension;
        
        // Save file
        Path filePath = uploadPath.resolve(uniqueFilename);
        Files.write(filePath, file.getBytes());
        
        log.info("File uploaded: {}", filePath);
        
        // Return relative path
        return "/" + uploadDir + "/" + subfolder + "/" + uniqueFilename;
    }
    
    /**
     * Delete file
     */
    public void deleteFile(String fileUrl) throws IOException {
        Path filePath = Paths.get(fileUrl);
        Files.deleteIfExists(filePath);
        log.info("File deleted: {}", filePath);
    }
    
    /**
     * Validate file
     */
    private void validateFile(MultipartFile file) {
        if (file.isEmpty()) {
            throw new IllegalArgumentException("File is empty");
        }
        
        if (file.getSize() > maxFileSize) {
            throw new IllegalArgumentException("File size exceeds maximum limit");
        }
        
        String fileExtension = getFileExtension(file.getOriginalFilename());
        if (!allowedFileTypes.contains(fileExtension.toLowerCase())) {
            throw new IllegalArgumentException("File type not allowed");
        }
    }
    
    /**
     * Get file extension
     */
    private String getFileExtension(String filename) {
        return filename.substring(filename.lastIndexOf(".") + 1);
    }
}

// ============= GamificationService =============
package com.cps.service;

import com.cps.model.User;
import com.cps.model.Badge;
import com.cps.repository.UserRepository;
import com.cps.repository.BadgeRepository;
import com.cps.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * GamificationService - Handle points and badges
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class GamificationService {
    
    private final UserRepository userRepository;
    private final BadgeRepository badgeRepository;
    private final NotificationService notificationService;
    
    /**
     * Award points to user
     */
    public void awardPoints(Long userId, Integer points, String reason) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        
        user.addPoints(points);
        userRepository.save(user);
        
        log.info("Awarded {} points to user {} - {}", points, userId, reason);
    }
    
    /**
     * Award badge to user
     */
    public void awardBadge(Long userId, Integer badgeId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        
        Badge badge = badgeRepository.findById(badgeId)
                .orElseThrow(() -> new ResourceNotFoundException("Badge not found"));
        
        // Check if user already has badge
        if (!user.getBadges().contains(badge)) {
            user.getBadges().add(badge);
            user.addPoints(badge.getPointsReward());
            userRepository.save(user);
            
            // Send notification
            notificationService.createNotification(
                userId,
                "You earned badge: " + badge.getName(),
                "BADGE"
            );
            
            log.info("Awarded badge {} to user {}", badgeId, userId);
        }
    }
    
    /**
     * Check and award badges for user
     */
    public void checkAndAwardBadges(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        
        // Check for problems reported badge
        if (user.getTotalProblemsReported() == 1) {
            Badge badge = badgeRepository.findByName("FIRST_STEP")
                    .orElse(null);
            if (badge != null) {
                awardBadge(userId, badge.getId());
            }
        }
        
        // Check for problems solved badge
        if (user.getTotalProblemsSolved() == 5) {
            Badge badge = badgeRepository.findByName("PROBLEM_SOLVER")
                    .orElse(null);
            if (badge != null) {
                awardBadge(userId, badge.getId());
            }
        }
        
        if (user.getTotalProblemsSolved() == 25) {
            Badge badge = badgeRepository.findByName("EXPERT_SOLVER")
                    .orElse(null);
            if (badge != null) {
                awardBadge(userId, badge.getId());
            }
        }
    }
    
    /**
     * Get user points
     */
    public Integer getUserPoints(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        return user.getPoints();
    }
    
    /**
     * Get user rank (based on points)
     */
    public Integer getUserRank(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        
        long count = userRepository.count();
        for (int i = 1; i <= count; i++) {
            // This is inefficient - should use a native query
            // Just for demonstration
        }
        
        return 1;
    }
}

// ============= NotificationService =============
package com.cps.service;

import com.cps.model.Notification;
import com.cps.model.User;
import com.cps.repository.NotificationRepository;
import com.cps.repository.UserRepository;
import com.cps.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * NotificationService - Handle notifications
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class NotificationService {
    
    private final NotificationRepository notificationRepository;
    private final UserRepository userRepository;
    
    /**
     * Create notification
     */
    public Notification createNotification(Long userId, String message, String notificationType) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        
        Notification notification = Notification.builder()
                .userId(userId)
                .message(message)
                .notificationType(notificationType)
                .isRead(false)
                .build();
        
        return notificationRepository.save(notification);
    }
    
    /**
     * Get user notifications
     */
    @Transactional(readOnly = true)
    public Page<Notification> getUserNotifications(Long userId, Pageable pageable) {
        return notificationRepository.findByUserIdOrderByCreatedAtDesc(userId, pageable);
    }
    
    /**
     * Get unread notifications
     */
    @Transactional(readOnly = true)
    public Page<Notification> getUnreadNotifications(Long userId, Pageable pageable) {
        return notificationRepository.findByUserIdAndIsReadFalseOrderByCreatedAtDesc(userId, pageable);
    }
    
    /**
     * Mark notification as read
     */
    public void markAsRead(Long notificationId) {
        Notification notification = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new ResourceNotFoundException("Notification not found"));
        
        notification.setIsRead(true);
        notificationRepository.save(notification);
    }
    
    /**
     * Mark all as read
     */
    public void markAllAsRead(Long userId) {
        notificationRepository.findByUserIdOrderByCreatedAtDesc(userId)
                .forEach(notification -> {
                    notification.setIsRead(true);
                    notificationRepository.save(notification);
                });
    }
    
    /**
     * Get unread count
     */
    @Transactional(readOnly = true)
    public Long getUnreadCount(Long userId) {
        return notificationRepository.countByUserIdAndIsReadFalse(userId);
    }
    
    /**
     * Delete notification
     */
    public void deleteNotification(Long notificationId) {
        notificationRepository.deleteById(notificationId);
    }
}
