package com.recruitflow.candidate.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name="candidate_role", uniqueConstraints = @UniqueConstraint(columnNames = {"candidate_id", "role_name"}))
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CandidateRole {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name="id")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name="candidate_id", nullable = false)
    private Candidate candidate;

    @NotBlank(message = "Role must be provided")
    @Column(name="role_name", nullable = false)
    private String roleName;
}
