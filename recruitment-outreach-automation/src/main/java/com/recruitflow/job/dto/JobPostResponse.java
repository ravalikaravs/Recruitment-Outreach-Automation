package com.recruitflow.job.dto;

import com.recruitflow.job.enums.EmailSentStatus;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class JobPostResponse {

    private Long id;

    private Long recruiterId;

    private String recruiterName;

    private String recruiterEmail;

    private String role;

    private String postUrl;

    private String jobDescription;

    private EmailSentStatus emailSentStatus;

    private LocalDateTime timestamp;
}
