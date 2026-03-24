package com.cps.dto;

import com.cps.model.Badge;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BadgeDTO {
    private Integer id;
    private String name;
    private String description;
    private String iconUrl;
    private String colorCode;
    private Integer pointsReward;
    
    public static BadgeDTO fromBadge(Badge badge) {
        return BadgeDTO.builder()
                .id(badge.getId())
                .name(badge.getName())
                .description(badge.getDescription())
                .iconUrl(badge.getIconUrl())
                .colorCode(badge.getColorCode())
                .pointsReward(badge.getPointsReward())
                .build();
    }
}

// ============= Volunteer DTOs =============
