package com.jobportal.repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.jobportal.entity.Application;
import com.jobportal.enums.ApplicationStatus;

public interface ApplicationRepository extends JpaRepository<Application, Long> {

    boolean existsByJobIdAndCandidateId(Long jobId, Long candidateId);

    Optional<Application> findByJobIdAndCandidateId(Long jobId, Long candidateId);

    List<Application> findByCandidateId(Long candidateId);

    List<Application> findByJobId(Long jobId);

    long countByJobId(Long jobId);

    long countByJobIdAndStatus(Long jobId, ApplicationStatus status);
    @Query("SELECT a.status, COUNT(a) FROM Application a "
    	     + "WHERE a.candidate.id = :candidateId GROUP BY a.status")
    	List<Object[]> countByStatusForCandidate(@Param("candidateId") Long candidateId);
    	
    	
    	List<Application> findByJobIdAndStatus(Long jobId, ApplicationStatus status);

    	@Query("SELECT a.status, COUNT(a) FROM Application a "
    	     + "WHERE a.job.postedBy.id = :recruiterId GROUP BY a.status")
    	List<Object[]> countByStatusForRecruiter(@Param("recruiterId") Long recruiterId);
    	
    	@Query("SELECT a.status, COUNT(a) FROM Application a GROUP BY a.status")
    	List<Object[]> countGroupedByStatus();

    	long countByCreatedAtAfter(LocalDateTime since);
    	
    	@EntityGraph(attributePaths = {"job", "candidate"})
    	Page<Application> findByCandidateId(Long candidateId, Pageable pageable);

    	@EntityGraph(attributePaths = {"job", "candidate"})
    	Page<Application> findByJobId(Long jobId, Pageable pageable);

    	@EntityGraph(attributePaths = {"job", "candidate"})
    	Page<Application> findByJobIdAndStatus(Long jobId, ApplicationStatus status, Pageable pageable);
    	
    	boolean existsByResumeId(Long resumeId);

    	boolean existsByResumeIdAndJobPostedByIdAndStatusNot(Long resumeId, Long recruiterId, ApplicationStatus status);
}