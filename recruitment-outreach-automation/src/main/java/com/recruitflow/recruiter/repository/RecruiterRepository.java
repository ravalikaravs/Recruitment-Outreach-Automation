package com.recruitflow.recruiter.repository;

import com.recruitflow.recruiter.entity.Recruiter;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface RecruiterRepository extends JpaRepository<Recruiter, Long> {

    boolean existsByEmail(String email);

    Optional<Recruiter> findByEmail(String email);
}
