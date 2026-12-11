//package com.jobportal.service;
//
//import static org.junit.jupiter.api.Assertions.assertEquals;
//import static org.junit.jupiter.api.Assertions.assertFalse;
//import static org.junit.jupiter.api.Assertions.assertNotEquals;
//import static org.junit.jupiter.api.Assertions.assertThrows;
//import static org.junit.jupiter.api.Assertions.assertTrue;
//
//import java.io.IOException;
//import java.nio.charset.StandardCharsets;
//import java.nio.file.Files;
//import java.nio.file.Path;
//
//import org.junit.jupiter.api.BeforeEach;
//import org.junit.jupiter.api.Test;
//import org.junit.jupiter.api.io.TempDir;
//import org.springframework.mock.web.MockMultipartFile;
//
//import com.jobportal.exception.BusinessRuleException;
//import com.jobportal.exception.ResourceNotFoundException;
//import com.jobportal.service.FileStorageService.StoredFile;
//
//class FileStorageServiceTests {
//
//    @TempDir
//    Path tempDir;
//
//    private FileStorageService storage;
//
//    @BeforeEach
//    void setUp() {
//        storage = new FileStorageService(tempDir.toString());
//    }
//
//    private MockMultipartFile pdf(String fileName) {
//        return new MockMultipartFile("file", fileName, "application/pdf",
//                "%PDF-1.4 test content".getBytes(StandardCharsets.ISO_8859_1));
//    }
//
//    @Test
//    void shouldStoreValidPdfUnderARandomName() {
//        StoredFile stored = storage.store(pdf("My CV.pdf"));
//
//        assertEquals("My CV.pdf", stored.originalName());
//        assertEquals("application/pdf", stored.contentType());
//        assertNotEquals("My CV.pdf", stored.storedName());
//        assertTrue(stored.storedName().endsWith(".pdf"));
//        assertTrue(Files.exists(tempDir.resolve(stored.storedName())));
//    }
//
//    @Test
//    void shouldAcceptDocxByItsZipSignature() {
//        MockMultipartFile docx = new MockMultipartFile("file", "cv.docx", "application/octet-stream",
//                new byte[] { 0x50, 0x4B, 0x03, 0x04, 0x14, 0x00, 0x00, 0x00 });
//
//        StoredFile stored = storage.store(docx);
//
//        assertTrue(stored.contentType().contains("wordprocessingml"));
//    }
//
//    @Test
//    void shouldRejectDisallowedExtension() {
//        MockMultipartFile exe = new MockMultipartFile("file", "malware.exe", "application/pdf",
//                "MZ-not-a-resume".getBytes(StandardCharsets.ISO_8859_1));
//
//        assertThrows(BusinessRuleException.class, () -> storage.store(exe));
//    }
//
//    @Test
//    void shouldRejectFileWhoseContentDoesNotMatchItsExtension() {
//        MockMultipartFile fake = new MockMultipartFile("file", "fake.pdf", "application/pdf",
//                "this is just text".getBytes(StandardCharsets.ISO_8859_1));
//
//        assertThrows(BusinessRuleException.class, () -> storage.store(fake));
//    }
//
//    @Test
//    void shouldRejectEmptyFile() {
//        MockMultipartFile empty = new MockMultipartFile("file", "cv.pdf", "application/pdf", new byte[0]);
//
//        assertThrows(BusinessRuleException.class, () -> storage.store(empty));
//    }
//
//    @Test
//    void shouldRejectFileOverTheLimit() {
//        byte[] big = new byte[(int) FileStorageService.MAX_BYTES + 1];
//        byte[] header = "%PDF-1.4".getBytes(StandardCharsets.ISO_8859_1);
//        System.arraycopy(header, 0, big, 0, header.length);
//
//        assertThrows(BusinessRuleException.class,
//                () -> storage.store(new MockMultipartFile("file", "big.pdf", "application/pdf", big)));
//    }
//
//    @Test
//    void shouldStripPathsFromTheOriginalName() {
//        StoredFile stored = storage.store(pdf("..\\..\\evil/cv.pdf"));
//
//        assertEquals("cv.pdf", stored.originalName());
//        assertFalse(stored.storedName().contains(".."));
//    }
//
//    @Test
//    void shouldRejectNameWithoutExtension() {
//        assertThrows(BusinessRuleException.class, () -> storage.store(pdf("resume")));
//    }
//
//    @Test
//    void shouldRefuseToLoadPathsOutsideTheUploadFolder() {
//        assertThrows(ResourceNotFoundException.class, () -> storage.load("../../etc/passwd"));
//        assertThrows(ResourceNotFoundException.class, () -> storage.load("/tmp/asha_resume.pdf"));
//    }
//
//    @Test
//    void shouldDeleteStoredFile() throws IOException {
//        StoredFile stored = storage.store(pdf("cv.pdf"));
//
//        storage.delete(stored.storedName());
//
//        assertFalse(Files.exists(tempDir.resolve(stored.storedName())));
//    }
//}