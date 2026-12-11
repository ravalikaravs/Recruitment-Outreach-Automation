package com.recruitflow.candidate.service;

import com.recruitflow.candidate.dto.CandidateRequest;
import com.recruitflow.candidate.dto.CandidateResponse;
import com.recruitflow.candidate.entity.Candidate;
import com.recruitflow.candidate.repository.CandidateRepository;
import jakarta.transaction.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

@Service
public class CandidateService {

    public final CandidateRepository candidateRepository;

    public CandidateService(CandidateRepository candidateRepository){
        this.candidateRepository = candidateRepository;
    }

    private Candidate creatingOrUpdatingCandidate(Candidate candidate, CandidateRequest request){
        candidate.setName(request.getName());
        candidate.setEmail(request.getEmail());
        candidate.setPhone(request.getPhone());
        candidate.setLinkedinUrl(request.getLinkedinUrl());
        candidate.setLocation(request.getLocation());
        candidate.setRelocation(request.getRelocation());
        candidate.setWorkAuthorization(request.getWorkAuthorization());
        candidate.setAvailability(request.getAvailability());
        candidate.setExperience(request.getExperience());
        return candidate;
    }
    private CandidateResponse mapToResponse(Candidate candidate){
        return new CandidateResponse(candidate.getId(), candidate.getName(), candidate.getEmail());
    }

    @Transactional
    public CandidateResponse registerCandidate(CandidateRequest request){
        String normalisedEmail = request.getEmail().trim().toLowerCase();
        boolean isCandidatePresent = candidateRepository.existsByEmail(normalisedEmail);
        request.setEmail(normalisedEmail);
        if(isCandidatePresent){
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Candidate with email already exists");
        }
        Candidate newCandidate = creatingOrUpdatingCandidate(new Candidate(),request);

        Candidate registeredCandidate = candidateRepository.save(newCandidate);
        return mapToResponse(registeredCandidate);
    }

    public Candidate getCandidateById(Long id){
        Optional<Candidate> optionalCandidate = candidateRepository.findById(id);
        return optionalCandidate.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Candidate with this id is not found"));
    }

    public CandidateResponse getCandidateResponseById(Long id){
        return mapToResponse(getCandidateById(id));
    }

    @Transactional
    public CandidateResponse updateCandidate(Long id, CandidateRequest request){
        Candidate existingCandidate = getCandidateById(id);
        String normalisedEmail = request.getEmail().trim().toLowerCase();
        if(!existingCandidate.getEmail().equals(normalisedEmail) && candidateRepository.existsByEmail(normalisedEmail)){
            throw new ResponseStatusException(HttpStatus.CONFLICT,"Candidate with email already exists");
        }
        request.setEmail(normalisedEmail);
        Candidate updatedCandidate = creatingOrUpdatingCandidate(existingCandidate, request);
        candidateRepository.save(updatedCandidate);
        return mapToResponse(updatedCandidate);
    }

    public Page<CandidateResponse> getAllCandidates(Pageable pageable) {
        Page<Candidate> candidates = candidateRepository.findAll(pageable);

        return candidates.map(this::mapToResponse);
    }

    @Transactional
    public void deleteCandidate(Long id){
        candidateRepository.delete(getCandidateById(id));
    }
}
