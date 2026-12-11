package com.jobportal.service;

import java.time.LocalDateTime;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.jobportal.dto.AdminStatsResponse;
import com.jobportal.dto.AdminUserResponse;
import com.jobportal.dto.JobResponse;
import com.jobportal.dto.PageResponse;
import com.jobportal.entity.Job;
import com.jobportal.entity.User;
import com.jobportal.enums.ApplicationStatus;
import com.jobportal.enums.AuditAction;
import com.jobportal.enums.JobStatus;
import com.jobportal.enums.NotificationType;
import com.jobportal.enums.RecruiterStatus;
import com.jobportal.enums.RoleName;
import com.jobportal.exception.BusinessRuleException;
import com.jobportal.exception.ResourceNotFoundException;
import com.jobportal.repository.ApplicationRepository;
import com.jobportal.repository.JobRepository;
import com.jobportal.repository.UserRepository;
import com.jobportal.specification.JobSpecifications;
import com.jobportal.util.PageRequests;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AdminService {

    private final UserRepository userRepository;
    private final JobRepository jobRepository;
    private final ApplicationRepository applicationRepository;
    private final AuditService auditService;
    private final NotificationService notificationService;

    // ---------- users ----------

    private static final Set<String> USER_SORT_FIELDS = Set.of("createdAt", "fullName", "email");

    @Transactional(readOnly = true)
    public PageResponse<AdminUserResponse> listUsers(RoleName role, Boolean enabled, String keyword,
                                                     int page, int size, String sortBy, String direction) {
        Pageable pageable = PageRequests.of(page, size, sortBy, direction, USER_SORT_FIELDS);
        return PageResponse.from(
                userRepository.searchUsers(role, enabled, blankToNull(keyword), pageable),
                AdminUserResponse::from);
    }
    
    @Transactional(readOnly = true)
    public AdminUserResponse getUser(Long userId) {
        return AdminUserResponse.from(loadUser(userId));
    }

    @Transactional
    public AdminUserResponse blockUser(Long adminId, Long userId) {
        User target = loadUser(userId);
        if (target.getId().equals(adminId)) {
            throw new BusinessRuleException("You cannot block your own account");
        }
        if (target.getRole().getName() == RoleName.ROLE_ADMIN) {
            throw new BusinessRuleException("Admin accounts cannot be blocked");
        }
        if (!target.isEnabled()) {
            throw new BusinessRuleException("User is already blocked");
        }
        target.setEnabled(false);   // dirty checking saves it
        auditService.record(adminId, AuditAction.USER_BLOCKED, "USER", userId, "Blocked " + target.getEmail());
        return AdminUserResponse.from(target);
    }

    @Transactional
    public AdminUserResponse unblockUser(Long adminId, Long userId) {
        User target = loadUser(userId);
        if (target.isEnabled()) {
            throw new BusinessRuleException("User is not blocked");
        }
        target.setEnabled(true);
        auditService.record(adminId, AuditAction.USER_UNBLOCKED, "USER", userId, "Unblocked " + target.getEmail());
        return AdminUserResponse.from(target);
    }

    // ---------- recruiter approval ----------

    @Transactional(readOnly = true)
    public List<AdminUserResponse> getPendingRecruiters() {
        return userRepository.findByRecruiterStatusWithDetails(RecruiterStatus.PENDING).stream()
                .map(AdminUserResponse::from)
                .toList();
    }

    @Transactional
    public AdminUserResponse approveRecruiter(Long adminId, Long userId) {
        User recruiter = loadRecruiter(userId);
        if (recruiter.getRecruiterStatus() == RecruiterStatus.APPROVED) {
            throw new BusinessRuleException("Recruiter is already approved");
        }
        recruiter.setRecruiterStatus(RecruiterStatus.APPROVED);
        notificationService.createNotification(recruiter,
                "Your recruiter account has been approved. You can now post jobs.",
                NotificationType.SYSTEM);
        auditService.record(adminId, AuditAction.RECRUITER_APPROVED, "USER", userId,
                "Approved " + recruiter.getEmail());
        return AdminUserResponse.from(recruiter);
    }

    @Transactional
    public AdminUserResponse rejectRecruiter(Long adminId, Long userId, String reason) {
        User recruiter = loadRecruiter(userId);
        if (recruiter.getRecruiterStatus() == RecruiterStatus.REJECTED) {
            throw new BusinessRuleException("Recruiter is already rejected");
        }
        recruiter.setRecruiterStatus(RecruiterStatus.REJECTED);
        String suffix = (reason == null || reason.isBlank()) ? "" : " Reason: " + reason.trim();
        notificationService.createNotification(recruiter,
                "Your recruiter account was rejected." + suffix, NotificationType.SYSTEM);
        auditService.record(adminId, AuditAction.RECRUITER_REJECTED, "USER", userId,
                "Rejected " + recruiter.getEmail() + suffix);
        return AdminUserResponse.from(recruiter);
    }

    // ---------- job moderation ----------

    @Transactional(readOnly = true)
    public PageResponse<JobResponse> listJobs(JobStatus status,
                                              int page, int size, String sortBy, String direction) {
        Pageable pageable = PageRequests.of(page, size, sortBy, direction, JobService.SORT_FIELDS);
        Specification<Job> spec = (status == null)
                ? JobSpecifications.all()
                : JobSpecifications.hasStatus(status);
        return PageResponse.from(jobRepository.findAll(spec, pageable), JobResponse::from);
    }

    @Transactional
    public JobResponse closeJob(Long adminId, Long jobId) {
        Job job = loadJob(jobId);
        if (job.getStatus() == JobStatus.CLOSED) {
            throw new BusinessRuleException("Job is already closed");
        }
        job.setStatus(JobStatus.CLOSED);
        notificationService.createNotification(job.getPostedBy(),
                "Your job \"" + job.getTitle() + "\" was closed by an administrator.",
                NotificationType.SYSTEM);
        auditService.record(adminId, AuditAction.JOB_CLOSED, "JOB", jobId, "Closed job: " + job.getTitle());
        return JobResponse.from(job);
    }

    @Transactional
    public JobResponse reopenJob(Long adminId, Long jobId) {
        Job job = loadJob(jobId);
        if (job.getStatus() == JobStatus.OPEN) {
            throw new BusinessRuleException("Job is already open");
        }
        job.setStatus(JobStatus.OPEN);
        notificationService.createNotification(job.getPostedBy(),
                "Your job \"" + job.getTitle() + "\" was reopened by an administrator.",
                NotificationType.SYSTEM);
        auditService.record(adminId, AuditAction.JOB_REOPENED, "JOB", jobId, "Reopened job: " + job.getTitle());
        return JobResponse.from(job);
    }

    // ---------- statistics ----------

    @Transactional(readOnly = true)
    public AdminStatsResponse getStats() {
        LocalDateTime weekAgo = LocalDateTime.now().minusDays(7);

        Map<RoleName, Long> usersByRole = zeroFilled(RoleName.class, userRepository.countUsersByRole());
        Map<JobStatus, Long> jobsByStatus = zeroFilled(JobStatus.class, jobRepository.countGroupedByStatus());
        Map<ApplicationStatus, Long> applicationsByStatus =
                zeroFilled(ApplicationStatus.class, applicationRepository.countGroupedByStatus());

        return new AdminStatsResponse(
                userRepository.count(),
                usersByRole,
                userRepository.countByEnabledFalse(),
                userRepository.countByRecruiterStatus(RecruiterStatus.PENDING),
                userRepository.countByCreatedAtAfter(weekAgo),
                jobRepository.count(),
                jobsByStatus,
                applicationRepository.count(),
                applicationsByStatus,
                applicationRepository.countByCreatedAtAfter(weekAgo));
    }

    // ---------- helpers ----------

    private User loadUser(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id " + userId));
    }

    private User loadRecruiter(Long userId) {
        User user = loadUser(userId);
        if (user.getRole().getName() != RoleName.ROLE_RECRUITER) {
            throw new BusinessRuleException("This user is not a recruiter");
        }
        return user;
    }

    private Job loadJob(Long jobId) {
        return jobRepository.findById(jobId)
                .orElseThrow(() -> new ResourceNotFoundException("Job not found with id " + jobId));
    }

    /** Builds a map with every enum constant present, filled from "GROUP BY" rows (missing ones stay 0). */
    private <E extends Enum<E>> Map<E, Long> zeroFilled(Class<E> type, List<Object[]> rows) {
        Map<E, Long> map = new EnumMap<>(type);
        for (E constant : type.getEnumConstants()) {
            map.put(constant, 0L);
        }
        for (Object[] row : rows) {
            map.put(type.cast(row[0]), (Long) row[1]);
        }
        return map;
    }

    private String blankToNull(String value) {
        return (value == null || value.isBlank()) ? null : value.trim();
    }
}