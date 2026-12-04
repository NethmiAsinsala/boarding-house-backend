package com.bhms.dto;

import com.bhms.enums.Gender;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

public record RegisterTenantRequest(
        @NotBlank(message = "Username is required.")
        @Size(min = 3, max = 50, message = "Username must contain 3 to 50 characters.")
        String username,

        @NotBlank(message = "Password is required.")
        @Size(min = 8, max = 72, message = "Password must contain 8 to 72 characters.")
        String password,

        @NotBlank(message = "Full name is required.")
        @Size(max = 100, message = "Full name must not exceed 100 characters.")
        String fullName,

        @NotBlank(message = "National ID is required.")
        @Pattern(
                regexp = "([0-9]{9}[VvXx]|[0-9]{12})",
                message = "National ID must use the 10-character or 12-digit Sri Lankan format."
        )
        String nationalId,

        @NotBlank(message = "Phone number is required.")
        @Pattern(regexp = "[0-9+() -]{7,20}", message = "Phone number format is invalid.")
        String phoneNumber,

        @NotBlank(message = "Email is required.")
        @Email(message = "Email format is invalid.")
        @Size(max = 100, message = "Email must not exceed 100 characters.")
        String email,

        @NotNull(message = "Date of birth is required.")
        @Past(message = "Date of birth must be in the past.")
        LocalDate dateOfBirth,

        @NotNull(message = "Gender is required.")
        Gender gender,

        @NotBlank(message = "Address is required.")
        @Size(max = 300, message = "Address must not exceed 300 characters.")
        String address,

        @NotBlank(message = "Emergency contact name is required.")
        @Size(max = 100, message = "Emergency contact name must not exceed 100 characters.")
        String emergencyContactName,

        @NotBlank(message = "Emergency contact phone is required.")
        @Pattern(regexp = "[0-9+() -]{7,20}", message = "Emergency contact phone format is invalid.")
        String emergencyContactPhone
) {
}
