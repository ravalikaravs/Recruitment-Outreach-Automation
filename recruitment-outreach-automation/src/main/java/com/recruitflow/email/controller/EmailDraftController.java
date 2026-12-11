package com.recruitflow.email.controller;

import com.recruitflow.email.entity.EmailDraft;
import com.recruitflow.email.service.EmailDraftService;
import com.recruitflow.email.repository.EmailDraftRepository;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/email-drafts")
public class EmailDraftController {

    private final EmailDraftService emailDraftService;
    private final EmailDraftRepository emailDraftRepository;

    public EmailDraftController(
            EmailDraftService emailDraftService,
            EmailDraftRepository emailDraftRepository) {

        this.emailDraftService = emailDraftService;
        this.emailDraftRepository = emailDraftRepository;
    }

    // Generate and save an email draft
    @PostMapping("/resume/{resumeId}/job/{jobPostId}")
    public ResponseEntity<EmailDraft> createDraft(
            @PathVariable Long resumeId,
            @PathVariable Long jobPostId) {

        EmailDraft draft = emailDraftService.createEmailDraft(
                resumeId, jobPostId
        );

        return ResponseEntity.ok(draft);
    }

    // Retrieve a saved draft
    @GetMapping("/{draftId}")
    public ResponseEntity<EmailDraft> getDraft(
            @PathVariable Long draftId) {

        EmailDraft draft = emailDraftRepository.findById(draftId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Draft not found"));

        return ResponseEntity.ok(draft);
    }

    @PutMapping("/{draftId}/approve")
    public ResponseEntity<EmailDraft> approveDraft(
            @PathVariable Long draftId) {

        return ResponseEntity.ok(
                emailDraftService.approveDraft(draftId)
        );
    }

    @PostMapping("/{draftId}/send")
    public ResponseEntity<EmailDraft> sendApprovedDraft(
            @PathVariable Long draftId) throws Exception {

        return ResponseEntity.ok(
                emailDraftService.sendApprovedDraft(draftId)
        );
    }
}