package com.jobportal.service;

import java.util.List;

import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import com.jobportal.dto.ResumeDownload;
import com.jobportal.dto.ResumeResponse;
import com.jobportal.entity.Resume;
import com.jobportal.entity.User;
import com.jobportal.enums.ApplicationStatus;
import com.jobportal.exception.BusinessRuleException;
import com.jobportal.exception.ForbiddenActionException;
import com.jobportal.exception.ResourceNotFoundException;
import com.jobportal.repository.ApplicationRepository;
import com.jobportal.repository.ResumeRepository;
import com.jobportal.repository.UserRepository;
import com.jobportal.service.FileStorageService.StoredFile;
import com.jobportal.util.TransactionCallbacks;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ResumeService {

    private static final int MAX_RESUMES_PER_USER = 5;

    private final ResumeRepository resumeRepository;
    private final UserRepository userRepository;
    private final ApplicationRepository applicationRepository;
    private final FileStorageService fileStorage;

    @Transactional
    public ResumeResponse upload(Long userId, MultipartFile file) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id " + userId));

        if (resumeRepository.countByUserId(userId) >= MAX_RESUMES_PER_USER) {
            throw new BusinessRuleException(
                    "You can store at most " + MAX_RESUMES_PER_USER + " resumes. Delete an unused one first");
        }

        StoredFile stored = fileStorage.store(file);
        // If anything below fails and the transaction rolls back, don't leave an orphan file behind
        TransactionCallbacks.afterRollback(() -> fileStorage.delete(stored.storedName()));

        Resume resume = new Resume();
        resume.setUser(user);
        resume.setFilePath(stored.storedName());          // only the generated name, never a full path
        resume.setOriginalFileName(stored.originalName());
        resume.setFileType(stored.contentType());
        resume.setFileSize(stored.size());
        return ResumeResponse.from(resumeRepository.save(resume));
    }

    @Transactional(readOnly = true)
    public List<ResumeResponse> getMyResumes(Long userId) {
        return resumeRepository.findByUserIdOrderByCreatedAtDesc(userId).stream()
                .map(ResumeResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public ResumeDownload download(Long resumeId, Long requesterId) {
        Resume resume = loadResume(resumeId);

        boolean isOwner = resume.getUser().getId().equals(requesterId);
        boolean isReceivingRecruiter = !isOwner
                && applicationRepository.existsByResumeIdAndJobPostedByIdAndStatusNot(
                        resumeId, requesterId, ApplicationStatus.WITHDRAWN);
        if (!isOwner && !isReceivingRecruiter) {
            throw new ForbiddenActionException("You do not have access to this resume");
        }

        Resource resource = fileStorage.load(resume.getFilePath());
        return new ResumeDownload(resource, resume.getOriginalFileName(), resume.getFileType(), resume.getFileSize());
    }

    @Transactional
    public void delete(Long userId, Long resumeId) {
        Resume resume = loadResume(resumeId);
        if (!resume.getUser().getId().equals(userId)) {
            throw new ForbiddenActionException("You can only delete your own resumes");
        }
        if (applicationRepository.existsByResumeId(resumeId)) {
            throw new BusinessRuleException("This resume was used in an application and cannot be deleted");
        }

        resumeRepository.delete(resume);
        String storedName = resume.getFilePath();
        // Remove the file only once the database change is committed
        TransactionCallbacks.afterCommit(() -> fileStorage.delete(storedName));
    }

    private Resume loadResume(Long resumeId) {
        return resumeRepository.findById(resumeId)
                .orElseThrow(() -> new ResourceNotFoundException("Resume not found with id " + resumeId));
    }
}