package com.recruitflow.job.repository;

import com.recruitflow.job.entity.JobPost;
import com.recruitflow.job.enums.EmailSentStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface JobPostRepository extends JpaRepository<JobPost, Long> {

    boolean existsByPostUrl(String url);

    Long countByEmailSentStatus(EmailSentStatus status);

    List<JobPost> findAllByEmailSentStatus(EmailSentStatus status);
}
