package com.recruitflow.followup.service;

import com.recruitflow.email.entity.EmailDraft;
import com.recruitflow.email.service.EmailReplyService;
import com.recruitflow.email.service.EmailService;
import com.recruitflow.followup.entity.FollowUp;
import com.recruitflow.followup.enums.FollowUpStatus;
import com.recruitflow.followup.repository.FollowUpRepository;
import jakarta.transaction.Transactional;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class FollowUpScheduler {

    private final FollowUpRepository followUpRepository;
    private final EmailService emailService;
    private final EmailReplyService emailReplyService;

    public FollowUpScheduler(FollowUpRepository followUpRepository, EmailService emailService, EmailReplyService emailReplyService) {
        this.followUpRepository = followUpRepository;
        this.emailService = emailService;
        this.emailReplyService = emailReplyService;
    }

    @Transactional
    @Scheduled(fixedRate = 60000)
    public void processDueFollowUps() {

        List<FollowUp> dueFollowUps =
                followUpRepository.findAllByStatusAndScheduledAtBefore(
                        FollowUpStatus.PENDING,
                        LocalDateTime.now()
                );

        for (FollowUp followUp : dueFollowUps) {
            try {
                EmailDraft draft = followUp.getEmailDraft();

                if (draft.getSentAt() == null) {
                    continue;
                }

                boolean replied = emailReplyService.hasRecruiterReplied(draft);

                if (replied) {
                    followUp.setStatus(FollowUpStatus.CANCELLED);
                    followUpRepository.save(followUp);
                    continue;
                }

                emailService.sendFollowUpEmail(
                        draft.getRecruiterEmail(),
                        draft.getCandidateEmail(),
                        "Re: " + draft.getSubject(),
                        "Hi,\n\nI wanted to follow up on my previous email "
                                + "regarding the opportunity. I would appreciate "
                                + "any updates you could share.\n\nRegards"
                );

                followUp.setSentAt(LocalDateTime.now());
                followUp.setStatus(FollowUpStatus.SENT);

                followUpRepository.save(followUp);

            } catch (Exception e) {
                System.out.println("Follow-up failed: " + e.getMessage());
            }
        }
    }
}