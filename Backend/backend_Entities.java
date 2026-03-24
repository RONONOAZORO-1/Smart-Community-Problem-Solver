package com.cps.model;

import lombok.*;
import javax.persistence.*;
import javax.validation.constraints.*;
import java.time.LocalDateTime;
import java.util.*;

// ============= ProblemCategory Entity =============
@Entity
@Table(name = "problem_categories")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
class ProblemCategory {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    
    @Column(unique = true, nullable = false, length = 100)
    @NotBlank
    private String name;
    
    @Column(length = 500)
    private String description;
    
    @Column(length = 300)
    private String iconUrl;
    
    @Column(length = 7)
    private String colorCode;
    
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();
    
    @OneToMany(mappedBy = "category")
    private List<Problem> problems = new ArrayList<>();
}

// ============= VolunteerProfile Entity =============
@Entity
@Table(name = "volunteer_profiles")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
class VolunteerProfile {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;
    
    @Column(length = 500)
    private String bio;
    
    @Column(columnDefinition = "INT DEFAULT 0")
    @Min(0)
    private Integer yearsExperience = 0;
    
    @Enumerated(EnumType.STRING)
    @Column(columnDefinition = "VARCHAR(20) DEFAULT 'AVAILABLE'")
    private AvailabilityStatus availabilityStatus = AvailabilityStatus.AVAILABLE;
    
    @Column(precision = 3, scale = 2, columnDefinition = "DECIMAL(3,2) DEFAULT 0.00")
    @DecimalMin("0.0")
    @DecimalMax("5.0")
    private Double avgRating = 0.00;
    
    @Column(columnDefinition = "INT DEFAULT 0")
    private Integer totalCompleted = 0;
    
    @Column(columnDefinition = "INT DEFAULT 0")
    private Integer totalRatings = 0;
    
    @Column(columnDefinition = "INT DEFAULT 3")
    @Min(1)
    @Max(10)
    private Integer maxAssignments = 3;
    
    @Column(columnDefinition = "INT DEFAULT 0")
    private Integer currentAssignments = 0;
    
    @Column(columnDefinition = "BOOLEAN DEFAULT FALSE")
    private Boolean verified = false;
    
    @Column
    private LocalDateTime verificationDate;
    
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();
    
    @Column(nullable = false)
    private LocalDateTime updatedAt = LocalDateTime.now();
    
    @ManyToMany(fetch = FetchType.LAZY, cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @JoinTable(
        name = "volunteer_profile_skills",
        joinColumns = @JoinColumn(name = "volunteer_id"),
        inverseJoinColumns = @JoinColumn(name = "skill_id")
    )
    private Set<VolunteerSkill> skills = new HashSet<>();
    
    @OneToMany(mappedBy = "volunteer")
    private List<ProblemAssignment> assignments = new ArrayList<>();
    
    public enum AvailabilityStatus {
        AVAILABLE("Available to take work"),
        BUSY("Currently busy"),
        ON_LEAVE("On leave");
        
        private final String description;
        
        AvailabilityStatus(String description) {
            this.description = description;
        }
        
        public String getDescription() {
            return description;
        }
    }
    
    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }
    
    public boolean canTakeMoreAssignments() {
        return this.currentAssignments < this.maxAssignments && 
               this.availabilityStatus == AvailabilityStatus.AVAILABLE;
    }
    
    public void addAssignment() {
        this.currentAssignments++;
    }
    
    public void removeAssignment() {
        if (this.currentAssignments > 0) {
            this.currentAssignments--;
        }
    }
    
    public void addRating(Integer rating) {
        double newRating = ((this.avgRating * this.totalRatings) + rating) / (this.totalRatings + 1);
        this.avgRating = Math.round(newRating * 100.0) / 100.0;
        this.totalRatings++;
    }
}

// ============= VolunteerSkill Entity =============
@Entity
@Table(name = "volunteer_skills")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
class VolunteerSkill {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    
    @Column(unique = true, nullable = false, length = 100)
    @NotBlank
    private String name;
    
    @Column(length = 500)
    private String description;
    
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();
    
    @ManyToMany(mappedBy = "skills")
    private Set<VolunteerProfile> volunteers = new HashSet<>();
}

// ============= ProblemAssignment Entity =============
@Entity
@Table(name = "problem_assignments")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
class ProblemAssignment {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "problem_id", nullable = false, unique = true)
    private Problem problem;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "volunteer_id", nullable = false)
    private VolunteerProfile volunteer;
    
    @Column(nullable = false, updatable = false)
    private LocalDateTime assignedAt = LocalDateTime.now();
    
    @Column
    private LocalDateTime startedAt;
    
    @Column
    private LocalDateTime completedAt;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AssignmentStatus status = AssignmentStatus.PENDING;
    
    @Column(length = 500)
    private String completionPhotoUrl;
    
    @Column(length = 1000)
    private String completionNotes;
    
    @Column(precision = 5, scale = 2)
    @DecimalMin("0.0")
    @DecimalMax("100.0")
    private Double matchScore = 0.00;
    
    public enum AssignmentStatus {
        PENDING("Waiting for volunteer response"),
        ACCEPTED("Volunteer accepted"),
        REJECTED("Volunteer rejected"),
        IN_PROGRESS("Work in progress"),
        COMPLETED("Work completed"),
        CANCELLED("Assignment cancelled");
        
        private final String description;
        
        AssignmentStatus(String description) {
            this.description = description;
        }
        
        public String getDescription() {
            return description;
        }
    }
    
    public void markAccepted() {
        this.status = AssignmentStatus.ACCEPTED;
    }
    
    public void markStarted() {
        this.status = AssignmentStatus.IN_PROGRESS;
        this.startedAt = LocalDateTime.now();
    }
    
    public void markCompleted(String photoUrl, String notes) {
        this.status = AssignmentStatus.COMPLETED;
        this.completedAt = LocalDateTime.now();
        this.completionPhotoUrl = photoUrl;
        this.completionNotes = notes;
    }
    
    public void markRejected() {
        this.status = AssignmentStatus.REJECTED;
    }
}

// ============= Badge Entity =============
@Entity
@Table(name = "badges")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
class Badge {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    
    @Column(unique = true, nullable = false, length = 100)
    @NotBlank
    private String name;
    
    @Column(length = 500)
    private String description;
    
    @Column(length = 300)
    private String iconUrl;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private CriteriaType criteriaType;
    
    @Column
    private Integer criteriaValue;
    
    @Column(columnDefinition = "INT DEFAULT 100")
    private Integer pointsReward = 100;
    
    @Column(length = 7)
    private String colorCode;
    
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();
    
    @ManyToMany(mappedBy = "badges")
    private Set<User> users = new HashSet<>();
    
    public enum CriteriaType {
        PROBLEMS_SOLVED("Problems solved"),
        PROBLEMS_REPORTED("Problems reported"),
        RATING("Rating achieved"),
        STREAK("Achievement streak"),
        CATEGORY_EXPERT("Category expert"),
        VOLUNTEER_MILESTONE("Volunteer milestone");
        
        private final String description;
        
        CriteriaType(String description) {
            this.description = description;
        }
        
        public String getDescription() {
            return description;
        }
    }
}
