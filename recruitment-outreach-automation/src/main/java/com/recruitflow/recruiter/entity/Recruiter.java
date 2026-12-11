package com.recruitflow.recruiter.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Entity
@Table(name = "recruiter")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Recruiter {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @NotBlank(message = "Recruiter name is required")
    @Column(name = "name", nullable = false)
    private String name;

    @NotBlank(message = "Recruiter email is required")
    @Email(message = "Enter a valid email address")
    @Column(name = "email", nullable = false, unique = true)
    private String email;
}
