package com.recruitflow.followup.service;

import com.recruitflow.email.entity.EmailDraft;
import com.recruitflow.email.repository.EmailDraftRepository;
import com.recruitflow.followup.entity.FollowUp;
import com.recruitflow.followup.enums.FollowUpStatus;
import com.recruitflow.followup.repository.FollowUpRepository;
import org.springframework.stereotype.Service;

@Service
public class FollowUpService {

    private final FollowUpRepository followUpRepository;
    private final EmailDraftRepository emailDraftRepository;

    public FollowUpService(
            FollowUpRepository followUpRepository,
            EmailDraftRepository emailDraftRepository) {
        this.followUpRepository = followUpRepository;
        this.emailDraftRepository = emailDraftRepository;
    }

    public FollowUp scheduleFollowUp(Long draftId) {

        EmailDraft draft = emailDraftRepository.findById(draftId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Email draft not found"));

        if (draft.getSentAt() == null) {
            throw new IllegalStateException(
                    "Cannot schedule follow-up before the original email is sent.");
        }

        FollowUp followUp = new FollowUp();
        followUp.setEmailDraft(draft);
        followUp.setScheduledAt(draft.getSentAt().plusDays(3));
        followUp.setStatus(FollowUpStatus.PENDING);

        return followUpRepository.save(followUp);
    }
}
