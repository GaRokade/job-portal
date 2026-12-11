package com.jobportal.repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.jobportal.entity.User;
import com.jobportal.enums.RecruiterStatus;
import com.jobportal.enums.RoleName;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);

    // traverses User.role.name
    List<User> findByRoleName(RoleName roleName);
    
    @Query("SELECT u FROM User u JOIN FETCH u.role WHERE u.email = :email")
    Optional<User> findByEmailWithRole(@Param("email") String email);
    
    boolean existsByRoleName(RoleName roleName);

    long countByEnabledFalse();

    long countByRecruiterStatus(RecruiterStatus status);

    long countByCreatedAtAfter(LocalDateTime since);

    @Query("SELECT u.role.name, COUNT(u) FROM User u GROUP BY u.role.name")
    List<Object[]> countUsersByRole();

    @Query(value = """
            SELECT u FROM User u JOIN FETCH u.role r LEFT JOIN FETCH u.company
            WHERE (:role IS NULL OR r.name = :role)
              AND (:enabled IS NULL OR u.enabled = :enabled)
              AND (:keyword IS NULL
                   OR LOWER(u.fullName) LIKE LOWER(CONCAT('%', :keyword, '%'))
                   OR LOWER(u.email) LIKE LOWER(CONCAT('%', :keyword, '%')))
            """,
           countQuery = """
            SELECT COUNT(u) FROM User u JOIN u.role r
            WHERE (:role IS NULL OR r.name = :role)
              AND (:enabled IS NULL OR u.enabled = :enabled)
              AND (:keyword IS NULL
                   OR LOWER(u.fullName) LIKE LOWER(CONCAT('%', :keyword, '%'))
                   OR LOWER(u.email) LIKE LOWER(CONCAT('%', :keyword, '%')))
            """)
    Page<User> searchUsers(@Param("role") RoleName role,
                           @Param("enabled") Boolean enabled,
                           @Param("keyword") String keyword,
                           Pageable pageable);

    @Query("""
            SELECT u FROM User u JOIN FETCH u.role LEFT JOIN FETCH u.company
            WHERE u.recruiterStatus = :status ORDER BY u.id
            """)
    List<User> findByRecruiterStatusWithDetails(@Param("status") RecruiterStatus status);
}