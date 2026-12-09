package com.jobportal.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.jobportal.dto.ApplicationResponse;
import com.jobportal.dto.ApplyRequest;
import com.jobportal.dto.StatusUpdateRequest;
import com.jobportal.service.ApplicationService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class ApplicationController {

    private final ApplicationService applicationService;

    @PostMapping("/jobs/{jobId}/apply")
    public ResponseEntity<ApplicationResponse> apply(
            @PathVariable Long jobId,
            @RequestHeader("X-User-Id") Long candidateId,
            @Valid @RequestBody ApplyRequest request) {
        ApplicationResponse saved = applicationService.apply(
                jobId, candidateId, request.resumeId(), request.coverLetter());
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    @GetMapping("/applications/my")
    public List<ApplicationResponse> myApplications(@RequestHeader("X-User-Id") Long candidateId) {
        return applicationService.getMyApplications(candidateId);
    }

    @GetMapping("/jobs/{jobId}/applications")
    public List<ApplicationResponse> applicantsForJob(
            @PathVariable Long jobId,
            @RequestHeader("X-User-Id") Long recruiterId) {
        return applicationService.getApplicationsForJob(jobId, recruiterId);
    }

    @PatchMapping("/applications/{id}/status")
    public ApplicationResponse updateStatus(
            @PathVariable Long id,
            @RequestHeader("X-User-Id") Long recruiterId,
            @Valid @RequestBody StatusUpdateRequest request) {
        return applicationService.updateStatus(id, recruiterId, request.status());
    }
}