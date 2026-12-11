package com.jobportal.service;

import java.util.List;
import java.util.Set;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.jobportal.dto.JobRequest;
import com.jobportal.dto.JobResponse;
import com.jobportal.dto.JobSearchCriteria;
import com.jobportal.dto.PageResponse;
import com.jobportal.entity.Job;
import com.jobportal.entity.User;
import com.jobportal.enums.JobStatus;
import com.jobportal.enums.RecruiterStatus;
import com.jobportal.enums.RoleName;
import com.jobportal.exception.BusinessRuleException;
import com.jobportal.exception.ForbiddenActionException;
import com.jobportal.exception.ResourceNotFoundException;
import com.jobportal.repository.ApplicationRepository;
import com.jobportal.repository.JobRepository;
import com.jobportal.repository.UserRepository;
import com.jobportal.specification.JobSpecifications;
import com.jobportal.util.PageRequests;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class JobService {

    private final JobRepository jobRepository;
    private final UserRepository userRepository;
    private final ApplicationRepository applicationRepository;
    private final SkillService skillService;

    @Transactional
    public JobResponse createJob(JobRequest request, Long recruiterId) {
        User recruiter = userRepository.findById(recruiterId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id " + recruiterId));

        if (recruiter.getRole().getName() != RoleName.ROLE_RECRUITER) {
            throw new ForbiddenActionException("Only recruiters can post jobs");
            
        }
        if (recruiter.getRecruiterStatus() == RecruiterStatus.PENDING) {
            throw new ForbiddenActionException("Your recruiter account is awaiting admin approval");
        }
        if (recruiter.getRecruiterStatus() != RecruiterStatus.APPROVED) {
            throw new ForbiddenActionException("Your recruiter account is not approved. Contact support");
        }
        if (recruiter.getCompany() == null) {
            throw new BusinessRuleException("Create your company profile before posting a job");
        }
        validateRanges(request);

        Job job = new Job();
        copyFields(job, request);
        job.setPostedBy(recruiter);
        job.setCompany(recruiter.getCompany());
        job.setStatus(JobStatus.OPEN);
        return JobResponse.from(jobRepository.save(job));
    }

    @Transactional
    public JobResponse updateJob(Long jobId, Long recruiterId, JobRequest request) {
        Job job = getOwnedJob(jobId, recruiterId);
        validateRanges(request);
        copyFields(job, request);   // dirty checking saves at commit
        return JobResponse.from(job);
    }

    @Transactional
    public void closeJob(Long jobId, Long recruiterId) {
        Job job = getOwnedJob(jobId, recruiterId);
        job.setStatus(JobStatus.CLOSED);
    }

    @Transactional
    public void deleteJob(Long jobId, Long recruiterId) {
        Job job = getOwnedJob(jobId, recruiterId);
        if (applicationRepository.countByJobId(jobId) > 0) {
            throw new BusinessRuleException("This job has applications. Close it instead of deleting it");
        }
        jobRepository.delete(job);
    }

    @Transactional(readOnly = true)
    public JobResponse getJobById(Long jobId) {
        Job job = jobRepository.findByIdWithCompany(jobId)
                .orElseThrow(() -> new ResourceNotFoundException("Job not found with id " + jobId));
        return JobResponse.from(job);
    }

    @Transactional(readOnly = true)
    public PageResponse<JobResponse> getJobsByRecruiter(Long recruiterId, JobStatus status,
                                                        int page, int size, String sortBy, String direction) {
        Pageable pageable = PageRequests.of(page, size, sortBy, direction, SORT_FIELDS);

        Specification<Job> spec = JobSpecifications.postedBy(recruiterId);
        if (status != null) {
            spec = spec.and(JobSpecifications.hasStatus(status));
        }
        return PageResponse.from(jobRepository.findAll(spec, pageable), JobResponse::from);
    }

    @Transactional(readOnly = true)
    public PageResponse<JobResponse> searchOpenJobs(JobSearchCriteria c,
                                                    int page, int size, String sortBy, String direction) {
        validate(c);
        Pageable pageable = PageRequests.of(page, size, sortBy, direction, SORT_FIELDS);

        Specification<Job> spec = JobSpecifications.hasStatus(JobStatus.OPEN)
                .and(JobSpecifications.notExpired());
        if (hasText(c.keyword())) {
            spec = spec.and(JobSpecifications.keywordMatches(c.keyword()));
        }
        if (hasText(c.location())) {
            spec = spec.and(JobSpecifications.locationContains(c.location()));
        }
        if (c.jobType() != null) {
            spec = spec.and(JobSpecifications.hasJobType(c.jobType()));
        }
        if (c.experience() != null) {
            spec = spec.and(JobSpecifications.suitableForExperience(c.experience()));
        }
        if (c.minSalary() != null) {
            spec = spec.and(JobSpecifications.paysAtLeast(c.minSalary()));
        }
        if (c.skills() != null && !c.skills().isEmpty()) {
            spec = spec.and(JobSpecifications.requiresAnySkill(c.skills()));
        }
        return PageResponse.from(jobRepository.findAll(spec, pageable), JobResponse::from);
    }

    // ---------- private helpers ----------

    private Job getOwnedJob(Long jobId, Long recruiterId) {
        Job job = jobRepository.findById(jobId)
                .orElseThrow(() -> new ResourceNotFoundException("Job not found with id " + jobId));
        if (!job.getPostedBy().getId().equals(recruiterId)) {
            throw new ForbiddenActionException("You can only modify your own jobs");
        }
        return job;
    }

    /** Copies the editable fields from the request onto the entity (used by create and update). */
    private void copyFields(Job job, JobRequest r) {
        job.setTitle(r.title().trim());
        job.setDescription(r.description().trim());
        job.setLocation(r.location().trim());
        job.setJobType(r.jobType());
        job.setMinExperience(r.minExperience());
        job.setMaxExperience(r.maxExperience());
        job.setMinSalary(r.minSalary());
        job.setMaxSalary(r.maxSalary());
        job.setApplicationDeadline(r.applicationDeadline());
        job.setRequiredSkills(skillService.findOrCreateSkills(r.skills()));
    }

    private void validateRanges(JobRequest r) {
        if (r.minSalary() != null && r.maxSalary() != null
                && r.minSalary().compareTo(r.maxSalary()) > 0) {
            throw new BusinessRuleException("Minimum salary cannot be greater than maximum salary");
        }
        if (r.minExperience() != null && r.maxExperience() != null
                && r.minExperience() > r.maxExperience()) {
            throw new BusinessRuleException("Minimum experience cannot be greater than maximum experience");
        }
    }

    
    public static final Set<String> SORT_FIELDS =
            Set.of("createdAt", "title", "minSalary", "maxSalary", "applicationDeadline");
    
    private void validate(JobSearchCriteria c) {
        if (c.keyword() != null && c.keyword().length() > 100) {
            throw new BusinessRuleException("Keyword must be at most 100 characters");
        }
        if (c.location() != null && c.location().length() > 100) {
            throw new BusinessRuleException("Location must be at most 100 characters");
        }
        if (c.experience() != null && (c.experience() < 0 || c.experience() > 50)) {
            throw new BusinessRuleException("Experience must be between 0 and 50");
        }
        if (c.minSalary() != null && c.minSalary().signum() < 0) {
            throw new BusinessRuleException("Minimum salary cannot be negative");
        }
        if (c.skills() != null && c.skills().size() > 10) {
            throw new BusinessRuleException("You can filter by at most 10 skills");
        }
    }

    private boolean hasText(String value) {
        return value != null && !value.isBlank();
    }
}