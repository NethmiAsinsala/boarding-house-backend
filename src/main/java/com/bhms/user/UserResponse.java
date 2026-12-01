package com.bhms.user;

import java.time.LocalDateTime;

public record UserResponse(
        Long id,
        String username,
        String fullName,
        RoleName role,
        boolean active,
        LocalDateTime createdAt
) {
    public static UserResponse from(UserAccount userAccount) {
        return new UserResponse(
                userAccount.getId(),
                userAccount.getUsername(),
                userAccount.getFullName(),
                userAccount.getRole(),
                userAccount.isActive(),
                userAccount.getCreatedAt()
        );
    }
}
