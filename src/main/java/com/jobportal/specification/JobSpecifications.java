package com.jobportal.specification;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Collection;
import java.util.List;

import org.springframework.data.jpa.domain.Specification;

import com.jobportal.entity.Company;
import com.jobportal.entity.Job;
import com.jobportal.entity.Skill;
import com.jobportal.enums.JobStatus;
import com.jobportal.enums.JobType;

import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.Subquery;

public final class JobSpecifications {

    private static final char ESCAPE = '\\';

    private JobSpecifications() {
    }

    /** "No filter": always true. */
    public static Specification<Job> all() {
        return (root, query, cb) -> cb.conjunction();
    }

    public static Specification<Job> hasStatus(JobStatus status) {
        return (root, query, cb) -> cb.equal(root.get("status"), status);
    }

    public static Specification<Job> postedBy(Long recruiterId) {
        return (root, query, cb) -> cb.equal(root.get("postedBy").get("id"), recruiterId);
    }

    public static Specification<Job> hasJobType(JobType jobType) {
        return (root, query, cb) -> cb.equal(root.get("jobType"), jobType);
    }

    /** Jobs without a deadline, or whose deadline is today or later. */
    public static Specification<Job> notExpired() {
        return (root, query, cb) -> cb.or(
                cb.isNull(root.get("applicationDeadline")),
                cb.greaterThanOrEqualTo(root.<LocalDate>get("applicationDeadline"), LocalDate.now()));
    }

    public static Specification<Job> locationContains(String location) {
        return (root, query, cb) ->
                cb.like(cb.lower(root.<String>get("location")), containsPattern(location), ESCAPE);
    }

    /** Matches the job title or the company name. */
    public static Specification<Job> keywordMatches(String keyword) {
        return (root, query, cb) -> {
            String pattern = containsPattern(keyword);
            Join<Job, Company> company = root.join("company", JoinType.INNER);
            return cb.or(
                    cb.like(cb.lower(root.<String>get("title")), pattern, ESCAPE),
                    cb.like(cb.lower(company.<String>get("name")), pattern, ESCAPE));
        };
    }

    /** The candidate's years of experience fall inside the job's range. A missing bound means "no limit". */
    public static Specification<Job> suitableForExperience(int years) {
        return (root, query, cb) -> cb.and(
                cb.or(cb.isNull(root.get("minExperience")),
                      cb.lessThanOrEqualTo(root.<Integer>get("minExperience"), years)),
                cb.or(cb.isNull(root.get("maxExperience")),
                      cb.greaterThanOrEqualTo(root.<Integer>get("maxExperience"), years)));
    }

    /** The job pays up to at least this amount. */
    public static Specification<Job> paysAtLeast(BigDecimal amount) {
        return (root, query, cb) -> cb.greaterThanOrEqualTo(root.<BigDecimal>get("maxSalary"), amount);
    }

    /** The job requires at least one of these skills (case-insensitive). Uses a subquery, so no duplicate rows. */
    public static Specification<Job> requiresAnySkill(Collection<String> skillNames) {
        List<String> lower = skillNames.stream()
                .map(s -> s.trim().toLowerCase())
                .filter(s -> !s.isEmpty())
                .toList();
        if (lower.isEmpty()) {
            return all();
        }
        return (root, query, cb) -> {
            Subquery<Long> subquery = query.subquery(Long.class);
            Root<Job> subRoot = subquery.from(Job.class);
            Join<Job, Skill> skill = subRoot.join("requiredSkills");
            subquery.select(subRoot.<Long>get("id"))
                    .where(cb.lower(skill.<String>get("name")).in(lower));
            return root.get("id").in(subquery);
        };
    }

    /** Lowercases and escapes LIKE wildcards, so a typed "%" or "_" is matched literally. */
    private static String containsPattern(String raw) {
        String escaped = raw.trim().toLowerCase()
                .replace("\\", "\\\\")
                .replace("%", "\\%")
                .replace("_", "\\_");
        return "%" + escaped + "%";
    }
}