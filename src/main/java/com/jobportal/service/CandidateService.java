package com.jobportal.service;

import java.util.EnumMap;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.jobportal.dto.CandidateDashboardResponse;
import com.jobportal.dto.CandidateProfileRequest;
import com.jobportal.dto.CandidateProfileResponse;
import com.jobportal.entity.CandidateProfile;
import com.jobportal.entity.Skill;
import com.jobportal.entity.User;
import com.jobportal.enums.ApplicationStatus;
import com.jobportal.exception.ResourceNotFoundException;
import com.jobportal.repository.ApplicationRepository;
import com.jobportal.repository.CandidateProfileRepository;
import com.jobportal.repository.NotificationRepository;
import com.jobportal.repository.ResumeRepository;
import com.jobportal.repository.SavedJobRepository;
import com.jobportal.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CandidateService {

    private static final int COMPLETION_CHECKS = 7;

    private final UserRepository userRepository;
    private final CandidateProfileRepository profileRepository;
    private final ResumeRepository resumeRepository;
    private final ApplicationRepository applicationRepository;
    private final SavedJobRepository savedJobRepository;
    private final NotificationRepository notificationRepository;
    private final SkillService skillService;

    @Transactional(readOnly = true)
    public CandidateProfileResponse getProfile(Long userId) {
        User user = loadUser(userId);
        CandidateProfile profile = profileRepository.findByUserId(userId).orElse(null);
        return toResponse(user, profile);
    }

    @Transactional
    public CandidateProfileResponse updateProfile(Long userId, CandidateProfileRequest r) {
        User user = loadUser(userId);

        // user is a managed entity: dirty checking saves these changes at commit
        user.setFullName(r.fullName().trim());
        user.setPhone(r.phone());
        user.setSkills(skillService.findOrCreateSkills(r.skills()));

        CandidateProfile profile = profileRepository.findByUserId(userId)
                .orElseGet(() -> {
                    CandidateProfile created = new CandidateProfile();
                    created.setUser(user);
                    return created;
                });
        profile.setHeadline(r.headline());
        profile.setSummary(r.summary());
        profile.setLocation(r.location());
        profile.setTotalExperienceYears(r.totalExperienceYears());
        profile.setCurrentCompany(r.currentCompany());
        profile.setExpectedSalary(r.expectedSalary());
        profile.setLinkedinUrl(r.linkedinUrl());
        profileRepository.save(profile);

        return toResponse(user, profile);
    }

    @Transactional(readOnly = true)
    public CandidateDashboardResponse getDashboard(Long userId) {
        Map<ApplicationStatus, Long> byStatus = new EnumMap<>(ApplicationStatus.class);
        for (ApplicationStatus status : ApplicationStatus.values()) {
            byStatus.put(status, 0L);
        }
        for (Object[] row : applicationRepository.countByStatusForCandidate(userId)) {
            byStatus.put((ApplicationStatus) row[0], (Long) row[1]);
        }
        long total = byStatus.values().stream().mapToLong(Long::longValue).sum();

        return new CandidateDashboardResponse(
                total,
                byStatus,
                savedJobRepository.countByUserId(userId),
                notificationRepository.countByUserIdAndReadFalse(userId));
    }

    // ---------- helpers ----------

    private User loadUser(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id " + userId));
    }

    private CandidateProfileResponse toResponse(User user, CandidateProfile p) {
        Set<String> skills = user.getSkills().stream().map(Skill::getName).collect(Collectors.toSet());
        return new CandidateProfileResponse(
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                user.getPhone(),
                p == null ? null : p.getHeadline(),
                p == null ? null : p.getSummary(),
                p == null ? null : p.getLocation(),
                p == null ? null : p.getTotalExperienceYears(),
                p == null ? null : p.getCurrentCompany(),
                p == null ? null : p.getExpectedSalary(),
                p == null ? null : p.getLinkedinUrl(),
                skills,
                calculateCompletion(user, p, skills));
    }

    /** Seven checks, each worth the same share: phone, headline, summary, location, experience, skills, resume. */
    private int calculateCompletion(User user, CandidateProfile p, Set<String> skills) {
        int filled = 0;
        if (hasText(user.getPhone())) filled++;
        if (p != null && hasText(p.getHeadline())) filled++;
        if (p != null && hasText(p.getSummary())) filled++;
        if (p != null && hasText(p.getLocation())) filled++;
        if (p != null && p.getTotalExperienceYears() != null) filled++;
        if (!skills.isEmpty()) filled++;
        if (resumeRepository.existsByUserId(user.getId())) filled++;
        return filled * 100 / COMPLETION_CHECKS;
    }

    private boolean hasText(String value) {
        return value != null && !value.isBlank();
    }
}