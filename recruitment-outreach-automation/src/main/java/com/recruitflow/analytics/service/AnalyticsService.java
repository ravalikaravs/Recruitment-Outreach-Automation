package com.recruitflow.analytics.service;

import com.recruitflow.analytics.dto.AnalyticsResponse;
import com.recruitflow.email.repository.EmailDraftRepository;
import com.recruitflow.followup.enums.FollowUpStatus;
import com.recruitflow.followup.repository.FollowUpRepository;
import com.recruitflow.job.enums.EmailSentStatus;
import com.recruitflow.job.repository.JobPostRepository;
import com.recruitflow.recruiter.repository.RecruiterRepository;
import org.springframework.stereotype.Service;

@Service
public class AnalyticsService {

    private final RecruiterRepository recruiterRepository;
    private final JobPostRepository jobPostRepository;
    private final EmailDraftRepository emailDraftRepository;
    private final FollowUpRepository followUpRepository;

    public AnalyticsService(
            RecruiterRepository recruiterRepository,
            JobPostRepository jobPostRepository,
            EmailDraftRepository emailDraftRepository,
            FollowUpRepository followUpRepository) {

        this.recruiterRepository = recruiterRepository;
        this.jobPostRepository = jobPostRepository;
        this.emailDraftRepository = emailDraftRepository;
        this.followUpRepository = followUpRepository;
    }

    public AnalyticsResponse getAnalytics() {

        long totalRecruiters = recruiterRepository.count();

        long totalJobPosts = jobPostRepository.count();

        long emailsSent = emailDraftRepository.countBySentAtIsNotNull();

        long pendingEmails = jobPostRepository
                .countByEmailSentStatus(EmailSentStatus.PENDING);

        long followUpsSent = followUpRepository
                .countByStatus(FollowUpStatus.SENT);

        long repliesReceived = emailDraftRepository
                .countByRecruiterReplyReceivedTrue();

        return new AnalyticsResponse(
                totalRecruiters,
                totalJobPosts,
                emailsSent,
                pendingEmails,
                followUpsSent,
                repliesReceived
        );
    }
}
