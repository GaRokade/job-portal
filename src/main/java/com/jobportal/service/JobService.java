package com.jobportal.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.jobportal.dto.JobRequest;
import com.jobportal.dto.JobResponse;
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
    public List<JobResponse> getJobsByRecruiter(Long recruiterId) {
        return jobRepository.findByPostedById(recruiterId).stream()
                .map(JobResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<JobResponse> searchOpenJobs(String keyword, String location) {
        return jobRepository.searchJobs(JobStatus.OPEN, blankToNull(keyword), blankToNull(location)).stream()
                .map(JobResponse::from)
                .toList();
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

    private String blankToNull(String value) {
        return (value == null || value.isBlank()) ? null : value.trim();
    }
}