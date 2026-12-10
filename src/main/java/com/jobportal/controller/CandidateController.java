package com.jobportal.controller;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.jobportal.dto.CandidateDashboardResponse;
import com.jobportal.dto.CandidateProfileRequest;
import com.jobportal.dto.CandidateProfileResponse;
import com.jobportal.service.CandidateService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/candidate")
@RequiredArgsConstructor
@PreAuthorize("hasRole('CANDIDATE')")
public class CandidateController {

    private final CandidateService candidateService;

    @GetMapping("/profile")
    public CandidateProfileResponse getProfile(@AuthenticationPrincipal(expression = "id") Long userId) {
        return candidateService.getProfile(userId);
    }

    @PutMapping("/profile")
    public CandidateProfileResponse updateProfile(
            @AuthenticationPrincipal(expression = "id") Long userId,
            @Valid @RequestBody CandidateProfileRequest request) {
        return candidateService.updateProfile(userId, request);
    }

    @GetMapping("/dashboard")
    public CandidateDashboardResponse getDashboard(@AuthenticationPrincipal(expression = "id") Long userId) {
        return candidateService.getDashboard(userId);
    }
}