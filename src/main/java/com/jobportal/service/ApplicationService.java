package com.jobportal.service;

import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.jobportal.entity.Application;
import com.jobportal.entity.Job;
import com.jobportal.entity.Resume;
import com.jobportal.entity.User;
import com.jobportal.enums.ApplicationStatus;
import com.jobportal.enums.JobStatus;
import com.jobportal.enums.NotificationType;
import com.jobportal.enums.RoleName;
import com.jobportal.exception.BusinessRuleException;
import com.jobportal.exception.DuplicateResourceException;
import com.jobportal.exception.ForbiddenActionException;
import com.jobportal.exception.ResourceNotFoundException;
import com.jobportal.repository.ApplicationRepository;
import com.jobportal.repository.JobRepository;
import com.jobportal.repository.ResumeRepository;
import com.jobportal.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor

public class ApplicationService {

    private final ApplicationRepository applicationRepository;
    private final JobRepository jobRepository;
    private final UserRepository userRepository;
    private final ResumeRepository resumeRepository;
    private final NotificationService notificationService;

    public ApplicationService(
            ApplicationRepository applicationRepository,
            JobRepository jobRepository,
            UserRepository userRepository,
            ResumeRepository resumeRepository,
            NotificationService notificationService) {

        this.applicationRepository = applicationRepository;
        this.jobRepository = jobRepository;
        this.userRepository = userRepository;
        this.resumeRepository = resumeRepository;
        this.notificationService = notificationService;
    }


    @Transactional
    public Application apply(Long jobId, Long candidateId, Long resumeId, String coverLetter) {
        Job job = jobRepository.findById(jobId)
                .orElseThrow(() -> new ResourceNotFoundException("Job not found with id " + jobId));

        if (job.getStatus() != JobStatus.OPEN) {
            throw new BusinessRuleException("This job is closed");
        }
        if (job.getApplicationDeadline() != null && job.getApplicationDeadline().isBefore(LocalDate.now())) {
            throw new BusinessRuleException("The application deadline has passed");
        }

        User candidate = userRepository.findById(candidateId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id " + candidateId));
        if (candidate.getRole().getName() != RoleName.ROLE_CANDIDATE) {
            throw new ForbiddenActionException("Only candidates can apply for jobs");
        }

        if (applicationRepository.existsByJobIdAndCandidateId(jobId, candidateId)) {
            throw new DuplicateResourceException("You have already applied for this job");
        }

        Resume resume = resumeRepository.findById(resumeId)
                .orElseThrow(() -> new ResourceNotFoundException("Resume not found with id " + resumeId));
        if (!resume.getUser().getId().equals(candidateId)) {
            throw new ForbiddenActionException("You can only apply with your own resume");
        }

        Application application = new Application();
        application.setJob(job);
        application.setCandidate(candidate);
        application.setResume(resume);
        application.setCoverLetter(coverLetter);
        application.setStatus(ApplicationStatus.APPLIED);
        Application saved = applicationRepository.save(application);

        notificationService.createNotification(
                job.getPostedBy(),
                candidate.getFullName() + " applied for " + job.getTitle(),
                NotificationType.APPLICATION_RECEIVED);

        return saved;
    }

    @Transactional
    public Application updateStatus(Long applicationId, Long recruiterId, ApplicationStatus newStatus) {
        Application application = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new ResourceNotFoundException("Application not found with id " + applicationId));

        Job job = application.getJob();
        if (!job.getPostedBy().getId().equals(recruiterId)) {
            throw new ForbiddenActionException("You can only manage applications for your own jobs");
        }
        if (newStatus == ApplicationStatus.APPLIED) {
            throw new BusinessRuleException("An application cannot be moved back to APPLIED");
        }
        if (application.getStatus() == ApplicationStatus.REJECTED) {
            throw new BusinessRuleException("A rejected application cannot be changed");
        }

        application.setStatus(newStatus);   // dirty checking

        notificationService.createNotification(
                application.getCandidate(),
                "Your application for " + job.getTitle() + " is now " + newStatus,
                NotificationType.STATUS_CHANGED);

        return application;
    }

    @Transactional(readOnly = true)
    public List<Application> getMyApplications(Long candidateId) {
        return applicationRepository.findByCandidateId(candidateId);
    }

    @Transactional(readOnly = true)
    public List<Application> getApplicationsForJob(Long jobId, Long recruiterId) {
        Job job = jobRepository.findById(jobId)
                .orElseThrow(() -> new ResourceNotFoundException("Job not found with id " + jobId));
        if (!job.getPostedBy().getId().equals(recruiterId)) {
            throw new ForbiddenActionException("You can only view applicants for your own jobs");
        }
        return applicationRepository.findByJobId(jobId);
    }
}