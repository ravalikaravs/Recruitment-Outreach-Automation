package com.recruitflow.recruiter.controller;

import com.recruitflow.recruiter.dto.RecruiterRequest;
import com.recruitflow.recruiter.dto.RecruiterResponse;
import com.recruitflow.recruiter.service.RecruiterService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/recruiters")
public class RecruiterController {
    private final RecruiterService recruiterService;

    public RecruiterController(RecruiterService recruiterService) {
        this.recruiterService = recruiterService;
    }

    @PostMapping
    public ResponseEntity<RecruiterResponse> registerRecruiter(
            @Valid @RequestBody RecruiterRequest request) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(recruiterService.registerRecruiter(request));
    }

    @GetMapping("/{id}")
    public ResponseEntity<RecruiterResponse> getRecruiterById(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                recruiterService.getRecruiterById(id)
        );
    }

    @GetMapping
    public ResponseEntity<Page<RecruiterResponse>> getAllRecruiters(
            @PageableDefault(size = 10, sort = "id") Pageable pageable) {

        return ResponseEntity.ok(
                recruiterService.getAllRecruiters(pageable)
        );
    }

    @PutMapping("/{id}")
    public ResponseEntity<RecruiterResponse> updateRecruiter(
            @PathVariable Long id,
            @Valid @RequestBody RecruiterRequest request) {

        return ResponseEntity.ok(
                recruiterService.updateRecruiter(id, request)
        );
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteRecruiter(@PathVariable Long id) {

        recruiterService.deleteRecruiter(id);

        return ResponseEntity.noContent().build();
    }
}
