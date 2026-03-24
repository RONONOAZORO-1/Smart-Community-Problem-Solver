package com.cps.dto;

import com.cps.model.VolunteerProfile;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class VolunteerRegistrationRequest {
    private String bio;
    private Integer yearsExperience;
    private Integer maxAssignments;
}

// ============= Utility Classes =============
