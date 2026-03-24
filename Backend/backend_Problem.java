package com.cps.model;

import lombok.*;
import javax.persistence.*;
import javax.validation.constraints.*;
import java.time.LocalDateTime;

/**
 * Problem Entity - Represents a reported community problem
 * Can be a pothole, water leak, waste, etc.
 */
@Entity
@Table(name = "problems", indexes = {
    @Index(name = "idx_status", columnList = "status"),
    @Index(name = "idx_reported_by", columnList = "reported_by_id"),
    @Index(name = "idx_severity", columnList = "severity"),
    @Index(name = "idx_category", columnList = "category_id"),
    @Index(name = "idx_location", columnList = "latitude,longitude"),
    @Index(name = "idx_created_at", columnList = "created_at")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Problem {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reported_by_id", nullable = false)
    private User reportedBy;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id", nullable = false)
    private ProblemCategory category;
    
    @Column(nullable = false, length = 255)
    @NotBlank(message = "Title is required")
    @Size(min = 5, max = 255, message = "Title must be between 5 and 255 characters")
    private String title;
    
    @Column(columnDefinition = "LONGTEXT")
    @Size(max = 5000, message = "Description must not exceed 5000 characters")
    private String description;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Severity severity = Severity.MEDIUM;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Status status = Status.REPORTED;
    
    @Column(length = 500)
    private String photoUrl;
    
    @Column(nullable = false, length = 500)
    @NotBlank(message = "Address is required")
    private String address;
    
    @Column(nullable = false, precision = 10, scale = 8)
    @NotNull(message = "Latitude is required")
    @DecimalMin("-90.0")
    @DecimalMax("90.0")
    private Double latitude;
    
    @Column(nullable = false, precision = 11, scale = 8)
    @NotNull(message = "Longitude is required")
    @DecimalMin("-180.0")
    @DecimalMax("180.0")
    private Double longitude;
    
    @Column(nullable = false, columnDefinition = "INT DEFAULT 0")
    private Integer viewCount = 0;
    
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();
    
    @Column(nullable = false)
    private LocalDateTime updatedAt = LocalDateTime.now();
    
    @Column
    private LocalDateTime resolvedAt;
    
    @Column(length = 500)
    private String rejectionReason;
    
    // Relationships
    @OneToOne(mappedBy = "problem", cascade = CascadeType.ALL, orphanRemoval = true)
    private ProblemAssignment assignment;
    
    // Enums
    public enum Severity {
        LOW(1, "Low"),
        MEDIUM(2, "Medium"),
        HIGH(3, "High"),
        CRITICAL(4, "Critical");
        
        private final int level;
        private final String displayName;
        
        Severity(int level, String displayName) {
            this.level = level;
            this.displayName = displayName;
        }
        
        public int getLevel() {
            return level;
        }
        
        public String getDisplayName() {
            return displayName;
        }
    }
    
    public enum Status {
        REPORTED("Reported", "Problem just reported"),
        IN_PROGRESS("In Progress", "Volunteer is working on it"),
        RESOLVED("Resolved", "Problem has been fixed"),
        CLOSED("Closed", "Problem is closed"),
        REJECTED("Rejected", "Problem was rejected");
        
        private final String displayName;
        private final String description;
        
        Status(String displayName, String description) {
            this.displayName = displayName;
            this.description = description;
        }
        
        public String getDisplayName() {
            return displayName;
        }
        
        public String getDescription() {
            return description;
        }
    }
    
    // Helper Methods
    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }
    
    public void incrementViewCount() {
        this.viewCount++;
    }
    
    public void markAsResolved() {
        this.status = Status.RESOLVED;
        this.resolvedAt = LocalDateTime.now();
    }
    
    public void markAsInProgress() {
        this.status = Status.IN_PROGRESS;
    }
    
    public void markAsRejected(String reason) {
        this.status = Status.REJECTED;
        this.rejectionReason = reason;
    }
    
    public boolean isAssigned() {
        return this.assignment != null;
    }
    
    public boolean canBeAssigned() {
        return this.status == Status.REPORTED && !isAssigned();
    }
    
    public double calculateDistanceTo(Double lat, Double lon) {
        final int EARTH_RADIUS = 6371; // Radius of the earth in km
        double latDistance = Math.toRadians(lat - this.latitude);
        double lonDistance = Math.toRadians(lon - this.longitude);
        double a = Math.sin(latDistance / 2) * Math.sin(latDistance / 2)
                + Math.cos(Math.toRadians(this.latitude)) * Math.cos(Math.toRadians(lat))
                * Math.sin(lonDistance / 2) * Math.sin(lonDistance / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        double distance = EARTH_RADIUS * c;
        return distance;
    }
}
