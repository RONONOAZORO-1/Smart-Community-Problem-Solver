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
