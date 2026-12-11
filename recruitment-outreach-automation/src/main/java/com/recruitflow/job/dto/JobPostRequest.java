package com.recruitflow.job.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.validator.constraints.URL;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class JobPostRequest {

    @NotNull(message = "Recruiter ID is required")
    private Long recruiterId;

    @NotBlank(message = "Role is required")
    private String role;

    @NotBlank(message = "Post URL is required")
    @URL(message = "Enter a valid post URL")
    private String postUrl;

    @NotBlank(message = "Job description is required")
    private String jobDescription;

}
