//package com.jobportal.service;
//
//import static org.junit.jupiter.api.Assertions.assertEquals;
//import static org.junit.jupiter.api.Assertions.assertThrows;
//import static org.mockito.ArgumentMatchers.any;
//import static org.mockito.Mockito.never;
//import static org.mockito.Mockito.verify;
//import static org.mockito.Mockito.when;
//
//import java.util.Collections;
//import java.util.List;
//import java.util.Optional;
//import java.util.Set;
//
//import org.junit.jupiter.api.Test;
//import org.junit.jupiter.api.extension.ExtendWith;
//import org.mockito.InjectMocks;
//import org.mockito.Mock;
//import org.mockito.junit.jupiter.MockitoExtension;
//
//import com.jobportal.dto.ApplicantDetailResponse;
//import com.jobportal.dto.CompanyRequest;
//import com.jobportal.dto.CompanyResponse;
//import com.jobportal.dto.RecruiterDashboardResponse;
//import com.jobportal.entity.Application;
//import com.jobportal.entity.Company;
//import com.jobportal.entity.Job;
//import com.jobportal.entity.Resume;
//import com.jobportal.entity.Skill;
//import com.jobportal.entity.User;
//import com.jobportal.enums.ApplicationStatus;
//import com.jobportal.enums.JobStatus;
//import com.jobportal.exception.DuplicateResourceException;
//import com.jobportal.exception.ForbiddenActionException;
//import com.jobportal.repository.ApplicationRepository;
//import com.jobportal.repository.CandidateProfileRepository;
//import com.jobportal.repository.CompanyRepository;
//import com.jobportal.repository.JobRepository;
//import com.jobportal.repository.UserRepository;
//
//@ExtendWith(MockitoExtension.class)
//class RecruiterServiceTests {
//
//    @Mock private UserRepository userRepository;
//    @Mock private CompanyRepository companyRepository;
//    @Mock private JobRepository jobRepository;
//    @Mock private ApplicationRepository applicationRepository;
//    @Mock private CandidateProfileRepository profileRepository;
//
//    @InjectMocks
//    private RecruiterService recruiterService;
//
//    private User recruiterWithCompany(String companyName) {
//        Company company = new Company();
//        company.setName(companyName);
//        User recruiter = new User();
//        recruiter.setId(10L);
//        recruiter.setCompany(company);
//        return recruiter;
//    }
//
//    private CompanyRequest requestWithName(String name) {
//        return new CompanyRequest(name, null, null, null, null, null);
//    }
//
//    private Skill skill(String name) {
//        Skill s = new Skill();
//        s.setName(name);
//        return s;
//    }
//
//    @Test
//    void shouldRejectRenameToAnotherCompanysName() {
//        when(userRepository.findById(10L)).thenReturn(Optional.of(recruiterWithCompany("Info Solutions")));
//        when(companyRepository.existsByNameIgnoreCase("Taken Ltd")).thenReturn(true);
//
//        assertThrows(DuplicateResourceException.class,
//                () -> recruiterService.updateCompany(10L, requestWithName("Taken Ltd")));
//    }
//
//    @Test
//    void shouldAllowCaseOnlyChangeOfOwnName() {
//        when(userRepository.findById(10L)).thenReturn(Optional.of(recruiterWithCompany("Info Solutions")));
//
//        CompanyResponse response = recruiterService.updateCompany(10L, requestWithName("INFO SOLUTIONS"));
//
//        assertEquals("INFO SOLUTIONS", response.name());
//        verify(companyRepository, never()).existsByNameIgnoreCase(any());
//    }
//
//    @Test
//    void shouldRejectApplicantDetailForAnotherRecruitersJob() {
//        User owner = new User();
//        owner.setId(10L);
//        Job job = new Job();
//        job.setPostedBy(owner);
//        Application application = new Application();
//        application.setJob(job);
//        when(applicationRepository.findById(1L)).thenReturn(Optional.of(application));
//
//        assertThrows(ForbiddenActionException.class,
//                () -> recruiterService.getApplicantDetail(1L, 99L));
//    }
//
//    @Test
//    void shouldComputeMatchedAndMissingSkills() {
//        User owner = new User();
//        owner.setId(10L);
//        Job job = new Job();
//        job.setId(1L);
//        job.setTitle("Java Developer");
//        job.setPostedBy(owner);
//        job.setRequiredSkills(Set.of(skill("Java"), skill("Spring Boot"), skill("Docker")));
//
//        User candidate = new User();
//        candidate.setId(4L);
//        candidate.setFullName("Asha");
//        candidate.setSkills(Set.of(skill("java"), skill("MySQL"), skill("Spring Boot")));
//
//        Resume resume = new Resume();
//        resume.setOriginalFileName("asha.pdf");
//
//        Application application = new Application();
//        application.setJob(job);
//        application.setCandidate(candidate);
//        application.setResume(resume);
//        application.setStatus(ApplicationStatus.APPLIED);
//
//        when(applicationRepository.findById(1L)).thenReturn(Optional.of(application));
//        when(profileRepository.findByUserId(4L)).thenReturn(Optional.empty());
//
//        ApplicantDetailResponse detail = recruiterService.getApplicantDetail(1L, 10L);
//
//        assertEquals(List.of("Java", "Spring Boot"), detail.matchedSkills());
//        assertEquals(List.of("Docker"), detail.missingSkills());
//        assertEquals("asha.pdf", detail.resume().fileName());
//    }
//
//    @Test
//    void shouldZeroFillDashboardStatuses() {
//        when(jobRepository.countByPostedById(10L)).thenReturn(3L);
//        when(jobRepository.countByPostedByIdAndStatus(10L, JobStatus.OPEN)).thenReturn(2L);
//        when(applicationRepository.countByStatusForRecruiter(10L))
//                .thenReturn(Collections.singletonList(new Object[] { ApplicationStatus.APPLIED, 5L }));
//        when(jobRepository.findJobStatsByRecruiter(10L)).thenReturn(List.of());
//
//        RecruiterDashboardResponse dashboard = recruiterService.getDashboard(10L);
//
//        assertEquals(1L, dashboard.closedJobs());
//        assertEquals(5L, dashboard.totalApplications());
//        assertEquals(0L, dashboard.applicationsByStatus().get(ApplicationStatus.SHORTLISTED));
//    }
//}