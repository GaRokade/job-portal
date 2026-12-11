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
//import org.mockito.ArgumentCaptor;
//import org.mockito.InjectMocks;
//import org.mockito.Mock;
//import org.mockito.junit.jupiter.MockitoExtension;
//import org.springframework.core.io.ByteArrayResource;
//import org.springframework.mock.web.MockMultipartFile;
//
//import com.jobportal.dto.ResumeDownload;
//import com.jobportal.dto.ResumeResponse;
//import com.jobportal.entity.Resume;
//import com.jobportal.entity.User;
//import com.jobportal.enums.ApplicationStatus;
//import com.jobportal.exception.BusinessRuleException;
//import com.jobportal.exception.ForbiddenActionException;
//import com.jobportal.repository.ApplicationRepository;
//import com.jobportal.repository.ResumeRepository;
//import com.jobportal.repository.UserRepository;
//import com.jobportal.service.FileStorageService.StoredFile;
//
//@ExtendWith(MockitoExtension.class)
//class ResumeServiceTests {
//
//    @Mock private ResumeRepository resumeRepository;
//    @Mock private UserRepository userRepository;
//    @Mock private ApplicationRepository applicationRepository;
//    @Mock private FileStorageService fileStorage;
//
//    @InjectMocks
//    private ResumeService resumeService;
//
//    private User user(Long id) {
//        User u = new User();
//        u.setId(id);
//        return u;
//    }
//
//    private Resume resumeOwnedBy(Long ownerId) {
//        Resume r = new Resume();
//        r.setId(7L);
//        r.setUser(user(ownerId));
//        r.setFilePath("stored-name.pdf");
//        r.setOriginalFileName("cv.pdf");
//        r.setFileType("application/pdf");
//        r.setFileSize(100L);
//        return r;
//    }
//
//    private MockMultipartFile anyFile() {
//        return new MockMultipartFile("file", "cv.pdf", "application/pdf", new byte[] { 1 });
//    }
//
//    @Test
//    void shouldRefuseUploadWhenLimitReached() {
//        when(userRepository.findById(4L)).thenReturn(Optional.of(user(4L)));
//        when(resumeRepository.countByUserId(4L)).thenReturn(5L);
//
//        assertThrows(BusinessRuleException.class, () -> resumeService.upload(4L, anyFile()));
//        verify(fileStorage, never()).store(any());
//    }
//
//    @Test
//    void shouldStoreOnlyTheGeneratedNameInTheDatabase() {
//        when(userRepository.findById(4L)).thenReturn(Optional.of(user(4L)));
//        when(resumeRepository.countByUserId(4L)).thenReturn(0L);
//        when(fileStorage.store(any())).thenReturn(
//                new StoredFile("uuid-1.pdf", "My CV.pdf", "application/pdf", 100L));
//        when(resumeRepository.save(any(Resume.class))).thenAnswer(inv -> inv.getArgument(0));
//
//        ResumeResponse response = resumeService.upload(4L, anyFile());
//
//        ArgumentCaptor<Resume> captor = ArgumentCaptor.forClass(Resume.class);
//        verify(resumeRepository).save(captor.capture());
//        assertEquals("uuid-1.pdf", captor.getValue().getFilePath());
//        assertEquals("My CV.pdf", response.fileName());
//    }
//
//    @Test
//    void shouldRefuseDeletingAnotherUsersResume() {
//        when(resumeRepository.findById(7L)).thenReturn(Optional.of(resumeOwnedBy(4L)));
//
//        assertThrows(ForbiddenActionException.class, () -> resumeService.delete(99L, 7L));
//        verify(resumeRepository, never()).delete(any());
//    }
//
//    @Test
//    void shouldRefuseDeletingAResumeUsedInAnApplication() {
//        when(resumeRepository.findById(7L)).thenReturn(Optional.of(resumeOwnedBy(4L)));
//        when(applicationRepository.existsByResumeId(7L)).thenReturn(true);
//
//        assertThrows(BusinessRuleException.class, () -> resumeService.delete(4L, 7L));
//        verify(resumeRepository, never()).delete(any());
//        verify(fileStorage, never()).delete(any());
//    }
//
//    @Test
//    void shouldDeleteRowAndFileForAnUnusedResume() {
//        Resume resume = resumeOwnedBy(4L);
//        when(resumeRepository.findById(7L)).thenReturn(Optional.of(resume));
//        when(applicationRepository.existsByResumeId(7L)).thenReturn(false);
//
//        resumeService.delete(4L, 7L);
//
//        verify(resumeRepository).delete(resume);
//        verify(fileStorage).delete("stored-name.pdf");   // no transaction in a unit test, so it runs at once
//    }
//
//    @Test
//    void shouldRefuseDownloadForAStranger() {
//        when(resumeRepository.findById(7L)).thenReturn(Optional.of(resumeOwnedBy(4L)));
//
//        assertThrows(ForbiddenActionException.class, () -> resumeService.download(7L, 99L));
//        verify(fileStorage, never()).load(any());
//    }
//
//    @Test
//    void shouldAllowDownloadForARecruiterWhoReceivedItInAnApplication() {
//        when(resumeRepository.findById(7L)).thenReturn(Optional.of(resumeOwnedBy(4L)));
//        when(applicationRepository.existsByResumeIdAndJobPostedByIdAndStatusNot(
//                7L, 10L, ApplicationStatus.WITHDRAWN)).thenReturn(true);
//        when(fileStorage.load("stored-name.pdf")).thenReturn(new ByteArrayResource(new byte[] { 1 }));
//
//        ResumeDownload download = resumeService.download(7L, 10L);
//
//        assertEquals("cv.pdf", download.fileName());
//    }
//
//    @Test
//    void shouldAllowTheOwnerToDownload() {
//        when(resumeRepository.findById(7L)).thenReturn(Optional.of(resumeOwnedBy(4L)));
//        when(fileStorage.load("stored-name.pdf")).thenReturn(new ByteArrayResource(new byte[] { 1 }));
//
//        ResumeDownload download = resumeService.download(7L, 4L);
//
//        assertEquals("application/pdf", download.contentType());
//        verify(applicationRepository, never()).existsByResumeIdAndJobPostedByIdAndStatusNot(any(), any(), any());
//    }
//}