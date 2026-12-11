package com.jobportal.service;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.jobportal.dto.ApplicantDetailResponse;
import com.jobportal.dto.ApplicantDetailResponse.CandidateInfo;
import com.jobportal.dto.ApplicantDetailResponse.ResumeInfo;
import com.jobportal.dto.CompanyRequest;
import com.jobportal.dto.CompanyResponse;
import com.jobportal.dto.JobApplicationStats;
import com.jobportal.dto.RecruiterDashboardResponse;
import com.jobportal.entity.Application;
import com.jobportal.entity.CandidateProfile;
import com.jobportal.entity.Company;
import com.jobportal.entity.Job;
import com.jobportal.entity.Resume;
import com.jobportal.entity.Skill;
import com.jobportal.entity.User;
import com.jobportal.enums.ApplicationStatus;
import com.jobportal.enums.JobStatus;
import com.jobportal.exception.DuplicateResourceException;
import com.jobportal.exception.ForbiddenActionException;
import com.jobportal.exception.ResourceNotFoundException;
import com.jobportal.repository.ApplicationRepository;
import com.jobportal.repository.CandidateProfileRepository;
import com.jobportal.repository.CompanyRepository;
import com.jobportal.repository.JobRepository;
import com.jobportal.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class RecruiterService {

    private static final int TOP_JOBS_LIMIT = 10;

    private final UserRepository userRepository;
    private final CompanyRepository companyRepository;
    private final JobRepository jobRepository;
    private final ApplicationRepository applicationRepository;
    private final CandidateProfileRepository profileRepository;

    // ---------- company profile ----------

    @Transactional(readOnly = true)
    public CompanyResponse getCompany(Long recruiterId) {
        return CompanyResponse.from(getCompanyOf(recruiterId));
    }

    @Transactional
    public CompanyResponse updateCompany(Long recruiterId, CompanyRequest r) {
        Company company = getCompanyOf(recruiterId);
        String newName = r.name().trim();

        // Renaming to another company's name is a conflict. A case-only change of our own name is fine.
        if (!company.getName().equalsIgnoreCase(newName)
                && companyRepository.existsByNameIgnoreCase(newName)) {
            throw new DuplicateResourceException("A company with this name already exists");
        }

        company.setName(newName);           // managed entity: dirty checking saves at commit
        company.setDescription(r.description());
        company.setWebsite(r.website());
        company.setLocation(r.location());
        company.setIndustry(r.industry());
        company.setLogoUrl(r.logoUrl());
        return CompanyResponse.from(company);
    }

    // ---------- analytics ----------

    @Transactional(readOnly = true)
    public RecruiterDashboardResponse getDashboard(Long recruiterId) {
        long totalJobs = jobRepository.countByPostedById(recruiterId);
        long openJobs = jobRepository.countByPostedByIdAndStatus(recruiterId, JobStatus.OPEN);

        Map<ApplicationStatus, Long> byStatus = new EnumMap<>(ApplicationStatus.class);
        for (ApplicationStatus status : ApplicationStatus.values()) {
            byStatus.put(status, 0L);
        }
        for (Object[] row : applicationRepository.countByStatusForRecruiter(recruiterId)) {
            byStatus.put((ApplicationStatus) row[0], (Long) row[1]);
        }
        long totalApplications = byStatus.values().stream().mapToLong(Long::longValue).sum();

        List<JobApplicationStats> topJobs = jobRepository.findJobStatsByRecruiter(recruiterId).stream()
                .limit(TOP_JOBS_LIMIT)
                .toList();

        return new RecruiterDashboardResponse(
                totalJobs, openJobs, totalJobs - openJobs, totalApplications, byStatus, topJobs);
    }

    // ---------- applicant detail ----------

    @Transactional(readOnly = true)
    public ApplicantDetailResponse getApplicantDetail(Long applicationId, Long recruiterId) {
        Application application = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new ResourceNotFoundException("Application not found with id " + applicationId));

        Job job = application.getJob();
        if (!job.getPostedBy().getId().equals(recruiterId)) {
            throw new ForbiddenActionException("You can only view applicants for your own jobs");
        }

        User candidate = application.getCandidate();
        CandidateProfile profile = profileRepository.findByUserId(candidate.getId()).orElse(null);

        Set<String> candidateSkills = candidate.getSkills().stream()
                .map(Skill::getName).collect(Collectors.toSet());
        Set<String> candidateSkillsLower = candidateSkills.stream()
                .map(String::toLowerCase).collect(Collectors.toSet());

        List<String> matched = job.getRequiredSkills().stream()
                .map(Skill::getName)
                .filter(name -> candidateSkillsLower.contains(name.toLowerCase()))
                .sorted().toList();
        List<String> missing = job.getRequiredSkills().stream()
                .map(Skill::getName)
                .filter(name -> !candidateSkillsLower.contains(name.toLowerCase()))
                .sorted().toList();

        Resume resume = application.getResume();

        return new ApplicantDetailResponse(
                application.getId(),
                application.getStatus(),
                application.getCoverLetter(),
                application.getCreatedAt(),
                job.getId(),
                job.getTitle(),
                new CandidateInfo(
                        candidate.getId(),
                        candidate.getFullName(),
                        candidate.getEmail(),
                        candidate.getPhone(),
                        profile == null ? null : profile.getHeadline(),
                        profile == null ? null : profile.getSummary(),
                        profile == null ? null : profile.getLocation(),
                        profile == null ? null : profile.getTotalExperienceYears(),
                        profile == null ? null : profile.getCurrentCompany(),
                        profile == null ? null : profile.getExpectedSalary(),
                        profile == null ? null : profile.getLinkedinUrl(),
                        candidateSkills),
                new ResumeInfo(resume.getId(), resume.getOriginalFileName(),
                        resume.getFileType(), resume.getFileSize(),
                        "/api/resumes/" + resume.getId() + "/download"),
                matched,
                missing);
    }

    // ---------- helper ----------

    private Company getCompanyOf(Long recruiterId) {
        User recruiter = userRepository.findById(recruiterId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id " + recruiterId));
        Company company = recruiter.getCompany();
        if (company == null) {
            throw new ResourceNotFoundException("No company profile is linked to this account");
        }
        return company;
    }
}