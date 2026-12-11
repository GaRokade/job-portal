package com.jobportal.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.jobportal.entity.AuditLog;

public interface AuditLogRepository extends JpaRepository<AuditLog, Long> {
}