package com.jobportal.service;

import java.util.List;
import java.util.Set;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.jobportal.entity.Job;
import com.jobportal.entity.User;
import com.jobportal.enums.JobStatus;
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

    
    public  JobService(
            JobRepository jobRepository,
            UserRepository userRepository,
            ApplicationRepository applicationRepository,
            SkillService skillService) {

        this.jobRepository = jobRepository;
        this.userRepository = userRepository;
        this.applicationRepository = applicationRepository;
        this.skillService = skillService;
    }
    @Transactional
    public Job createJob(Job job, Long recruiterId, Set<String> skillNames) {
        User recruiter = userRepository.findById(recruiterId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id " + recruiterId));

        if (recruiter.getRole().getName() != RoleName.ROLE_RECRUITER) {
            throw new ForbiddenActionException("Only recruiters can post jobs");
        }
        if (recruiter.getCompany() == null) {
            throw new BusinessRuleException("Create your company profile before posting a job");
        }
        validateRanges(job);

        job.setPostedBy(recruiter);
        job.setCompany(recruiter.getCompany());
        job.setStatus(JobStatus.OPEN);
        job.setRequiredSkills(skillService.findOrCreateSkills(skillNames));
        return jobRepository.save(job);
    }

    @Transactional
    public Job updateJob(Long jobId, Long recruiterId, Job updated, Set<String> skillNames) {
        Job job = getOwnedJob(jobId, recruiterId);
        validateRanges(updated);

        job.setTitle(updated.getTitle());
        job.setDescription(updated.getDescription());
        job.setLocation(updated.getLocation());
        job.setJobType(updated.getJobType());
        job.setMinExperience(updated.getMinExperience());
        job.setMaxExperience(updated.getMaxExperience());
        job.setMinSalary(updated.getMinSalary());
        job.setMaxSalary(updated.getMaxSalary());
        job.setApplicationDeadline(updated.getApplicationDeadline());
        job.setRequiredSkills(skillService.findOrCreateSkills(skillNames));
        return job;   // dirty checking saves the changes at commit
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
    public Job getJobById(Long jobId) {
        return jobRepository.findByIdWithCompany(jobId)
                .orElseThrow(() -> new ResourceNotFoundException("Job not found with id " + jobId));
    }

    @Transactional(readOnly = true)
    public List<Job> getJobsByRecruiter(Long recruiterId) {
        return jobRepository.findByPostedById(recruiterId);
    }

    @Transactional(readOnly = true)
    public List<Job> searchOpenJobs(String keyword, String location) {
        return jobRepository.searchJobs(JobStatus.OPEN, blankToNull(keyword), blankToNull(location));
    }

    // ---------- private helpers ----------

    /** Loads a job and makes sure this recruiter owns it. */
    private Job getOwnedJob(Long jobId, Long recruiterId) {
        Job job = jobRepository.findById(jobId)
                .orElseThrow(() -> new ResourceNotFoundException("Job not found with id " + jobId));
        if (!job.getPostedBy().getId().equals(recruiterId)) {
            throw new ForbiddenActionException("You can only modify your own jobs");
        }
        return job;
    }

    private void validateRanges(Job job) {
        if (job.getMinSalary() != null && job.getMaxSalary() != null
                && job.getMinSalary().compareTo(job.getMaxSalary()) > 0) {
            throw new BusinessRuleException("Minimum salary cannot be greater than maximum salary");
        }
        if (job.getMinExperience() != null && job.getMaxExperience() != null
                && job.getMinExperience() > job.getMaxExperience()) {
            throw new BusinessRuleException("Minimum experience cannot be greater than maximum experience");
        }
    }

    private String blankToNull(String value) {
        return (value == null || value.isBlank()) ? null : value.trim();
    }
}