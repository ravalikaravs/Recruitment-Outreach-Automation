package com.recruitflow.scraping;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/scraping")
public class ScrapingController {

    private final ScrapingService scrapingService;

    public ScrapingController(ScrapingService scrapingService) {
        this.scrapingService = scrapingService;
    }

    @PostMapping("/candidate/{candidateId}")
    public ResponseEntity<String> scrapeCandidateRoles(
            @PathVariable Long candidateId) {

        scrapingService.searchCandidateRoles(candidateId);

        return ResponseEntity.ok(
                "LinkedIn searches completed for candidate: " + candidateId
        );
    }
}
