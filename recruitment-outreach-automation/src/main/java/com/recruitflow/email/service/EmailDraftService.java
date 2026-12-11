package com.recruitflow.email.service;

import com.recruitflow.email.entity.EmailDraft;
import com.recruitflow.email.repository.EmailDraftRepository;
import com.recruitflow.followup.service.FollowUpService;
import com.recruitflow.job.entity.JobPost;
import com.recruitflow.job.enums.EmailSentStatus;
import com.recruitflow.job.repository.JobPostRepository;
import com.recruitflow.resume.entity.Resume;
import com.recruitflow.resume.repository.ResumeRepository;
import com.recruitflow.resume.service.ResumeCustomizationService;

import org.springframework.stereotype.Service;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;

@Service
public class EmailDraftService {

    private final EmailDraftRepository emailDraftRepository;
    private final ResumeRepository resumeRepository;
    private final JobPostRepository jobPostRepository;
    private final ResumeCustomizationService customizationService;
    private final EmailService emailService;
    private final FollowUpService followUpService;

    public EmailDraftService(
            EmailDraftRepository emailDraftRepository,
            ResumeRepository resumeRepository,
            JobPostRepository jobPostRepository,
            ResumeCustomizationService customizationService,
            EmailService emailService,
            FollowUpService followUpService) {

        this.emailDraftRepository = emailDraftRepository;
        this.resumeRepository = resumeRepository;
        this.jobPostRepository = jobPostRepository;
        this.customizationService = customizationService;
        this.emailService = emailService;
        this.followUpService = followUpService;
    }

    public EmailDraft createEmailDraft(Long resumeId, Long jobPostId) {

        // 1. Fetch the resume
        Resume resume = resumeRepository.findById(resumeId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Resume not found"));

        // 2. Fetch the candidate associated with the resume
        var candidate = resume.getCandidate();

        // 3. Fetch the job post
        JobPost jobPost = jobPostRepository.findById(jobPostId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Job post not found"));

        // 4. Get recruiter details
        var recruiter = jobPost.getRecruiter();

        // 5. Generate customized PDF
        Path pdfPath;

        try {
            pdfPath = customizationService.customizeResumeToPdf(
                    resumeId, jobPostId
            );
        } catch (Exception e) {
            throw new IllegalStateException(
                    "Could not generate customized resume", e
            );
        }

        // 6. Prepare email draft
        EmailDraft draft = new EmailDraft();

        draft.setCandidateId(candidate.getId());
        draft.setJobPostId(jobPost.getId());
        draft.setRecruiterEmail(recruiter.getEmail());
        draft.setCandidateEmail(candidate.getEmail());
        draft.setAttachmentPath(pdfPath.toString());

        draft.setSubject(
                "Application for " + jobPost.getRole()
        );

        draft.setBody(
                "Hi " + recruiter.getName() + ",\n\n"
                        + "I came across your post regarding the "
                        + jobPost.getRole() + " opportunity.\n\n"
                        + "I am interested in this opportunity and "
                        + "have attached my resume for your consideration.\n\n"
                        + "Looking forward to hearing from you.\n\n"
                        + "Regards,\n"
                        + candidate.getName()
        );

        // 7. Save draft in MySQL
        return emailDraftRepository.save(draft);
    }

    public void approveAndSend(Long draftId) {

        EmailDraft draft = emailDraftRepository.findById(draftId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Draft not found"));

        JobPost jobPost = jobPostRepository.findById(draft.getJobPostId())
                .orElseThrow(() ->
                        new IllegalArgumentException("Job post not found"));

        Path attachment = Path.of(draft.getAttachmentPath());

        if (!Files.exists(attachment)) {
            throw new IllegalStateException("Resume PDF attachment not found");
        }

        try {
            emailService.sendEmail(
                    draft.getRecruiterEmail(),
                    draft.getCandidateEmail(),
                    draft.getSubject(),
                    draft.getBody(),
                    attachment
            );

            jobPost.setEmailSentStatus(EmailSentStatus.SENT);
            jobPostRepository.save(jobPost);

            draft.setApprovedAt(LocalDateTime.now());
            emailDraftRepository.save(draft);

        } catch (Exception e) {

            jobPost.setEmailSentStatus(EmailSentStatus.FAILED);
            jobPostRepository.save(jobPost);

            throw new IllegalStateException(
                    "Email sending failed", e
            );
        }
    }

    public EmailDraft approveDraft(Long draftId) {

        EmailDraft draft = emailDraftRepository.findById(draftId)
                .orElseThrow(() -> new IllegalArgumentException("Draft not found"));

        if (draft.getSentAt() != null) {
            throw new IllegalStateException("Email has already been sent.");
        }

        draft.setApprovedAt(LocalDateTime.now());

        return emailDraftRepository.save(draft);
    }

    public EmailDraft sendApprovedDraft(Long draftId) throws Exception {

        EmailDraft draft = emailDraftRepository.findById(draftId)
                .orElseThrow(() -> new IllegalArgumentException("Draft not found"));

        if (draft.getApprovedAt() == null) {
            throw new IllegalStateException("Draft must be approved before sending.");
        }

        if (draft.getSentAt() != null) {
            throw new IllegalStateException("Email has already been sent.");
        }

        Path attachmentPath = Path.of(draft.getAttachmentPath());

        if (!Files.exists(attachmentPath)) {
            throw new IllegalStateException("Customized resume PDF not found.");
        }

        emailService.sendEmail(
                draft.getRecruiterEmail(),
                draft.getCandidateEmail(),
                draft.getSubject(),
                draft.getBody(),
                attachmentPath
        );

        draft.setSentAt(LocalDateTime.now());

        EmailDraft savedDraft = emailDraftRepository.save(draft);
        followUpService.scheduleFollowUp(savedDraft.getId());

        JobPost jobPost = jobPostRepository.findById(draft.getJobPostId())
                .orElseThrow(() -> new IllegalArgumentException("Job post not found"));

        jobPost.setEmailSentStatus(EmailSentStatus.SENT);
        jobPostRepository.save(jobPost);

        return savedDraft;
    }
}