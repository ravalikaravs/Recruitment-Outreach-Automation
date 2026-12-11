package com.recruitflow.analytics.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AnalyticsResponse {

    private long totalRecruiters;

    private long totalJobPosts;

    private long emailsSent;

    private long pendingEmails;

    private long followUpsSent;

    private long repliesReceived;
}
