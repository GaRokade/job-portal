//package com.jobportal.service;
//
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
//import com.jobportal.dto.JobRequest;
//import com.jobportal.entity.Role;
//import com.jobportal.entity.User;
//import com.jobportal.enums.JobType;
//import com.jobportal.enums.RecruiterStatus;
//import com.jobportal.enums.RoleName;
//import com.jobportal.exception.ForbiddenActionException;
//import com.jobportal.repository.ApplicationRepository;
//import com.jobportal.repository.JobRepository;
//import com.jobportal.repository.UserRepository;
//
//@ExtendWith(MockitoExtension.class)
//class JobServiceTests {
//
//    @Mock private JobRepository jobRepository;
//    @Mock private UserRepository userRepository;
//    @Mock private ApplicationRepository applicationRepository;
//    @Mock private SkillService skillService;
//
//    @InjectMocks
//    private JobService jobService;
//
//    private JobRequest request() {
//        return new JobRequest("Java Dev", "Build APIs", "Pune", JobType.FULL_TIME,
//                null, null, null, null, null, null);
//    }
//
//    private User recruiter(RecruiterStatus status) {
//        Role role = new Role();
//        role.setName(RoleName.ROLE_RECRUITER);
//        User u = new User();
//        u.setId(1L);
//        u.setRole(role);
//        u.setRecruiterStatus(status);
//        return u;
//    }
//
//    @Test
//    void shouldRejectJobFromPendingRecruiter() {
//        when(userRepository.findById(1L)).thenReturn(Optional.of(recruiter(RecruiterStatus.PENDING)));
//
//        assertThrows(ForbiddenActionException.class, () -> jobService.createJob(request(), 1L));
//        verify(jobRepository, never()).save(any());
//    }
//
//    @Test
//    void shouldRejectJobFromRecruiterWithNoStatus() {
//        when(userRepository.findById(1L)).thenReturn(Optional.of(recruiter(null)));
//
//        assertThrows(ForbiddenActionException.class, () -> jobService.createJob(request(), 1L));
//    }
//}