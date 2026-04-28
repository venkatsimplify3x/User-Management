package com.user.management.dto;

import com.user.management.model.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class UpdateUserRequest {

    @Size(min = 1, message = "Full name cannot be blank")
    private String fullName;

    @Email(message = "Invalid email format")
    private String email;

    /** Omit or send null to keep existing password. */
    @Size(min = 8, message = "Password must be at least 8 characters")
    private String password;

    /** Only ADMIN can change a user's role. */
    private Role role;

    /** Only ADMIN can enable / disable accounts. */
    private Boolean enabled;

    /** Only ADMIN can lock / unlock accounts. */
    private Boolean accountNonLocked;
}
