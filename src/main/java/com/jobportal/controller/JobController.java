package com.jobportal.controller;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.jobportal.dto.JobRequest;
import com.jobportal.dto.JobResponse;
import com.jobportal.dto.JobSearchCriteria;
import com.jobportal.dto.PageResponse;
import com.jobportal.enums.JobStatus;
import com.jobportal.enums.JobType;
import com.jobportal.service.JobService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/jobs")
@RequiredArgsConstructor
public class JobController {

    private final JobService jobService;
    @PreAuthorize("hasRole('RECRUITER')")
    @PostMapping
    public ResponseEntity<JobResponse> createJob(
    		@AuthenticationPrincipal(expression = "id") Long userId,
            @Valid @RequestBody JobRequest request) {
        JobResponse created = jobService.createJob(request, userId);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @GetMapping
    public PageResponse<JobResponse> searchJobs(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String location,
            @RequestParam(required = false) JobType jobType,
            @RequestParam(required = false) Integer experience,
            @RequestParam(required = false) BigDecimal minSalary,
            @RequestParam(required = false) List<String> skills,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String direction) {
        JobSearchCriteria criteria =
                new JobSearchCriteria(keyword, location, jobType, experience, minSalary, skills);
        return jobService.searchOpenJobs(criteria, page, size, sortBy, direction);
    }

    @PreAuthorize("hasRole('RECRUITER')")
    @GetMapping("/my")
    public PageResponse<JobResponse> getMyJobs(
            @AuthenticationPrincipal(expression = "id") Long userId,
            @RequestParam(required = false) JobStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String direction) {
        return jobService.getJobsByRecruiter(userId, status, page, size, sortBy, direction);
    }

    @GetMapping("/{id}")
    public JobResponse getJob(@PathVariable Long id) {
        return jobService.getJobById(id);
    }
    @PreAuthorize("hasRole('RECRUITER')")
    @PutMapping("/{id}")
    public JobResponse updateJob(
            @PathVariable Long id,
            @AuthenticationPrincipal(expression = "id") Long userId,
            @Valid @RequestBody JobRequest request) {
        return jobService.updateJob(id, userId, request);
    }
    @PreAuthorize("hasRole('RECRUITER')")
    @PatchMapping("/{id}/close")
    public ResponseEntity<Void> closeJob(
            @PathVariable Long id,
            @AuthenticationPrincipal(expression = "id") Long userId) {
        jobService.closeJob(id, userId);
        return ResponseEntity.noContent().build();
    }

    @PreAuthorize("hasRole('RECRUITER')")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteJob(
            @PathVariable Long id,
            @AuthenticationPrincipal(expression = "id") Long userId) {
        jobService.deleteJob(id, userId);
        return ResponseEntity.noContent().build();
    }
}