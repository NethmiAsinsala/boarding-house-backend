package com.bhms.dto;

import com.bhms.enums.RoleName;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record CreateUserRequest(
        @NotBlank(message = "Username is required.")
        @Pattern(
                regexp = "^[a-zA-Z0-9._-]+$",
                message = "Username may contain letters, numbers, dots, underscores and hyphens only."
        )
        @Size(min = 3, max = 50, message = "Username must contain 3 to 50 characters.")
        String username,

        @NotBlank(message = "Password is required.")
        @Size(min = 8, max = 72, message = "Password must contain 8 to 72 characters.")
        String password,

        @NotBlank(message = "Full name is required.")
        @Size(max = 100, message = "Full name cannot exceed 100 characters.")
        String fullName,

        @NotNull(message = "Role is required.")
        RoleName role
) {
}
