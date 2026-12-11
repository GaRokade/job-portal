package com.jobportal.service;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.jobportal.exception.BusinessRuleException;
import com.jobportal.exception.ResourceNotFoundException;
import com.jobportal.util.ResumeFileType;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class FileStorageService {

    public static final long MAX_BYTES = 5L * 1024 * 1024;
    private static final int MAX_NAME_LENGTH = 150;
    private static final int HEADER_BYTES = 8;

    private final Path root;

    /** What we return after a successful store. */
    public record StoredFile(String storedName, String originalName, String contentType, long size) {
    }

    public FileStorageService(@Value("${app.storage.resume-dir}") String directory) {
        this.root = Path.of(directory).toAbsolutePath().normalize();
        try {
            Files.createDirectories(root);
        } catch (IOException e) {
            throw new IllegalStateException("Cannot create the upload directory " + root, e);
        }
    }

    public StoredFile store(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BusinessRuleException("Please choose a non-empty file");
        }
        if (file.getSize() > MAX_BYTES) {
            throw new BusinessRuleException("File is too large. Maximum size is 5 MB");
        }

        String originalName = sanitizeName(file.getOriginalFilename());
        ResumeFileType type = ResumeFileType.fromFileName(originalName)
                .orElseThrow(() -> new BusinessRuleException("Only PDF, DOC and DOCX files are allowed"));

        // Trust the file's real content, not its name or the Content-Type header
        byte[] header;
        try (InputStream in = file.getInputStream()) {
            header = in.readNBytes(HEADER_BYTES);
        } catch (IOException e) {
            throw new BusinessRuleException("Could not read the uploaded file");
        }
        if (!type.matchesSignature(header)) {
            throw new BusinessRuleException("The file content does not match its extension");
        }

        String storedName = UUID.randomUUID() + "." + type.extension();
        Path target = resolveSafely(storedName);
        try (InputStream in = file.getInputStream()) {
            Files.copy(in, target);   // fails if the file already exists (it never should)
        } catch (IOException e) {
            throw new IllegalStateException("Could not store the uploaded file", e);
        }
        return new StoredFile(storedName, originalName, type.contentType(), file.getSize());
    }

    public Resource load(String storedName) {
        Path path = resolveSafely(storedName);
        if (path == null || !Files.isRegularFile(path) || !Files.isReadable(path)) {
            throw new ResourceNotFoundException("The resume file is not available");
        }
        return new FileSystemResource(path);
    }

    public void delete(String storedName) {
        try {
            Path path = resolveSafely(storedName);
            if (path != null) {
                Files.deleteIfExists(path);
            }
        } catch (IOException e) {
            log.warn("Could not delete file {}: {}", storedName, e.getMessage());
        }
    }

    // ---------- helpers ----------

    /** Resolves a name inside the upload folder. Returns null if the result would escape that folder. */
    private Path resolveSafely(String storedName) {
        try {
            Path path = root.resolve(storedName).normalize();
            if (!path.startsWith(root) || path.equals(root)) {
                log.warn("Rejected a path outside the upload directory: {}", storedName);
                return null;
            }
            return path;
        } catch (InvalidPathException e) {
            return null;
        }
    }

    /** Keeps only the last path segment and replaces unusual characters. Used for display only. */
    private String sanitizeName(String raw) {
        if (raw == null || raw.isBlank()) {
            throw new BusinessRuleException("The file name is missing");
        }
        String name = raw.substring(Math.max(raw.lastIndexOf('/'), raw.lastIndexOf('\\')) + 1);
        name = name.replaceAll("[^\\p{L}\\p{N} ._()\\-]", "_").trim();

        if (name.length() > MAX_NAME_LENGTH) {
            int dot = name.lastIndexOf('.');
            String ext = (dot >= 0 && name.length() - dot <= 6) ? name.substring(dot) : "";
            name = name.substring(0, MAX_NAME_LENGTH - ext.length()) + ext;
        }
        if (name.isEmpty() || name.startsWith(".")) {
            throw new BusinessRuleException("The file name is not valid");
        }
        return name;
    }
}