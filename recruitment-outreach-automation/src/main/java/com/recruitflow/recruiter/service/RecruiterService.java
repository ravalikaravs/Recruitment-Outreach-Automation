package com.recruitflow.recruiter.service;

import com.recruitflow.recruiter.dto.RecruiterRequest;
import com.recruitflow.recruiter.dto.RecruiterResponse;
import com.recruitflow.recruiter.entity.Recruiter;
import com.recruitflow.recruiter.repository.RecruiterRepository;
import jakarta.transaction.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class RecruiterService {

    private final RecruiterRepository recruiterRepository;

    public RecruiterService(RecruiterRepository recruiterRepository){
        this.recruiterRepository = recruiterRepository;
    }

    private RecruiterResponse mapToResponse(Recruiter recruiter){
        return new RecruiterResponse(recruiter.getId(), recruiter.getName(), recruiter.getEmail());
    }

    @Transactional
    public RecruiterResponse registerRecruiter(RecruiterRequest request){
        String normalisedEmail = request.getEmail().trim().toLowerCase();
        if(recruiterRepository.existsByEmail(normalisedEmail)){
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email Already Exists");
        }
        Recruiter newRecruiter = new Recruiter();
        newRecruiter.setName(request.getName());
        newRecruiter.setEmail(normalisedEmail);
        Recruiter registeredRecruiter = recruiterRepository.save(newRecruiter);
        return mapToResponse(registeredRecruiter);
    }

    public RecruiterResponse getRecruiterById(Long id) {

        Recruiter recruiter = recruiterRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Recruiter not found"
                ));

        return mapToResponse(recruiter);
    }

    public List<RecruiterResponse> getAllRecruiters() {

        return recruiterRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    public Page<RecruiterResponse> getAllRecruiters(Pageable pageable) {

        return recruiterRepository.findAll(pageable)
                .map(this::mapToResponse);
    }

    @Transactional
    public RecruiterResponse updateRecruiter(Long id, RecruiterRequest request) {

        Recruiter recruiter = recruiterRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Recruiter not found"
                ));

        String normalisedEmail = request.getEmail().trim().toLowerCase();

        if (!recruiter.getEmail().equals(normalisedEmail)
                && recruiterRepository.existsByEmail(normalisedEmail)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Email Already Exists"
            );
        }

        recruiter.setName(request.getName());
        recruiter.setEmail(normalisedEmail);

        Recruiter updatedRecruiter = recruiterRepository.save(recruiter);

        return mapToResponse(updatedRecruiter);
    }

    @Transactional
    public void deleteRecruiter(Long id) {

        Recruiter recruiter = recruiterRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Recruiter not found"
                ));

        recruiterRepository.delete(recruiter);
    }

    public Recruiter getRecruiterByEmail(String email) {

        return recruiterRepository.findByEmail(email.trim().toLowerCase())
                .orElse(null);
    }

    @Transactional
    public Recruiter getOrCreateRecruiter(String name, String email) {

        String normalizedEmail = email.trim().toLowerCase();

        Recruiter existingRecruiter = getRecruiterByEmail(normalizedEmail);

        if (existingRecruiter != null) {
            return existingRecruiter;
        }

        Recruiter recruiter = new Recruiter();

        recruiter.setName(name);
        recruiter.setEmail(normalizedEmail);

        return recruiterRepository.save(recruiter);
    }
}
