package com.recruitflow.automation.service;

import com.recruitflow.automation.dto.AutomationResponse;
import com.recruitflow.candidate.service.CandidateRoleService;
import com.recruitflow.scraping.ScrapingService;
import com.recruitflow.resume.repository.ResumeRepository;
import com.recruitflow.job.repository.JobPostRepository;
import com.recruitflow.job.enums.EmailSentStatus;
import com.recruitflow.email.repository.EmailDraftRepository;
import com.recruitflow.email.service.EmailDraftService;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AutomationService {

    private final ScrapingService scrapingService;
    private final CandidateRoleService candidateRoleService;
    private final ResumeRepository resumeRepository;
    private final JobPostRepository jobPostRepository;
    private final EmailDraftRepository emailDraftRepository;
    private final EmailDraftService emailDraftService;

    public AutomationResponse runForCandidate(Long candidateId) {

        // 1. Check whether candidate has a resume
        var resumes = resumeRepository.findAllByCandidate_Id(candidateId);

        if (resumes.isEmpty()) {
            throw new IllegalStateException("Candidate has no resume uploaded.");
        }

        // 2. Get candidate's saved roles
        var roles = candidateRoleService.getAllRolesByCandidateId(candidateId);

        if (roles.isEmpty()) {
            throw new IllegalStateException("Candidate has no saved roles.");
        }

        List<String> roleNames = roles.stream()
                .map(role -> role.getRoleName())
                .toList();

        // 3. Scrape LinkedIn posts for those roles
        scrapingService.searchCandidateRoles(candidateId);

        // 4. Fetch pending job posts
        var pendingPosts = jobPostRepository
                .findAllByEmailSentStatus(EmailSentStatus.PENDING);

        // 5. Keep only posts matching candidate's roles
        var matchingPosts = pendingPosts.stream()
                .filter(post -> roleNames.stream()
                        .anyMatch(role -> role.equalsIgnoreCase(post.getRole())))
                .toList();

        // 6. Create drafts, skipping existing ones
        int draftsCreated = 0;
        Long resumeId = resumes.get(0).getId();

        for (var post : matchingPosts) {

            boolean alreadyExists =
                    emailDraftRepository.existsByCandidateIdAndJobPostId(
                            candidateId, post.getId());

            if (alreadyExists) {
                continue;
            }

            emailDraftService.createEmailDraft(resumeId, post.getId());
            draftsCreated++;
        }

        return new AutomationResponse(
                matchingPosts.size(),
                draftsCreated,
                "Automation completed. Email drafts are ready for your review."
        );
    }
}
