package com.recruitflow.candidate.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.validator.constraints.URL;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CandidateRequest {

    @NotBlank(message = "Name is required")
    private String name;

    @Email(message = "Valid email must be provided")
    @NotBlank(message = "Email must be provided")
    private String email;

    private String phone;

    @URL
    private String linkedinUrl;

    @NotBlank(message = "Location must be provided")
    private String location;

    private Boolean relocation;

    @NotBlank(message = "Work Authorization must be provided")
    private String workAuthorization;

    @NotBlank(message = "Availability must be provided")
    private String availability;

    @NotNull(message = "Experience must be provided")
    @DecimalMin("0.0")
    private BigDecimal experience;

}
