package com.recruitflow.candidate.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.validator.constraints.URL;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name="candidate")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Candidate {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Name should not be empty")
    @Column(name="name", nullable = false)
    private String name;

    @Email(message = "Provide a valid email address")
    @NotBlank(message = "Email should not be empty")
    @Column(name="email",unique = true, nullable = false)
    private String email;

    @Column(name="phone_number")
    private String phone;

    @URL
    @Column(name="linkedin_url")
    private String linkedinUrl;

    @NotBlank(message = "Location should not be empty")
    @Column(name="location", nullable = false)
    private String location;

    @Column(name="relocation")
    private Boolean relocation;

    @NotBlank(message = "Work Authorization must be provided.")
    @Column(name="work_authorization", nullable = false)
    private String workAuthorization;

    @NotBlank(message = "Availability should not be empty")
    @Column(name="availability", nullable = false)
    private String availability;

    @NotNull(message = "Experience should be provided")
    @Column(name="experience", nullable = false)
    @DecimalMin("0.0")
    private BigDecimal experience;

    @Column(name="created_at")
    private LocalDateTime createdAt;

    @Column(name="updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    public void onCreate(){
        LocalDateTime time = LocalDateTime.now();
        this.createdAt = time;
        this.updatedAt = time;
    }

    @PreUpdate
    public void onUpdate(){
        this.updatedAt = LocalDateTime.now();
    }
}
