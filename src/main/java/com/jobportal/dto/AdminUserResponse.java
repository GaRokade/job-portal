package com.jobportal.dto;

import java.time.LocalDateTime;

import com.jobportal.entity.User;
import com.jobportal.enums.RecruiterStatus;
import com.jobportal.enums.RoleName;

public record AdminUserResponse(
        Long id,
        String fullName,
        String email,
        String phone,
        RoleName role,
        boolean enabled,
        RecruiterStatus recruiterStatus,
        String companyName,
        LocalDateTime createdAt) {

    public static AdminUserResponse from(User u) {
        return new AdminUserResponse(
                u.getId(), u.getFullName(), u.getEmail(), u.getPhone(),
                u.getRole().getName(), u.isEnabled(), u.getRecruiterStatus(),
                u.getCompany() == null ? null : u.getCompany().getName(),
                u.getCreatedAt());
    }
}