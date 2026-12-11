package com.recruitflow.job.service;

import com.recruitflow.job.dto.JobPostRequest;
import com.recruitflow.job.dto.JobPostResponse;
import com.recruitflow.job.dto.ScrapedJobPostRequest;
import com.recruitflow.job.entity.JobPost;
import com.recruitflow.job.repository.JobPostRepository;
import com.recruitflow.recruiter.entity.Recruiter;
import com.recruitflow.recruiter.repository.RecruiterRepository;
import com.recruitflow.recruiter.service.RecruiterService;
import jakarta.transaction.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class JobPostService {

    private final JobPostRepository jobPostRepository;
    private final RecruiterRepository recruiterRepository;
    private final RecruiterService recruiterService;

    public JobPostService(
            JobPostRepository jobPostRepository,
            RecruiterRepository recruiterRepository,
            RecruiterService recruiterService
    ) {
        this.jobPostRepository = jobPostRepository;
        this.recruiterRepository = recruiterRepository;
        this.recruiterService = recruiterService;
    }

    public JobPostResponse mapToResponse(JobPost jobPost){
        return new JobPostResponse(jobPost.getId(), jobPost.getRecruiter().getId(), jobPost.getRecruiter().getName(), jobPost.getRecruiter().getEmail(), jobPost.getRole(), jobPost.getPostUrl(), jobPost.getJobDescription(), jobPost.getEmailSentStatus(), jobPost.getTimestamp());
    }

    @Transactional
    public JobPostResponse registerJobPost(JobPostRequest request){
        Recruiter recruiter = recruiterRepository.findById(request.getRecruiterId()).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,"Recruiter Not Found"));
        if(jobPostRepository.existsByPostUrl(request.getPostUrl())){
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Job post already exists");
        }
        JobPost jobPost = new JobPost();
        jobPost.setRecruiter(recruiter);
        jobPost.setRole(request.getRole());
        jobPost.setJobDescription(request.getJobDescription());
        jobPost.setPostUrl(request.getPostUrl());
        JobPost registeredJobPost = jobPostRepository.save(jobPost);
        return mapToResponse(registeredJobPost);
    }

    public JobPostResponse getJobPostById(Long id) {

        JobPost jobPost = jobPostRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Job post not found"
                ));

        return mapToResponse(jobPost);
    }

    @Transactional
    public Page<JobPostResponse> getAllJobPosts(Pageable pageable) {

        return jobPostRepository.findAll(pageable)
                .map(this::mapToResponse);
    }

    @Transactional
    public JobPostResponse updateJobPost(Long id, JobPostRequest request) {

        JobPost jobPost = jobPostRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Job post not found"
                ));

        Recruiter recruiter = recruiterRepository.findById(request.getRecruiterId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Recruiter not found"
                ));

        if (!jobPost.getPostUrl().equals(request.getPostUrl())
                && jobPostRepository.existsByPostUrl(request.getPostUrl())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Job post URL already exists"
            );
        }

        jobPost.setRecruiter(recruiter);
        jobPost.setRole(request.getRole());
        jobPost.setPostUrl(request.getPostUrl());
        jobPost.setJobDescription(request.getJobDescription());

        JobPost updatedJobPost = jobPostRepository.save(jobPost);

        return mapToResponse(updatedJobPost);
    }

    @Transactional
    public void deleteJobPost(Long id) {

        JobPost jobPost = jobPostRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Job post not found"
                ));

        jobPostRepository.delete(jobPost);
    }

    @Transactional
    public JobPostResponse saveScrapedJobPost(ScrapedJobPostRequest request) {
        if (request.getRecruiterEmail() == null ||
                request.getRecruiterEmail().isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Recruiter email is required"
            );
        }

        if (jobPostRepository.existsByPostUrl(request.getPostUrl())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Job post already exists"
            );
        }

        Recruiter recruiter = recruiterService.getOrCreateRecruiter(
                request.getRecruiterName(),
                request.getRecruiterEmail()
        );

        JobPost jobPost = new JobPost();

        jobPost.setRecruiter(recruiter);
        jobPost.setRole(request.getRole());
        jobPost.setPostUrl(request.getPostUrl());
        jobPost.setJobDescription(request.getJobDescription());

        JobPost savedJobPost = jobPostRepository.save(jobPost);

        return mapToResponse(savedJobPost);
    }

}
