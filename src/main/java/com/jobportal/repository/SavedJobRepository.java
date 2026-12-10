package com.jobportal.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.jobportal.entity.SavedJob;

public interface SavedJobRepository extends JpaRepository<SavedJob, Long> {

    List<SavedJob> findByUserId(Long userId);

    boolean existsByUserIdAndJobId(Long userId, Long jobId);

    // Derived delete: the calling service method must be @Transactional (Module 4)
    void deleteByUserIdAndJobId(Long userId, Long jobId);
    long countByUserId(Long userId);
}