//package com.jobportal.service;
//
//import static org.junit.jupiter.api.Assertions.assertEquals;
//import static org.junit.jupiter.api.Assertions.assertFalse;
//import static org.junit.jupiter.api.Assertions.assertThrows;
//import static org.mockito.ArgumentMatchers.any;
//import static org.mockito.ArgumentMatchers.anyString;
//import static org.mockito.ArgumentMatchers.eq;
//import static org.mockito.Mockito.never;
//import static org.mockito.Mockito.verify;
//import static org.mockito.Mockito.when;
//
//import java.util.Collections;
//import java.util.Optional;
//
//import org.junit.jupiter.api.Test;
//import org.junit.jupiter.api.extension.ExtendWith;
//import org.mockito.InjectMocks;
//import org.mockito.Mock;
//import org.mockito.junit.jupiter.MockitoExtension;
//
//import com.jobportal.dto.AdminStatsResponse;
//import com.jobportal.dto.AdminUserResponse;
//import com.jobportal.entity.Role;
//import com.jobportal.entity.User;
//import com.jobportal.enums.AuditAction;
//import com.jobportal.enums.NotificationType;
//import com.jobportal.enums.RecruiterStatus;
//import com.jobportal.enums.RoleName;
//import com.jobportal.exception.BusinessRuleException;
//import com.jobportal.repository.ApplicationRepository;
//import com.jobportal.repository.JobRepository;
//import com.jobportal.repository.UserRepository;
//
//@ExtendWith(MockitoExtension.class)
//class AdminServiceTests {
//
//    @Mock private UserRepository userRepository;
//    @Mock private JobRepository jobRepository;
//    @Mock private ApplicationRepository applicationRepository;
//    @Mock private AuditService auditService;
//    @Mock private NotificationService notificationService;
//
//    @InjectMocks
//    private AdminService adminService;
//
//    private User user(Long id, RoleName roleName) {
//        Role role = new Role();
//        role.setName(roleName);
//        User u = new User();
//        u.setId(id);
//        u.setFullName("User " + id);
//        u.setEmail("user" + id + "@test.com");
//        u.setRole(role);
//        u.setEnabled(true);
//        return u;
//    }
//
//    @Test
//    void shouldNotAllowAdminToBlockSelf() {
//        when(userRepository.findById(1L)).thenReturn(Optional.of(user(1L, RoleName.ROLE_ADMIN)));
//
//        assertThrows(BusinessRuleException.class, () -> adminService.blockUser(1L, 1L));
//        verify(auditService, never()).record(any(), any(), any(), any(), any());
//    }
//
//    @Test
//    void shouldNotAllowBlockingAnotherAdmin() {
//        when(userRepository.findById(2L)).thenReturn(Optional.of(user(2L, RoleName.ROLE_ADMIN)));
//
//        assertThrows(BusinessRuleException.class, () -> adminService.blockUser(1L, 2L));
//    }
//
//    @Test
//    void shouldBlockCandidateAndWriteAuditLog() {
//        when(userRepository.findById(3L)).thenReturn(Optional.of(user(3L, RoleName.ROLE_CANDIDATE)));
//
//        AdminUserResponse response = adminService.blockUser(1L, 3L);
//
//        assertFalse(response.enabled());
//        verify(auditService).record(eq(1L), eq(AuditAction.USER_BLOCKED), eq("USER"), eq(3L), anyString());
//    }
//
//    @Test
//    void shouldApproveRecruiterAndNotifyThem() {
//        User recruiter = user(4L, RoleName.ROLE_RECRUITER);
//        recruiter.setRecruiterStatus(RecruiterStatus.PENDING);
//        when(userRepository.findById(4L)).thenReturn(Optional.of(recruiter));
//
//        AdminUserResponse response = adminService.approveRecruiter(1L, 4L);
//
//        assertEquals(RecruiterStatus.APPROVED, response.recruiterStatus());
//        verify(notificationService).createNotification(eq(recruiter), anyString(), eq(NotificationType.SYSTEM));
//        verify(auditService).record(eq(1L), eq(AuditAction.RECRUITER_APPROVED), eq("USER"), eq(4L), anyString());
//    }
//
//    @Test
//    void shouldRejectApprovingANonRecruiter() {
//        when(userRepository.findById(3L)).thenReturn(Optional.of(user(3L, RoleName.ROLE_CANDIDATE)));
//
//        assertThrows(BusinessRuleException.class, () -> adminService.approveRecruiter(1L, 3L));
//    }
//
//    @Test
//    void shouldZeroFillStatistics() {
//        when(userRepository.countUsersByRole())
//                .thenReturn(Collections.singletonList(new Object[] { RoleName.ROLE_CANDIDATE, 2L }));
//        when(userRepository.count()).thenReturn(2L);
//
//        AdminStatsResponse stats = adminService.getStats();
//
//        assertEquals(2L, stats.usersByRole().get(RoleName.ROLE_CANDIDATE));
//        assertEquals(0L, stats.usersByRole().get(RoleName.ROLE_ADMIN));
//        assertEquals(0L, stats.jobsByStatus().get(com.jobportal.enums.JobStatus.OPEN));
//    }
//}