package com.recruitflow.resume.controller;

import com.recruitflow.resume.service.ResumeCustomizationService;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.nio.file.Path;

@RestController
@RequestMapping("/api/resume-customization")
public class ResumeCustomizationController {

    private final ResumeCustomizationService customizationService;

    public ResumeCustomizationController(
            ResumeCustomizationService customizationService) {
        this.customizationService = customizationService;
    }

    @PostMapping("/resume/{resumeId}/job/{jobPostId}")
    public ResponseEntity<String> customizeResume(
            @PathVariable Long resumeId,
            @PathVariable Long jobPostId) {

        String customizedResume =
                customizationService.customizeResume(resumeId, jobPostId);

        return ResponseEntity.ok(customizedResume);
    }

    @PostMapping("/pdf/resume/{resumeId}/job/{jobPostId}")
    public ResponseEntity<Resource> customizeResumePdf(
            @PathVariable Long resumeId,
            @PathVariable Long jobPostId) throws Exception {

        Path pdfPath = customizationService.customizeResumeToPdf(
                resumeId, jobPostId
        );

        FileSystemResource resource = new FileSystemResource(pdfPath);

        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(
                        HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"" + pdfPath.getFileName() + "\""
                )
                .body(resource);
    }
}