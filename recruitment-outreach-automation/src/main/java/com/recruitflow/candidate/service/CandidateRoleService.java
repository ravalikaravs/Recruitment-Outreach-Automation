package com.recruitflow.candidate.service;

import com.recruitflow.candidate.dto.CandidateRoleRequest;
import com.recruitflow.candidate.dto.CandidateRoleResponse;
import com.recruitflow.candidate.entity.Candidate;
import com.recruitflow.candidate.entity.CandidateRole;
import com.recruitflow.candidate.repository.CandidateRoleRepository;
import jakarta.transaction.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

@Service
public class CandidateRoleService {

    private final CandidateRoleRepository candidateRoleRepository;
    private final CandidateService candidateService;

    public CandidateRoleService(CandidateRoleRepository candidateRoleRepository, CandidateService candidateService){
        this.candidateRoleRepository = candidateRoleRepository;
        this.candidateService = candidateService;
    }

    private CandidateRoleResponse mapToResponse(CandidateRole candidateRole){
        return new CandidateRoleResponse(candidateRole.getId(), candidateRole.getRoleName());
    }

    public CandidateRole getCandidateRoleById(Long id){
        Optional<CandidateRole> candidateRole = candidateRoleRepository.findById(id);
        if(candidateRole.isEmpty()){
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Provide correct role id");
        }
        return candidateRole.get();
    }

    @Transactional
    public CandidateRoleResponse addRoleToCandidate(Long id, CandidateRoleRequest request){
        Candidate candidate = candidateService.getCandidateById(id);
        boolean isRoleAlreadyPresent = candidateRoleRepository.existsByCandidate_IdAndRoleName(id, request.getRoleName());
        if(isRoleAlreadyPresent){
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Candidate with this id had already has the role");
        }
        CandidateRole candidateRole = new CandidateRole();
        candidateRole.setCandidate(candidate);
        candidateRole.setRoleName(request.getRoleName());
        CandidateRole savedCandidateRole = candidateRoleRepository.save(candidateRole);
        return mapToResponse(savedCandidateRole);
    }

    public List<CandidateRoleResponse> getAllRolesByCandidateId(Long id){
        candidateService.getCandidateById(id);
        List<CandidateRole> candidateList = candidateRoleRepository.findAllByCandidate_Id(id);
        return candidateList.stream().map(this::mapToResponse).toList();
    }

    @Transactional
    public CandidateRoleResponse updateCandidateRole(Long id, Long candidateId, CandidateRoleRequest request){
        candidateService.getCandidateById(candidateId);
        Optional<CandidateRole> optionalCandidateRole = candidateRoleRepository.findByIdAndCandidate_Id(id,candidateId);
        if(optionalCandidateRole.isEmpty()){
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,"The requested role under the candidate doesn't exist");
        }
        CandidateRole existingCandidateRole = optionalCandidateRole.get();
        String newRoleName = request.getRoleName().trim();
        if (!existingCandidateRole.getRoleName().equalsIgnoreCase(newRoleName)) {
            boolean isRoleAlreadyPresent =
                    candidateRoleRepository.existsByCandidate_IdAndRoleName(
                            candidateId, newRoleName
                    );

            if (isRoleAlreadyPresent) {
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Candidate already has this role"
                );
            }
        }
        existingCandidateRole.setRoleName(request.getRoleName());
        candidateRoleRepository.save(existingCandidateRole);
        return mapToResponse(existingCandidateRole);
    }

    @Transactional
    public void deleteCandidateRole(Long id, Long candidateId) {

        CandidateRole candidateRole = candidateRoleRepository
                .findByIdAndCandidate_Id(id, candidateId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Role not found for this candidate"
                ));

        candidateRoleRepository.delete(candidateRole);
    }
}
