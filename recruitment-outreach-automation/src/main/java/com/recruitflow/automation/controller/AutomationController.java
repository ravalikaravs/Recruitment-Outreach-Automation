package com.recruitflow.automation.controller;

import com.recruitflow.automation.dto.AutomationResponse;
import com.recruitflow.automation.service.AutomationService;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/automation")
@RequiredArgsConstructor
public class AutomationController {

    private final AutomationService automationService;

    @PostMapping("/candidate/{candidateId}")
    public ResponseEntity<AutomationResponse> runAutomation(
            @PathVariable Long candidateId) {

        AutomationResponse response =
                automationService.runForCandidate(candidateId);

        return ResponseEntity.ok(response);
    }
}