// ============= Authentication DTOs =============
package com.cps.dto;

import com.cps.model.User;
import lombok.*;
import javax.validation.constraints.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AuthRequest {
    
    @NotBlank(message = "Email is required")
    @Email(message = "Email should be valid")
    private String email;
    
    @NotBlank(message = "Password is required")
    @Size(min = 6, message = "Password must be at least 6 characters")
    private String password;
}

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AuthResponse {
    private String accessToken;
    private String refreshToken;
    private String tokenType;
    private Integer expiresIn;
    private User user;
}

// ============= User DTOs =============
package com.cps.dto;

import com.cps.model.User;
import lombok.*;
import java.util.Set;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserDTO {
    private Long id;
    private String email;
    private String fullName;
    private String phone;
    private String profilePhotoUrl;
    private String address;
    private Double latitude;
    private Double longitude;
    private Integer points;
    private Integer totalProblemsReported;
    private Integer totalProblemsSolved;
    private User.Role role;
    private Boolean isActive;
    private Set<BadgeDTO> badges;
    
    public static UserDTO fromUser(User user) {
        return UserDTO.builder()
                .id(user.getId())
                .email(user.getEmail())
                .fullName(user.getFullName())
                .phone(user.getPhone())
                .profilePhotoUrl(user.getProfilePhotoUrl())
                .address(user.getAddress())
                .latitude(user.getLatitude())
                .longitude(user.getLongitude())
                .points(user.getPoints())
                .totalProblemsReported(user.getTotalProblemsReported())
                .totalProblemsSolved(user.getTotalProblemsSolved())
                .role(user.getRole())
                .isActive(user.getIsActive())
                .build();
    }
}

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserUpdateRequest {
    private String fullName;
    private String phone;
    private String address;
    private Double latitude;
    private Double longitude;
    private String profilePhotoUrl;
}

// ============= Problem DTOs =============
package com.cps.dto;

import com.cps.model.Problem;
import lombok.*;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProblemDTO {
    private Long id;
    private String title;
    private String description;
    private Problem.Severity severity;
    private Problem.Status status;
    private String photoUrl;
    private String address;
    private Double latitude;
    private Double longitude;
    private Integer viewCount;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private LocalDateTime resolvedAt;
    
    private UserDTO reportedBy;
    
    public static ProblemDTO fromProblem(Problem problem) {
        return ProblemDTO.builder()
                .id(problem.getId())
                .title(problem.getTitle())
                .description(problem.getDescription())
                .severity(problem.getSeverity())
                .status(problem.getStatus())
                .photoUrl(problem.getPhotoUrl())
                .address(problem.getAddress())
                .latitude(problem.getLatitude())
                .longitude(problem.getLongitude())
                .viewCount(problem.getViewCount())
                .createdAt(problem.getCreatedAt())
                .updatedAt(problem.getUpdatedAt())
                .resolvedAt(problem.getResolvedAt())
                .reportedBy(UserDTO.fromUser(problem.getReportedBy()))
                .build();
    }
}

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProblemCreateRequest {
    private String title;
    private String description;
    private Problem.Severity severity;
    private Integer categoryId;
    private String address;
    private Double latitude;
    private Double longitude;
}

// ============= Badge DTOs =============
package com.cps.dto;

import com.cps.model.Badge;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BadgeDTO {
    private Integer id;
    private String name;
    private String description;
    private String iconUrl;
    private String colorCode;
    private Integer pointsReward;
    
    public static BadgeDTO fromBadge(Badge badge) {
        return BadgeDTO.builder()
                .id(badge.getId())
                .name(badge.getName())
                .description(badge.getDescription())
                .iconUrl(badge.getIconUrl())
                .colorCode(badge.getColorCode())
                .pointsReward(badge.getPointsReward())
                .build();
    }
}

// ============= Volunteer DTOs =============
package com.cps.dto;

import com.cps.model.VolunteerProfile;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class VolunteerDTO {
    private Long id;
    private Long userId;
    private String bio;
    private Integer yearsExperience;
    private Double avgRating;
    private Integer totalCompleted;
    private Integer totalRatings;
    private Boolean verified;
    private VolunteerProfile.AvailabilityStatus availabilityStatus;
}

@Data
@NoArgsConstructor
@AllArgsConstructor
public class VolunteerRegistrationRequest {
    private String bio;
    private Integer yearsExperience;
    private Integer maxAssignments;
}

// ============= Utility Classes =============
package com.cps.util;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class ApiResponse<T> {
    private boolean success;
    private String message;
    private T data;
    private Long timestamp;
    
    public ApiResponse(boolean success, String message, T data) {
        this.success = success;
        this.message = message;
        this.data = data;
        this.timestamp = System.currentTimeMillis();
    }
    
    public static <T> ApiResponse<T> success(String message, T data) {
        return new ApiResponse<>(true, message, data);
    }
    
    public static <T> ApiResponse<T> error(String message) {
        return new ApiResponse<>(false, message, null);
    }
}

package com.cps.util;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Component
public class AuthUtil {
    
    /**
     * Get current user email from security context
     */
    public String getCurrentUserEmail() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.isAuthenticated()) {
            return authentication.getName();
        }
        return null;
    }
    
    /**
     * Get current user ID (if stored in principal)
     */
    public Long getCurrentUserId() {
        // This would depend on your authentication implementation
        // For now, return null
        return null;
    }
    
    /**
     * Check if user is authenticated
     */
    public boolean isAuthenticated() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return authentication != null && authentication.isAuthenticated();
    }
    
    /**
     * Check if user has role
     */
    public boolean hasRole(String role) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null) {
            return authentication.getAuthorities().stream()
                    .anyMatch(auth -> auth.getAuthority().equals("ROLE_" + role));
        }
        return false;
    }
}

package com.cps.exception;

/**
 * Custom exceptions for CPS application
 */
public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String message) {
        super(message);
    }
    
    public ResourceNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }
}

public class UnauthorizedException extends RuntimeException {
    public UnauthorizedException(String message) {
        super(message);
    }
}

public class InvalidInputException extends RuntimeException {
    public InvalidInputException(String message) {
        super(message);
    }
}

public class BadRequestException extends RuntimeException {
    public BadRequestException(String message) {
        super(message);
    }
}

/**
 * Global Exception Handler
 */
package com.cps.exception;

import com.cps.util.ApiResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;

import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {
    
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ApiResponse<?>> handleResourceNotFound(
            ResourceNotFoundException ex, WebRequest request) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(ApiResponse.error(ex.getMessage()));
    }
    
    @ExceptionHandler(UnauthorizedException.class)
    public ResponseEntity<ApiResponse<?>> handleUnauthorized(
            UnauthorizedException ex, WebRequest request) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(ApiResponse.error(ex.getMessage()));
    }
    
    @ExceptionHandler(InvalidInputException.class)
    public ResponseEntity<ApiResponse<?>> handleInvalidInput(
            InvalidInputException ex, WebRequest request) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(ApiResponse.error(ex.getMessage()));
    }
    
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponse<?>> handleValidationExceptions(
            MethodArgumentNotValidException ex, WebRequest request) {
        Map<String, String> errors = new HashMap<>();
        ex.getBindingResult().getAllErrors().forEach((error) -> {
            String fieldName = ((FieldError) error).getField();
            String errorMessage = error.getDefaultMessage();
            errors.put(fieldName, errorMessage);
        });
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(new ApiResponse<>(false, "Validation failed", errors));
    }
    
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<?>> handleGlobalException(
            Exception ex, WebRequest request) {
        log.error("Unexpected error", ex);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ApiResponse.error("An unexpected error occurred"));
    }
}
