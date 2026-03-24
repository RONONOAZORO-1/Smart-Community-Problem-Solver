package com.cps.model;

import lombok.*;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.time.LocalDateTime;
import java.util.*;

@Entity
@Table(name = "problem_assignments")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProblemAssignment {
    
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
    
    @Column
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
