//package com.jobportal.service;
//
//import static org.junit.jupiter.api.Assertions.assertEquals;
//import static org.junit.jupiter.api.Assertions.assertThrows;
//import static org.junit.jupiter.api.Assertions.assertTrue;
//
//import java.math.BigDecimal;
//import java.util.List;
//import java.util.Set;
//
//import org.junit.jupiter.api.BeforeEach;
//import org.junit.jupiter.api.Test;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.boot.test.context.SpringBootTest;
//import org.springframework.transaction.annotation.Transactional;
//
//import com.jobportal.dto.JobResponse;
//import com.jobportal.dto.JobSearchCriteria;
//import com.jobportal.dto.PageResponse;
//import com.jobportal.entity.Company;
//import com.jobportal.entity.Job;
//import com.jobportal.entity.User;
//import com.jobportal.enums.JobStatus;
//import com.jobportal.enums.JobType;
//import com.jobportal.enums.RoleName;
//import com.jobportal.exception.BusinessRuleException;
//import com.jobportal.repository.CompanyRepository;
//import com.jobportal.repository.JobRepository;
//import com.jobportal.repository.RoleRepository;
//import com.jobportal.repository.UserRepository;
//
//@SpringBootTest
//@Transactional
//class JobSearchTests {
//
//    @Autowired private JobService jobService;
//    @Autowired private JobRepository jobRepository;
//    @Autowired private UserRepository userRepository;
//    @Autowired private RoleRepository roleRepository;
//    @Autowired private CompanyRepository companyRepository;
//    @Autowired private SkillService skillService;
//
//    private String token;      // unique per run, so other data in the database never interferes
//    private Company company;
//    private User recruiter;
//
//    @BeforeEach
//    void setUp() {
//        token = "zq" + System.nanoTime();
//
//        company = new Company();
//        company.setName("SearchCo " + token);
//        companyRepository.save(company);
//
//        recruiter = new User();
//        recruiter.setFullName("Search Recruiter");
//        recruiter.setEmail(token + "@test.com");
//        recruiter.setPassword("x");
//        recruiter.setRole(roleRepository.findByName(RoleName.ROLE_RECRUITER).orElseThrow());
//        recruiter.setCompany(company);
//        userRepository.save(recruiter);
//
//        saveJob(token + " Java Developer", "Pune", JobType.FULL_TIME, 0, 2, 400_000, 800_000,
//                JobStatus.OPEN, Set.of("Java", "Spring Boot"));
//        saveJob(token + " Python Developer", "Mumbai", JobType.REMOTE, 3, 5, 900_000, 1_500_000,
//                JobStatus.OPEN, Set.of("Python"));
//        saveJob(token + " Java Architect", "Pune", JobType.FULL_TIME, 8, 12, 2_000_000, 3_000_000,
//                JobStatus.CLOSED, Set.of("Java", "Docker"));
//    }
//
//    private void saveJob(String title, String location, JobType type, int minExp, int maxExp,
//                         long minSalary, long maxSalary, JobStatus status, Set<String> skills) {
//        Job job = new Job();
//        job.setTitle(title);
//        job.setDescription("Test job");
//        job.setLocation(location);
//        job.setJobType(type);
//        job.setMinExperience(minExp);
//        job.setMaxExperience(maxExp);
//        job.setMinSalary(BigDecimal.valueOf(minSalary));
//        job.setMaxSalary(BigDecimal.valueOf(maxSalary));
//        job.setStatus(status);
//        job.setCompany(company);
//        job.setPostedBy(recruiter);
//        job.setRequiredSkills(skillService.findOrCreateSkills(skills));
//        jobRepository.save(job);
//    }
//
//    private PageResponse<JobResponse> search(String keyword, String location, JobType type,
//                                             Integer experience, Long minSalary, List<String> skills,
//                                             int page, int size, String sortBy, String direction) {
//        BigDecimal salary = minSalary == null ? null : BigDecimal.valueOf(minSalary);
//        return jobService.searchOpenJobs(
//                new JobSearchCriteria(keyword, location, type, experience, salary, skills),
//                page, size, sortBy, direction);
//    }
//
//    private PageResponse<JobResponse> searchByToken() {
//        return search(token, null, null, null, null, null, 0, 10, "createdAt", "desc");
//    }
//
//    @Test
//    void shouldReturnOnlyOpenJobsForKeyword() {
//        assertEquals(2, searchByToken().totalElements());   // the CLOSED architect job is hidden
//    }
//
//    @Test
//    void shouldFilterByJobType() {
//        PageResponse<JobResponse> result = search(token, null, JobType.REMOTE, null, null, null, 0, 10, "createdAt", "desc");
//        assertEquals(1, result.totalElements());
//        assertTrue(result.content().get(0).title().contains("Python"));
//    }
//
//    @Test
//    void shouldFilterByLocationIgnoringCase() {
//        assertEquals(1, search(token, "pune", null, null, null, null, 0, 10, "createdAt", "desc").totalElements());
//    }
//
//    @Test
//    void shouldFilterByExperienceRange() {
//        PageResponse<JobResponse> result = search(token, null, null, 4, null, null, 0, 10, "createdAt", "desc");
//        assertEquals(1, result.totalElements());
//        assertTrue(result.content().get(0).title().contains("Python"));
//    }
//
//    @Test
//    void shouldFilterByMinimumSalary() {
//        assertEquals(1, search(token, null, null, null, 1_000_000L, null, 0, 10, "createdAt", "desc").totalElements());
//    }
//
//    @Test
//    void shouldFilterByAnySkillIgnoringCase() {
//        assertEquals(1, search(token, null, null, null, null, List.of("JAVA"), 0, 10, "createdAt", "desc").totalElements());
//        assertEquals(2, search(token, null, null, null, null, List.of("java", "PYTHON"), 0, 10, "createdAt", "desc").totalElements());
//    }
//
//    @Test
//    void shouldPaginateAndReportTotals() {
//        PageResponse<JobResponse> first = search(token, null, null, null, null, null, 0, 1, "createdAt", "desc");
//
//        assertEquals(1, first.content().size());
//        assertEquals(2, first.totalElements());
//        assertEquals(2, first.totalPages());
//        assertTrue(first.first());
//
//        PageResponse<JobResponse> second = search(token, null, null, null, null, null, 1, 1, "createdAt", "desc");
//        assertTrue(second.last());
//    }
//
//    @Test
//    void shouldSortByTitleAscending() {
//        PageResponse<JobResponse> result = search(token, null, null, null, null, null, 0, 10, "title", "asc");
//        assertTrue(result.content().get(0).title().contains("Java"));
//        assertTrue(result.content().get(1).title().contains("Python"));
//    }
//
//    @Test
//    void shouldTreatPercentSignAsLiteralCharacter() {
//        assertEquals(0, search("%", null, null, null, null, null, 0, 10, "createdAt", "desc").totalElements());
//    }
//
//    @Test
//    void shouldRejectUnsafeSortField() {
//        assertThrows(BusinessRuleException.class,
//                () -> search(token, null, null, null, null, null, 0, 10, "postedBy.password", "asc"));
//    }
//}