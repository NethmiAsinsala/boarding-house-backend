package com.bhms.dto;

import com.bhms.entity.TenantProfile;
import com.bhms.enums.Gender;
import java.time.LocalDate;

public record TenantProfileResponse(
        Long id,
        Long userAccountId,
        String username,
        String fullName,
        String nationalId,
        String phoneNumber,
        String email,
        LocalDate dateOfBirth,
        Gender gender,
        String address,
        String emergencyContactName,
        String emergencyContactPhone
) {
    public static TenantProfileResponse from(TenantProfile profile) {
        return new TenantProfileResponse(
                profile.getId(),
                profile.getUserAccount().getId(),
                profile.getUserAccount().getUsername(),
                profile.getUserAccount().getFullName(),
                profile.getNationalId(),
                profile.getPhoneNumber(),
                profile.getEmail(),
                profile.getDateOfBirth(),
                profile.getGender(),
                profile.getAddress(),
                profile.getEmergencyContactName(),
                profile.getEmergencyContactPhone()
        );
    }
}
