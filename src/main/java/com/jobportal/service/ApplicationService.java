package com.jobportal.service;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.jobportal.dto.ApplicationResponse;
import com.jobportal.dto.PageResponse;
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
import com.jobportal.util.PageRequests;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor

public class ApplicationService {

    private final ApplicationRepository applicationRepository;
    private final JobRepository jobRepository;
    private final UserRepository userRepository;
    private final ResumeRepository resumeRepository;
    private final NotificationService notificationService;

    


    @Transactional
    public ApplicationResponse apply(Long jobId, Long candidateId, Long resumeId, String coverLetter) {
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

        return ApplicationResponse.from(saved);
    }

    @Transactional
    public ApplicationResponse updateStatus(Long applicationId, Long recruiterId, ApplicationStatus newStatus) {
        Application application = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new ResourceNotFoundException("Application not found with id " + applicationId));

        Job job = application.getJob();
        if (!job.getPostedBy().getId().equals(recruiterId)) {
            throw new ForbiddenActionException("You can only manage applications for your own jobs");
        }
        if (newStatus == ApplicationStatus.APPLIED || newStatus == ApplicationStatus.WITHDRAWN) {
            throw new BusinessRuleException("Recruiters cannot set the status " + newStatus);
        }
        if (application.getStatus() == ApplicationStatus.REJECTED) {
            throw new BusinessRuleException("A rejected application cannot be changed");
        }
        if (application.getStatus() == ApplicationStatus.WITHDRAWN) {
            throw new BusinessRuleException("The candidate has withdrawn this application");
        }

        application.setStatus(newStatus);   // dirty checking saves it at commit

        notificationService.createNotification(
                application.getCandidate(),
                "Your application for " + job.getTitle() + " is now " + newStatus,
                NotificationType.STATUS_CHANGED);

        return ApplicationResponse.from(application);
    }
    private static final Set<String> APPLICATION_SORT_FIELDS = Set.of("createdAt", "status");

    @Transactional(readOnly = true)
    public PageResponse<ApplicationResponse> getMyApplications(Long candidateId,
                                                               int page, int size, String sortBy, String direction) {
        Pageable pageable = PageRequests.of(page, size, sortBy, direction, APPLICATION_SORT_FIELDS);
        return PageResponse.from(applicationRepository.findByCandidateId(candidateId, pageable),
                ApplicationResponse::from);
    }

    @Transactional(readOnly = true)
    public PageResponse<ApplicationResponse> getApplicationsForJob(Long jobId, Long recruiterId, ApplicationStatus status,
                                                                   int page, int size, String sortBy, String direction) {
        Job job = jobRepository.findById(jobId)
                .orElseThrow(() -> new ResourceNotFoundException("Job not found with id " + jobId));
        if (!job.getPostedBy().getId().equals(recruiterId)) {
            throw new ForbiddenActionException("You can only view applicants for your own jobs");
        }
        Pageable pageable = PageRequests.of(page, size, sortBy, direction, APPLICATION_SORT_FIELDS);
        Page<Application> result = (status == null)
                ? applicationRepository.findByJobId(jobId, pageable)
                : applicationRepository.findByJobIdAndStatus(jobId, status, pageable);
        return PageResponse.from(result, ApplicationResponse::from);
    }
    
    @Transactional(readOnly = true)
    public ApplicationResponse getMyApplication(Long applicationId, Long candidateId) {
        return ApplicationResponse.from(getOwnedApplication(applicationId, candidateId));
    }

    @Transactional
    public ApplicationResponse withdraw(Long applicationId, Long candidateId) {
        Application application = getOwnedApplication(applicationId, candidateId);

        if (application.getStatus() == ApplicationStatus.REJECTED
                || application.getStatus() == ApplicationStatus.WITHDRAWN) {
            throw new BusinessRuleException("This application can no longer be withdrawn");
        }

        application.setStatus(ApplicationStatus.WITHDRAWN);   // dirty checking

        Job job = application.getJob();
        notificationService.createNotification(
                job.getPostedBy(),
                application.getCandidate().getFullName() + " withdrew the application for " + job.getTitle(),
                NotificationType.STATUS_CHANGED);

        return ApplicationResponse.from(application);
    }

    /** Loads an application and makes sure it belongs to this candidate. */
    private Application getOwnedApplication(Long applicationId, Long candidateId) {
        Application application = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new ResourceNotFoundException("Application not found with id " + applicationId));
        if (!application.getCandidate().getId().equals(candidateId)) {
            throw new ForbiddenActionException("You can only access your own applications");
        }
        return application;
    }
}