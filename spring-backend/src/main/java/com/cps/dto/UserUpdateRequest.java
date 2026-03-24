package com.cps.dto;

import com.cps.model.User;
import lombok.*;
import java.util.Set;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserUpdateRequest {
    private String fullName;
    private String phone;
    private String address;
    private Double latitude;
    private Double longitude;
    private String profilePhotoUrl;
}

// ============= Problem DTOs =============
