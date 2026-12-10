//package com.jobportal.service;
//
//import static org.junit.jupiter.api.Assertions.assertEquals;
//import static org.junit.jupiter.api.Assertions.assertThrows;
//import static org.mockito.ArgumentMatchers.any;
//import static org.mockito.Mockito.never;
//import static org.mockito.Mockito.verify;
//import static org.mockito.Mockito.when;
//
//import java.util.Optional;
//
//import org.junit.jupiter.api.Test;
//import org.junit.jupiter.api.extension.ExtendWith;
//import org.mockito.InjectMocks;
//import org.mockito.Mock;
//import org.mockito.junit.jupiter.MockitoExtension;
//
//import com.jobportal.entity.Application;
//import com.jobportal.entity.Job;
//import com.jobportal.entity.Resume;
//import com.jobportal.entity.Role;
//import com.jobportal.entity.User;
//import com.jobportal.enums.ApplicationStatus;
//import com.jobportal.enums.JobStatus;
//import com.jobportal.enums.NotificationType;
//import com.jobportal.enums.RoleName;
//import com.jobportal.exception.BusinessRuleException;
//import com.jobportal.exception.DuplicateResourceException;
//import com.jobportal.repository.ApplicationRepository;
//import com.jobportal.repository.JobRepository;
//import com.jobportal.repository.ResumeRepository;
//import com.jobportal.repository.UserRepository;
//
//@ExtendWith(MockitoExtension.class)
//class ApplicationServiceTests {
//
//    @Mock private ApplicationRepository applicationRepository;
//    @Mock private JobRepository jobRepository;
//    @Mock private UserRepository userRepository;
//    @Mock private ResumeRepository resumeRepository;
//    @Mock private NotificationService notificationService;
//
//    @InjectMocks
//    private ApplicationService applicationService;
//
//    private User candidate() {
//        Role role = new Role();
//        role.setName(RoleName.ROLE_CANDIDATE);
//        User user = new User();
//        user.setId(2L);
//        user.setFullName("Asha");
//        user.setRole(role);
//        return user;
//    }
//
//    private Job openJob() {
//        User recruiter = new User();
//        recruiter.setId(10L);
//        Job job = new Job();
//        job.setTitle("Java Developer");
//        job.setStatus(JobStatus.OPEN);
//        job.setPostedBy(recruiter);
//        return job;
//    }
//
//    @Test
//    void shouldRejectApplicationToClosedJob() {
//        Job job = openJob();
//        job.setStatus(JobStatus.CLOSED);
//        when(jobRepository.findById(1L)).thenReturn(Optional.of(job));
//
//        assertThrows(BusinessRuleException.class,
//                () -> applicationService.apply(1L, 2L, 3L, "Hi"));
//
//        verify(applicationRepository, never()).save(any());
//    }
//
//    @Test
//    void shouldRejectDuplicateApplication() {
//        when(jobRepository.findById(1L)).thenReturn(Optional.of(openJob()));
//        when(userRepository.findById(2L)).thenReturn(Optional.of(candidate()));
//        when(applicationRepository.existsByJobIdAndCandidateId(1L, 2L)).thenReturn(true);
//
//        assertThrows(DuplicateResourceException.class,
//                () -> applicationService.apply(1L, 2L, 3L, "Hi"));
//
//        verify(applicationRepository, never()).save(any());
//    }
//
//    @Test
//    void shouldApplySuccessfullyAndNotifyRecruiter() {
//        User candidate = candidate();
//        Resume resume = new Resume();
//        resume.setUser(candidate);
//
//        when(jobRepository.findById(1L)).thenReturn(Optional.of(openJob()));
//        when(userRepository.findById(2L)).thenReturn(Optional.of(candidate));
//        when(applicationRepository.existsByJobIdAndCandidateId(1L, 2L)).thenReturn(false);
//        when(resumeRepository.findById(3L)).thenReturn(Optional.of(resume));
//        when(applicationRepository.save(any(Application.class)))
//                .thenAnswer(invocation -> invocation.getArgument(0));
//
//        Application result = applicationService.apply(1L, 2L, 3L, "Hello");
//
//        assertEquals(ApplicationStatus.APPLIED, result.getStatus());
//        verify(notificationService).createNotification(
//                any(User.class), any(String.class), org.mockito.ArgumentMatchers.eq(NotificationType.APPLICATION_RECEIVED));
//    }
//private Application applicationOf(User candidateUser, ApplicationStatus status) {
//    Application app = new Application();
//    app.setCandidate(candidateUser);
//    app.setJob(openJob());
//    app.setStatus(status);
//    return app;
//}
//
//@Test
//void shouldRejectWithdrawOfAnotherCandidatesApplication() {
//    when(applicationRepository.findById(1L))
//            .thenReturn(Optional.of(applicationOf(candidate(), ApplicationStatus.APPLIED)));
//
//    assertThrows(com.jobportal.exception.ForbiddenActionException.class,
//            () -> applicationService.withdraw(1L, 99L));
//}
//
//@Test
//void shouldRejectWithdrawOfRejectedApplication() {
//    when(applicationRepository.findById(1L))
//            .thenReturn(Optional.of(applicationOf(candidate(), ApplicationStatus.REJECTED)));
//
//    assertThrows(BusinessRuleException.class, () -> applicationService.withdraw(1L, 2L));
//}
//
//@Test
//void shouldWithdrawAndNotifyRecruiter() {
//    Application app = applicationOf(candidate(), ApplicationStatus.SHORTLISTED);
//    when(applicationRepository.findById(1L)).thenReturn(Optional.of(app));
//
//    ApplicationResponse response = applicationService.withdraw(1L, 2L);
//
//    assertEquals(ApplicationStatus.WITHDRAWN, response.status());
//    verify(notificationService).createNotification(
//            any(User.class), any(String.class), org.mockito.ArgumentMatchers.eq(NotificationType.STATUS_CHANGED));
//}
////}