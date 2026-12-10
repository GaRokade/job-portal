package com.jobportal.controller;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.jobportal.dto.ApplicantDetailResponse;
import com.jobportal.dto.CompanyRequest;
import com.jobportal.dto.CompanyResponse;
import com.jobportal.dto.RecruiterDashboardResponse;
import com.jobportal.service.RecruiterService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/recruiter")
@RequiredArgsConstructor
@PreAuthorize("hasRole('RECRUITER')")
public class RecruiterController {

    private final RecruiterService recruiterService;

    @GetMapping("/company")
    public CompanyResponse getCompany(@AuthenticationPrincipal(expression = "id") Long recruiterId) {
        return recruiterService.getCompany(recruiterId);
    }

    @PutMapping("/company")
    public CompanyResponse updateCompany(
            @AuthenticationPrincipal(expression = "id") Long recruiterId,
            @Valid @RequestBody CompanyRequest request) {
        return recruiterService.updateCompany(recruiterId, request);
    }

    @GetMapping("/dashboard")
    public RecruiterDashboardResponse getDashboard(@AuthenticationPrincipal(expression = "id") Long recruiterId) {
        return recruiterService.getDashboard(recruiterId);
    }

    @GetMapping("/applications/{id}")
    public ApplicantDetailResponse getApplicantDetail(
            @PathVariable Long id,
            @AuthenticationPrincipal(expression = "id") Long recruiterId) {
        return recruiterService.getApplicantDetail(id, recruiterId);
    }
}