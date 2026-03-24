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
