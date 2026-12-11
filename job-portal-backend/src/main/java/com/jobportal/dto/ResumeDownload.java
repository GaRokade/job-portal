package com.jobportal.dto;

import org.springframework.core.io.Resource;

public record ResumeDownload(Resource resource, String fileName, String contentType, long size) {
}