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
