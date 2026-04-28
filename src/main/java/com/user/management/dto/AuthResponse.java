package com.user.management.dto;

import com.user.management.model.Role;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuthResponse {

    private String accessToken;
    private String tokenType = "Bearer";
    private long expiresIn;     // milliseconds

    private Long userId;
    private String username;
    private String email;
    private String fullName;
    private Role role;
}
