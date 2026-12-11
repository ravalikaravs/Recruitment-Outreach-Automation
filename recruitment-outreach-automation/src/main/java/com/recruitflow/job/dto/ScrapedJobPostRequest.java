package com.recruitflow.job.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ScrapedJobPostRequest {


    private String recruiterName;

    private String recruiterEmail;

    private String role;

    private String postUrl;

    private String jobDescription;

}
