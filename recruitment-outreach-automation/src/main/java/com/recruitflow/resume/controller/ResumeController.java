
package com.recruitflow.resume.controller;

import com.recruitflow.resume.entity.Resume;
import com.recruitflow.resume.service.ResumeService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/resumes")
public class ResumeController {

    private final ResumeService resumeService;

    public ResumeController(ResumeService resumeService) {
        this.resumeService = resumeService;
    }

    @PostMapping(
            value = "/candidate/{candidateId}",
            consumes = "multipart/form-data"
    )
    public ResponseEntity<Resume> uploadResume(
            @PathVariable Long candidateId,
            @RequestParam("file") MultipartFile file) throws Exception {

        Resume resume = resumeService.uploadResume(candidateId, file);

        return ResponseEntity.ok(resume);
    }
}
