package com.jobportal.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.jobportal.dto.JobResponse;
import com.jobportal.service.SavedJobService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/saved-jobs")
@RequiredArgsConstructor
@PreAuthorize("hasRole('CANDIDATE')")
public class SavedJobController {

    private final SavedJobService savedJobService;
    

    @PostMapping("/{jobId}")
    public ResponseEntity<Void> saveJob(
            @PathVariable Long jobId,
            @AuthenticationPrincipal(expression = "id") Long userId) {
        savedJobService.saveJob(userId, jobId);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @DeleteMapping("/{jobId}")
    public ResponseEntity<Void> unsaveJob(
            @PathVariable Long jobId,
            @AuthenticationPrincipal(expression = "id") Long userId) {
        savedJobService.unsaveJob(userId, jobId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping
    public List<JobResponse> getSavedJobs(@AuthenticationPrincipal(expression = "id") Long userId) {
        return savedJobService.getSavedJobs(userId);
    }
}