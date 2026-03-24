package com.cps.model;

import lombok.*;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.time.LocalDateTime;
import java.util.*;

@Entity
@Table(name = "volunteer_profiles")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class VolunteerProfile {
    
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
    
    @Column(columnDefinition = "DECIMAL(3,2) DEFAULT 0.00")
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
