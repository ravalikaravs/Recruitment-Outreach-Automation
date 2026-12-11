package com.recruitflow.job.controller;

import com.recruitflow.job.dto.JobPostRequest;
import com.recruitflow.job.dto.JobPostResponse;
import com.recruitflow.job.service.JobPostService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/job-posts")
public class JobPostController {
    private final JobPostService jobPostService;

    public JobPostController(JobPostService jobPostService) {
        this.jobPostService = jobPostService;
    }

    @PostMapping
    public ResponseEntity<JobPostResponse> registerJobPost(
            @Valid @RequestBody JobPostRequest request) {

        JobPostResponse response = jobPostService.registerJobPost(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<JobPostResponse> getJobPostById(@PathVariable Long id) {

        JobPostResponse response = jobPostService.getJobPostById(id);

        return ResponseEntity.ok(response);
    }

    @GetMapping
    public ResponseEntity<Page<JobPostResponse>> getAllJobPosts(
            @PageableDefault(size = 10, sort = "id") Pageable pageable) {

        Page<JobPostResponse> response = jobPostService.getAllJobPosts(pageable);

        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}")
    public ResponseEntity<JobPostResponse> updateJobPost(
            @PathVariable Long id,
            @Valid @RequestBody JobPostRequest request) {

        JobPostResponse response = jobPostService.updateJobPost(id, request);

        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteJobPost(@PathVariable Long id) {

        jobPostService.deleteJobPost(id);

        return ResponseEntity.noContent().build();
    }
}
