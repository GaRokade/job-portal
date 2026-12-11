package com.jobportal.util;

import java.util.Locale;
import java.util.Optional;

/** The only resume formats we accept, with the first bytes ("magic bytes") each real file starts with. */
public enum ResumeFileType {

    PDF("pdf", "application/pdf",
            new int[] { 0x25, 0x50, 0x44, 0x46, 0x2D }),                       // "%PDF-"
    DOC("doc", "application/msword",
            new int[] { 0xD0, 0xCF, 0x11, 0xE0, 0xA1, 0xB1, 0x1A, 0xE1 }),     // old Office (OLE2) container
    DOCX("docx", "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
            new int[] { 0x50, 0x4B, 0x03, 0x04 });                             // ZIP container ("PK")

    private final String extension;
    private final String contentType;
    private final int[] signature;

    ResumeFileType(String extension, String contentType, int[] signature) {
        this.extension = extension;
        this.contentType = contentType;
        this.signature = signature;
    }

    public String extension() {
        return extension;
    }

    public String contentType() {
        return contentType;
    }

    public boolean matchesSignature(byte[] header) {
        if (header == null || header.length < signature.length) {
            return false;
        }
        for (int i = 0; i < signature.length; i++) {
            if ((header[i] & 0xFF) != signature[i]) {
                return false;
            }
        }
        return true;
    }

    public static Optional<ResumeFileType> fromFileName(String fileName) {
        int dot = fileName.lastIndexOf('.');
        if (dot < 0 || dot == fileName.length() - 1) {
            return Optional.empty();
        }
        String ext = fileName.substring(dot + 1).toLowerCase(Locale.ROOT);
        for (ResumeFileType type : values()) {
            if (type.extension.equals(ext)) {
                return Optional.of(type);
            }
        }
        return Optional.empty();
    }
}