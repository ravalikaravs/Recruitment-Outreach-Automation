package com.recruitflow.candidate.controller;

import com.recruitflow.candidate.dto.CandidateRoleRequest;
import com.recruitflow.candidate.dto.CandidateRoleResponse;
import com.recruitflow.candidate.service.CandidateRoleService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
public class CandidateRoleController {

    private final CandidateRoleService service;

    public CandidateRoleController(CandidateRoleService service){
        this.service = service;
    }

    @PostMapping("/api/candidate/{candidateId}/roles")
    public CandidateRoleResponse addRoleToCandidate(@PathVariable Long candidateId, @Valid @RequestBody CandidateRoleRequest request){
        return service.addRoleToCandidate(candidateId, request);
    }

    @GetMapping("/api/candidate/{candidateId}/roles")
    public List<CandidateRoleResponse> getAllRolesByCandidateId(@PathVariable Long candidateId){
        return service.getAllRolesByCandidateId(candidateId);
    }

    @PutMapping("/api/candidate/roles/{id}/candidate/{candidateId}")
    public CandidateRoleResponse updateCandidateRole(
            @PathVariable Long id,
            @PathVariable Long candidateId,
            @Valid @RequestBody CandidateRoleRequest request) {

        return service.updateCandidateRole(id, candidateId, request);
    }

    @DeleteMapping("/api/candidate/roles/{id}/candidate/{candidateId}")
    public ResponseEntity<Void> deleteCandidateRole(
            @PathVariable Long id,
            @PathVariable Long candidateId) {

        service.deleteCandidateRole(id, candidateId);

        return ResponseEntity.noContent().build();
    }
}
