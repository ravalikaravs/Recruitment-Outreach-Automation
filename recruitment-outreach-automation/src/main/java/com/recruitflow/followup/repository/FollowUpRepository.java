package com.recruitflow.followup.repository;

import com.recruitflow.followup.entity.FollowUp;
import com.recruitflow.followup.enums.FollowUpStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface FollowUpRepository extends JpaRepository<FollowUp, Long> {

    List<FollowUp> findAllByStatusAndScheduledAtBefore(
            FollowUpStatus status,
            LocalDateTime time
    );

    Long countByStatus(FollowUpStatus status);
}