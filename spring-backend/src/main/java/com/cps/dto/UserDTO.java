package com.cps.dto;

import com.cps.model.User;
import lombok.*;
import java.util.Set;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserDTO {
    private Long id;
    private String email;
    private String fullName;
    private String phone;
    private String profilePhotoUrl;
    private String address;
    private Double latitude;
    private Double longitude;
    private Integer points;
    private Integer totalProblemsReported;
    private Integer totalProblemsSolved;
    private User.Role role;
    private Boolean isActive;
    private Set<BadgeDTO> badges;
    
    public static UserDTO fromUser(User user) {
        return UserDTO.builder()
                .id(user.getId())
                .email(user.getEmail())
                .fullName(user.getFullName())
                .phone(user.getPhone())
                .profilePhotoUrl(user.getProfilePhotoUrl())
                .address(user.getAddress())
                .latitude(user.getLatitude())
                .longitude(user.getLongitude())
                .points(user.getPoints())
                .totalProblemsReported(user.getTotalProblemsReported())
                .totalProblemsSolved(user.getTotalProblemsSolved())
                .role(user.getRole())
                .isActive(user.getIsActive())
                .build();
    }
}
