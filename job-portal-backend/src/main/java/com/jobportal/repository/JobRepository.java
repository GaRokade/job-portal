package com.jobportal.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.jobportal.dto.JobApplicationStats;
import com.jobportal.entity.Job;
import com.jobportal.enums.JobStatus;

public interface JobRepository extends JpaRepository<Job, Long> ,JpaSpecificationExecutor<Job> {

    List<Job> findByPostedById(Long recruiterId);

    List<Job> findByCompanyId(Long companyId);

    List<Job> findByStatus(JobStatus status);

    // JOIN FETCH loads the company in the same query (avoids N+1)
    @Query("SELECT j FROM Job j JOIN FETCH j.company WHERE j.id = :id")
    Optional<Job> findByIdWithCompany(@Param("id") Long id);

    // Simple search. Module 14 upgrades this with pagination and sorting.
    @Query("""
            SELECT j FROM Job j
            WHERE j.status = :status
              AND (:keyword IS NULL OR LOWER(j.title) LIKE LOWER(CONCAT('%', :keyword, '%')))
              AND (:location IS NULL OR LOWER(j.location) LIKE LOWER(CONCAT('%', :location, '%')))
            """)
    List<Job> searchJobs(@Param("status") JobStatus status,
                         @Param("keyword") String keyword,
                         @Param("location") String location);
    
    long countByPostedById(Long recruiterId);

    long countByPostedByIdAndStatus(Long recruiterId, JobStatus status);

    @Query("""
            SELECT new com.jobportal.dto.JobApplicationStats(j.id, j.title, j.status, COUNT(a))
            FROM Job j LEFT JOIN Application a ON a.job = j
            WHERE j.postedBy.id = :recruiterId
            GROUP BY j.id, j.title, j.status
            ORDER BY COUNT(a) DESC, j.id DESC
            """)
    List<JobApplicationStats> findJobStatsByRecruiter(@Param("recruiterId") Long recruiterId);
    
    @Query("SELECT j.status, COUNT(j) FROM Job j GROUP BY j.status")
    List<Object[]> countGroupedByStatus();
    
    @Override
    @EntityGraph(attributePaths = {"company", "postedBy"})
    Page<Job> findAll(Specification<Job> spec, Pageable pageable);
}