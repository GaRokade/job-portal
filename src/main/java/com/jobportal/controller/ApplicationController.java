package com.jobportal.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.jobportal.dto.ApplicationResponse;
import com.jobportal.dto.ApplyRequest;
import com.jobportal.dto.PageResponse;
import com.jobportal.dto.StatusUpdateRequest;
import com.jobportal.enums.ApplicationStatus;
import com.jobportal.service.ApplicationService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class ApplicationController {

    private final ApplicationService applicationService;

    @PreAuthorize("hasRole('CANDIDATE')")
    @PostMapping("/jobs/{jobId}/apply")
    public ResponseEntity<ApplicationResponse> apply(
            @PathVariable Long jobId,
            @AuthenticationPrincipal(expression = "id") Long candidateId,
            @Valid @RequestBody ApplyRequest request) {
        ApplicationResponse saved = applicationService.apply(
                jobId, candidateId, request.resumeId(), request.coverLetter());
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    @PreAuthorize("hasRole('CANDIDATE')")
    @GetMapping("/applications/my")
    public PageResponse<ApplicationResponse> myApplications(
            @AuthenticationPrincipal(expression = "id") Long candidateId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String direction) {
        return applicationService.getMyApplications(candidateId, page, size, sortBy, direction);
    }
    
    @PreAuthorize("hasRole('RECRUITER')")
    @GetMapping("/jobs/{jobId}/applications")
    public PageResponse<ApplicationResponse> applicantsForJob(
            @PathVariable Long jobId,
            @AuthenticationPrincipal(expression = "id") Long recruiterId,
            @RequestParam(required = false) ApplicationStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String direction) {
        return applicationService.getApplicationsForJob(jobId, recruiterId, status, page, size, sortBy, direction);
    }

    @PreAuthorize("hasRole('RECRUITER')")
    @PatchMapping("/applications/{id}/status")
    public ApplicationResponse updateStatus(
            @PathVariable Long id,
            @AuthenticationPrincipal(expression = "id") Long recruiterId,
            @Valid @RequestBody StatusUpdateRequest request) {
        return applicationService.updateStatus(id, recruiterId, request.status());
    }
}