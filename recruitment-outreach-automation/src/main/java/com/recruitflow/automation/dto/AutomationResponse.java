package com.recruitflow.automation.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class AutomationResponse {

    private int jobsFound;
    private int draftsCreated;
    private String message;
}