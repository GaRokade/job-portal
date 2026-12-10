//package com.jobportal.service;
//
//import static org.junit.jupiter.api.Assertions.assertEquals;
//import static org.junit.jupiter.api.Assertions.assertNull;
//import static org.mockito.ArgumentMatchers.any;
//import static org.mockito.Mockito.lenient;
//import static org.mockito.Mockito.verify;
//import static org.mockito.Mockito.when;
//
//import java.util.Optional;
//import java.util.Set;
//
//import org.junit.jupiter.api.Test;
//import org.junit.jupiter.api.extension.ExtendWith;
//import org.mockito.InjectMocks;
//import org.mockito.Mock;
//import org.mockito.junit.jupiter.MockitoExtension;
//
//import com.jobportal.dto.CandidateProfileRequest;
//import com.jobportal.dto.CandidateProfileResponse;
//import com.jobportal.entity.CandidateProfile;
//import com.jobportal.entity.Skill;
//import com.jobportal.entity.User;
//import com.jobportal.repository.ApplicationRepository;
//import com.jobportal.repository.CandidateProfileRepository;
//import com.jobportal.repository.NotificationRepository;
//import com.jobportal.repository.ResumeRepository;
//import com.jobportal.repository.SavedJobRepository;
//import com.jobportal.repository.UserRepository;
//
//@ExtendWith(MockitoExtension.class)
//class CandidateServiceTests {
//
//    @Mock private UserRepository userRepository;
//    @Mock private CandidateProfileRepository profileRepository;
//    @Mock private ResumeRepository resumeRepository;
//    @Mock private ApplicationRepository applicationRepository;
//    @Mock private SavedJobRepository savedJobRepository;
//    @Mock private NotificationRepository notificationRepository;
//    @Mock private SkillService skillService;
//
//    @InjectMocks
//    private CandidateService candidateService;
//
//    private User user() {
//        User u = new User();
//        u.setId(4L);
//        u.setFullName("Asha");
//        u.setEmail("asha@test.com");
//        return u;
//    }
//
//    @Test
//    void shouldReturnEmptyProfileWithoutCreatingOne() {
//        when(userRepository.findById(4L)).thenReturn(Optional.of(user()));
//        when(profileRepository.findByUserId(4L)).thenReturn(Optional.empty());
//        lenient().when(resumeRepository.existsByUserId(4L)).thenReturn(false);
//
//        CandidateProfileResponse response = candidateService.getProfile(4L);
//
//        assertNull(response.headline());
//        assertEquals(0, response.profileCompletion());
//        org.mockito.Mockito.verify(profileRepository, org.mockito.Mockito.never()).save(any());
//    }
//
//    @Test
//    void shouldCreateProfileOnFirstUpdateAndComputeCompletion() {
//        Skill java = new Skill();
//        java.setName("Java");
//        when(userRepository.findById(4L)).thenReturn(Optional.of(user()));
//        when(profileRepository.findByUserId(4L)).thenReturn(Optional.empty());
//        when(skillService.findOrCreateSkills(Set.of("Java"))).thenReturn(Set.of(java));
//        when(resumeRepository.existsByUserId(4L)).thenReturn(false);
//
//        CandidateProfileRequest request = new CandidateProfileRequest(
//                "Asha Patil", "9876543210", "Java Developer", "Fresher", "Pune",
//                1, null, null, null, Set.of("Java"));
//
//        CandidateProfileResponse response = candidateService.updateProfile(4L, request);
//
//        verify(profileRepository).save(any(CandidateProfile.class));
//        assertEquals("Asha Patil", response.fullName());
//        assertEquals(Set.of("Java"), response.skills());
//        // phone, headline, summary, location, experience, skills = 6 of 7 checks (no resume)
//        assertEquals(85, response.profileCompletion());
//    }
//}