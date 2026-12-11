package com.recruitflow.email.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "email_drafts")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class EmailDraft {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long candidateId;

    @Column(nullable = false)
    private Long jobPostId;

    @Column(nullable = false)
    private String recruiterEmail;

    @Column(nullable = false)
    private String candidateEmail;

    @Column(nullable = false)
    private String subject;

    @Column(columnDefinition = "TEXT", nullable = false)
    private String body;

    @Column(nullable = false)
    private String attachmentPath;


    private LocalDateTime createdAt;

    private LocalDateTime sentAt;

    private LocalDateTime approvedAt;

    @Column(nullable = false)
    private boolean recruiterReplyReceived = false;

    @PrePersist
    public void onCreate() {
        createdAt = LocalDateTime.now();

    }
}