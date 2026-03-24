package com.cps.dto;

import com.cps.model.Problem;
import lombok.*;
import java.time.LocalDateTime;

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
