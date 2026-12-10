package com.jobportal.controller;

import java.util.List;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.jobportal.dto.AdminStatsResponse;
import com.jobportal.dto.AdminUserResponse;
import com.jobportal.dto.AuditLogResponse;
import com.jobportal.dto.JobResponse;
import com.jobportal.dto.ReasonRequest;
import com.jobportal.enums.JobStatus;
import com.jobportal.enums.RoleName;
import com.jobportal.service.AdminService;
import com.jobportal.service.AuditService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final AdminService adminService;
    private final AuditService auditService;

    // ----- users -----

    @GetMapping("/users")
    public List<AdminUserResponse> listUsers(
            @RequestParam(required = false) RoleName role,
            @RequestParam(required = false) Boolean enabled,
            @RequestParam(required = false) String keyword) {
        return adminService.listUsers(role, enabled, keyword);
    }

    @GetMapping("/users/{id}")
    public AdminUserResponse getUser(@PathVariable Long id) {
        return adminService.getUser(id);
    }

    @PatchMapping("/users/{id}/block")
    public AdminUserResponse blockUser(@PathVariable Long id,
                                       @AuthenticationPrincipal(expression = "id") Long adminId) {
        return adminService.blockUser(adminId, id);
    }

    @PatchMapping("/users/{id}/unblock")
    public AdminUserResponse unblockUser(@PathVariable Long id,
                                         @AuthenticationPrincipal(expression = "id") Long adminId) {
        return adminService.unblockUser(adminId, id);
    }

    // ----- recruiter approval -----

    @GetMapping("/recruiters/pending")
    public List<AdminUserResponse> pendingRecruiters() {
        return adminService.getPendingRecruiters();
    }

    @PatchMapping("/recruiters/{id}/approve")
    public AdminUserResponse approve(@PathVariable Long id,
                                     @AuthenticationPrincipal(expression = "id") Long adminId) {
        return adminService.approveRecruiter(adminId, id);
    }

    @PatchMapping("/recruiters/{id}/reject")
    public AdminUserResponse reject(@PathVariable Long id,
                                    @AuthenticationPrincipal(expression = "id") Long adminId,
                                    @Valid @RequestBody(required = false) ReasonRequest body) {
        return adminService.rejectRecruiter(adminId, id, body == null ? null : body.reason());
    }

    // ----- job moderation -----

    @GetMapping("/jobs")
    public List<JobResponse> listJobs(@RequestParam(required = false) JobStatus status) {
        return adminService.listJobs(status);
    }

    @PatchMapping("/jobs/{id}/close")
    public JobResponse closeJob(@PathVariable Long id,
                                @AuthenticationPrincipal(expression = "id") Long adminId) {
        return adminService.closeJob(adminId, id);
    }

    @PatchMapping("/jobs/{id}/reopen")
    public JobResponse reopenJob(@PathVariable Long id,
                                 @AuthenticationPrincipal(expression = "id") Long adminId) {
        return adminService.reopenJob(adminId, id);
    }

    // ----- monitoring -----

    @GetMapping("/stats")
    public AdminStatsResponse stats() {
        return adminService.getStats();
    }

    @GetMapping("/audit-logs")
    public List<AuditLogResponse> auditLogs() {
        return auditService.latest();
    }
}