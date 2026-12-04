package com.bhms.tenant;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record UpdateTenantProfileRequest(
        @NotBlank(message = "Phone number is required.")
        @Pattern(regexp = "[0-9+() -]{7,20}", message = "Phone number format is invalid.")
        String phoneNumber,

        @NotBlank(message = "Email is required.")
        @Email(message = "Email format is invalid.")
        @Size(max = 100, message = "Email must not exceed 100 characters.")
        String email,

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
