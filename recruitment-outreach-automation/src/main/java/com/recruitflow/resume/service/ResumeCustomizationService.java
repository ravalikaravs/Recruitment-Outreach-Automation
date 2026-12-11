package com.recruitflow.resume.service;

import com.recruitflow.ai.service.GeminiService;
import com.recruitflow.job.entity.JobPost;
import com.recruitflow.job.repository.JobPostRepository;
import com.recruitflow.resume.entity.Resume;
import com.recruitflow.resume.repository.ResumeRepository;

import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Path;

@Service
public class ResumeCustomizationService {

    private final ResumeRepository resumeRepository;
    private final JobPostRepository jobPostRepository;
    private final GeminiService geminiService;
    private final ResumeDocumentService resumeDocumentService;

    public ResumeCustomizationService(
            ResumeRepository resumeRepository,
            JobPostRepository jobPostRepository,
            GeminiService geminiService,
            ResumeDocumentService resumeDocumentService) {

        this.resumeRepository = resumeRepository;
        this.jobPostRepository = jobPostRepository;
        this.geminiService = geminiService;
        this.resumeDocumentService = resumeDocumentService;
    }

    public String customizeResume(Long resumeId, Long jobPostId) {

        Resume resume = resumeRepository.findById(resumeId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Resume not found"));

        JobPost jobPost = jobPostRepository.findById(jobPostId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Job post not found"));

        String resumeText = resume.getExtractedText();
        String jobDescription = jobPost.getJobDescription();

        if (resumeText == null || resumeText.isBlank()) {
            throw new IllegalStateException("Resume text is empty");
        }

        if (jobDescription == null || jobDescription.isBlank()) {
            throw new IllegalStateException("Job description is empty");
        }

        return geminiService.customizeResume(
                resumeText,
                jobDescription
        );
    }

    public Path customizeResumeToDocx(Long resumeId, Long jobPostId)
            throws IOException {

        String customizedText = customizeResume(resumeId, jobPostId);

        return resumeDocumentService.generateDocx(customizedText);
    }

    public Path customizeResumeToPdf(Long resumeId, Long jobPostId)
            throws Exception {

        Path docxPath = null;

        for (int attempt = 1; attempt <= 3; attempt++) {
            try {
                docxPath = customizeResumeToDocx(resumeId, jobPostId);
                break;

            } catch (org.springframework.web.client.HttpServerErrorException.ServiceUnavailable e) {

                if (attempt == 3) {
                    throw e;
                }

                System.out.println("Gemini unavailable. Retrying... Attempt: " + (attempt + 1));

                Thread.sleep(2000);
            }
        }

        return resumeDocumentService.convertDocxToPdf(docxPath);
    }

}