package com.recruitflow.candidate.repository;

import com.recruitflow.candidate.entity.CandidateRole;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CandidateRoleRepository extends JpaRepository<CandidateRole, Long> {

    List<CandidateRole> findAllByCandidate_Id(Long id);

    boolean existsByCandidate_IdAndRoleName(Long id, String name);

    Optional<CandidateRole> findByIdAndCandidate_Id(Long roleId, Long candidateId);
}
