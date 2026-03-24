package com.cps.model;

import lombok.*;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.time.LocalDateTime;
import java.util.*;

@Entity
@Table(name = "problem_categories")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProblemCategory {
    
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
