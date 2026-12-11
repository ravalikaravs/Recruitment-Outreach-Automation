package com.recruitflow.recruiter.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class RecruiterRequest {

    @NotBlank(message = "Recruiter name is required")
    private String name;

    @NotBlank(message = "Recruiter email is required")
    @Email(message = "Enter a valid email address")
    private String email;
}
