package com.recruitflow.email.repository;

import com.recruitflow.email.entity.EmailDraft;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface EmailDraftRepository
        extends JpaRepository<EmailDraft, Long> {

    List<EmailDraft> findAllByCandidateId(Long candidateId);

    List<EmailDraft> findAllByJobPostId(Long jobPostId);

    Long countBySentAtIsNotNull();

    Long countByRecruiterReplyReceivedTrue();

    boolean existsByCandidateIdAndJobPostId(Long candidateId, Long jobPostId);
}