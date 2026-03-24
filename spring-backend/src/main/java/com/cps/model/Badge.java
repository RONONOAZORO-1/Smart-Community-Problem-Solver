package com.cps.model;

import lombok.*;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.time.LocalDateTime;
import java.util.*;

@Entity
@Table(name = "badges")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Badge {
    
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
