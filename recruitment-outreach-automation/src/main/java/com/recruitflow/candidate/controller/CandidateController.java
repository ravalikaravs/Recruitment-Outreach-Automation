package com.recruitflow.candidate.controller;

import com.recruitflow.candidate.dto.CandidateRequest;
import com.recruitflow.candidate.dto.CandidateResponse;
import com.recruitflow.candidate.service.CandidateService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
public class CandidateController {

    private final CandidateService candidateService;

    public CandidateController(CandidateService candidateService){
        this.candidateService = candidateService;
    }

    @PostMapping("/api/candidate")
    public CandidateResponse registerCandidate(@Valid @RequestBody CandidateRequest candidateRequest){
        return candidateService.registerCandidate(candidateRequest);
    }

    @GetMapping("/api/candidate/{id}")
    public CandidateResponse findCandidateById(@PathVariable Long id){
        return candidateService.getCandidateResponseById(id);
    }

    @PutMapping("/api/candidate/{id}")
    public CandidateResponse updateCandidate(@PathVariable Long id, @Valid @RequestBody CandidateRequest candidateRequest){
        return candidateService.updateCandidate(id,candidateRequest);
    }

    @GetMapping("/api/candidate")
    public Page<CandidateResponse> getAllCandidates(
            @PageableDefault(size = 10, sort = "id") Pageable pageable) {
        return candidateService.getAllCandidates(pageable);
    }

    @DeleteMapping("/api/candidate/{id}")
    public ResponseEntity<Void> deleteCandidate(@PathVariable Long id){
        candidateService.deleteCandidate(id);
        return ResponseEntity.noContent().build();
    }
}
