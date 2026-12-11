package com.jobportal.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.jobportal.entity.Resume;

public interface ResumeRepository extends JpaRepository<Resume, Long> {

    List<Resume> findByUserId(Long userId);
    boolean existsByUserId(Long userId);
    long countByUserId(Long userId);

    List<Resume> findByUserIdOrderByCreatedAtDesc(Long userId);
}