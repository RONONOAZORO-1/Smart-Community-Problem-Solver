package com.cps.model;

import lombok.*;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.time.LocalDateTime;
import java.util.*;

/**
 * User Entity - Represents a user in the Smart Community Problem Solver system
 * Can be Community Member, Volunteer, Admin, or Moderator
 */
@Entity
@Table(name = "users", indexes = {
    @Index(name = "idx_email", columnList = "email"),
    @Index(name = "idx_role", columnList = "role"),
    @Index(name = "idx_points", columnList = "points")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false, unique = true, length = 255)
    @Email(message = "Email should be valid")
    private String email;
    
    @Column(nullable = false)
    @Size(min = 6, message = "Password must be at least 6 characters")
    private String password;
    
    @Column(nullable = false, length = 255)
    @NotBlank(message = "Full name is required")
    private String fullName;
    
    @Column(length = 20)
    @Pattern(regexp = "^[+]?[0-9]{10,13}$", message = "Invalid phone number")
    private String phone;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Role role = Role.COMMUNITY_MEMBER;
    
    @Column(length = 500)
    private String profilePhotoUrl;
    
    @Column(length = 500)
    private String address;
    
    @Column
    @DecimalMin("-90.0")
    @DecimalMax("90.0")
    private Double latitude;
    
    @Column
    @DecimalMin("-180.0")
    @DecimalMax("180.0")
    private Double longitude;
    
    @Column(nullable = false, columnDefinition = "INT DEFAULT 0")
    private Integer points = 0;
    
    @Column(nullable = false, columnDefinition = "INT DEFAULT 0")
    private Integer totalProblemsReported = 0;
    
    @Column(nullable = false, columnDefinition = "INT DEFAULT 0")
    private Integer totalProblemsSolved = 0;
    
    @Column(nullable = false, columnDefinition = "BOOLEAN DEFAULT TRUE")
    private Boolean isActive = true;
    
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();
    
    @Column(nullable = false)
    private LocalDateTime updatedAt = LocalDateTime.now();
    
    // Relationships
    @OneToMany(mappedBy = "reportedBy", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Problem> reportedProblems = new ArrayList<>();
    
    @OneToOne(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
    private VolunteerProfile volunteerProfile;
    
    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
        name = "user_badges",
        joinColumns = @JoinColumn(name = "user_id"),
        inverseJoinColumns = @JoinColumn(name = "badge_id")
    )
    private Set<Badge> badges = new HashSet<>();
    
    @OneToMany
    @JoinColumn(name = "user_id", insertable = false, updatable = false)
    private List<Notification> notifications = new ArrayList<>();
    
    // Role Enum
    public enum Role {
        COMMUNITY_MEMBER("Community Member"),
        VOLUNTEER("Volunteer"),
        ADMIN("Administrator"),
        MODERATOR("Moderator");
        
        private final String displayName;
        
        Role(String displayName) {
            this.displayName = displayName;
        }
        
        public String getDisplayName() {
            return displayName;
        }
    }
    
    // Helper Methods
    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }
    
    public void addPoints(Integer pointsToAdd) {
        this.points += pointsToAdd;
    }
    
    public void incrementProblemsReported() {
        this.totalProblemsReported++;
    }
    
    public void incrementProblemsSolved() {
        this.totalProblemsSolved++;
    }
    
    public boolean isVolunteer() {
        return this.role == Role.VOLUNTEER && this.volunteerProfile != null;
    }
    
    public boolean isAdmin() {
        return this.role == Role.ADMIN;
    }
}
