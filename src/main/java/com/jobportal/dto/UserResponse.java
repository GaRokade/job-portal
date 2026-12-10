package com.jobportal.dto;

import java.time.LocalDateTime;

import com.jobportal.entity.User;
import com.jobportal.enums.RecruiterStatus;
import com.jobportal.enums.RoleName;

public record UserResponse(
        Long id,
        String fullName,
        String email,
        String phone,
        RoleName role,
        RecruiterStatus recruiterStatus,
        Long companyId,
        String companyName,
        LocalDateTime createdAt) {

    public static UserResponse from(User user) {
        return new UserResponse(
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                user.getPhone(),
                user.getRole().getName(),
                user.getRecruiterStatus(),
                user.getCompany() == null ? null : user.getCompany().getId(),
                user.getCompany() == null ? null : user.getCompany().getName(),
                user.getCreatedAt());
    }
}