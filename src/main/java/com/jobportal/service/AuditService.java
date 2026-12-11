package com.jobportal.service;

import java.util.List;
import java.util.Set;

import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.jobportal.dto.AuditLogResponse;
import com.jobportal.dto.PageResponse;
import com.jobportal.entity.AuditLog;
import com.jobportal.enums.AuditAction;
import com.jobportal.repository.AuditLogRepository;
import com.jobportal.util.PageRequests;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AuditService {

    private static final int MAX_DETAILS = 500;

    private final AuditLogRepository auditLogRepository;

    /** Joins the caller's transaction: the action and its log commit or roll back together. */
    @Transactional
    public void record(Long adminId, AuditAction action, String targetType, Long targetId, String details) {
        AuditLog log = new AuditLog();
        log.setAdminId(adminId);
        log.setAction(action);
        log.setTargetType(targetType);
        log.setTargetId(targetId);
        log.setDetails(details != null && details.length() > MAX_DETAILS
                ? details.substring(0, MAX_DETAILS) : details);
        auditLogRepository.save(log);
    }

    @Transactional(readOnly = true)
    public PageResponse<AuditLogResponse> latest(int page, int size) {
        Pageable pageable = PageRequests.of(page, size, "createdAt", "desc", Set.of("createdAt"));
        return PageResponse.from(auditLogRepository.findAll(pageable), AuditLogResponse::from);
    }
}