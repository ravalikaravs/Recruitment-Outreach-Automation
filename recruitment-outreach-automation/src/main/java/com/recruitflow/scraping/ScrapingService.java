package com.recruitflow.scraping;

import com.microsoft.playwright.*;
import com.recruitflow.candidate.dto.CandidateRoleResponse;
import com.recruitflow.candidate.service.CandidateRoleService;
import com.recruitflow.job.dto.ScrapedJobPostRequest;
import com.recruitflow.job.service.JobPostService;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class ScrapingService {

    private final CandidateRoleService candidateRoleService;
    private final LinkedInScraper linkedInScraper;
    private final JobPostService jobPostService;
    public ScrapingService(
            CandidateRoleService candidateRoleService,
            LinkedInScraper linkedInScraper,
            JobPostService jobPostService) {

        this.candidateRoleService = candidateRoleService;
        this.linkedInScraper = linkedInScraper;
        this.jobPostService = jobPostService;
    }

    public void searchCandidateRoles(Long candidateId) {

        // 1. Retrieve all roles belonging to this candidate
        List<CandidateRoleResponse> roles =
                candidateRoleService.getAllRolesByCandidateId(candidateId);

        if (roles.isEmpty()) {
            throw new IllegalStateException(
                    "No roles found for this candidate."
            );
        }

        // 2. Create Playwright
        try (Playwright playwright = Playwright.create()) {

            // 3. Launch Chromium
            Browser browser = playwright.chromium().launch(
                    new BrowserType.LaunchOptions()
                            .setHeadless(false)
            );

            try {
                // 4. Restore LinkedIn session
                BrowserContext context =
                        linkedInScraper.createAuthenticatedContext(browser);

                try {
                    Page page = context.newPage();

                    // 5. Search for every candidate role
                    for (CandidateRoleResponse role : roles) {

                        String roleName = role.getRoleName();

                        System.out.println(
                                "Searching for: " + roleName
                        );

                        linkedInScraper.searchPosts(page, roleName);

                        page.waitForTimeout(5000);
                        Locator postMenus = page.locator(
                                "button[aria-label*='Open control menu for post']"
                        );


                        int postCount = postMenus.count();

                        for (int i = 0; i < postCount; i++) {
                            Locator postButton = postMenus.nth(i);
                            String author = postButton.getAttribute("aria-label");
                            Object postText = postButton.evaluate("""
                                button => {
                                    let parent = button.parentElement;
                        
                                    while (parent &&
                                           !parent.querySelector('[data-testid="expandable-text-box"]')) {
                                        parent = parent.parentElement;
                                    }
                        
                                    return parent ? parent.innerText : "";
                                }
                                """);
                            String content = String.valueOf(postText);

                            Pattern emailPattern = Pattern.compile(
                                    "[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}"
                            );

                            Matcher matcher = emailPattern.matcher(content);

                            String email = matcher.find() ? matcher.group() : null;
                            if (email == null) {
                                System.out.println("Skipping post: No email found.");
                                continue;
                            }
                            Object postUrlResult = postButton.evaluate("""
                                button => {
                                    let parent = button.parentElement;
                            
                                    for (let i = 0; parent && i < 3; i++) {
                                        const link = parent.querySelector(
                                            'a[href*="highlightedUpdateUrn"]'
                                        );
                            
                                        if (link) return link.href;
                            
                                        parent = parent.parentElement;
                                    }
                            
                                    return null;
                                }
                                """);

                            String postUrl = postUrlResult == null
                                    ? ""
                                    : postUrlResult.toString();

                            if (postUrl.isBlank()) {
                                System.out.println("Skipping post: Individual post URL not found.");
                                continue;
                            }

                            ScrapedJobPostRequest request = new ScrapedJobPostRequest();

                            request.setRecruiterName(
                                    author.replace("Open control menu for post by ", "")
                            );

                            request.setRecruiterEmail(email);
                            request.setRole(roleName);
                            request.setPostUrl(postUrl);
                            request.setJobDescription(content);

                            try {
                                jobPostService.saveScrapedJobPost(request);
                                System.out.println("Job post saved successfully.");

                            } catch (Exception e) {
                                System.out.println("Could not save post: " + e.getMessage());
                            }
                        }
                    }

                } finally {
                    context.close();
                }

            } finally {
                browser.close();
            }
        }
    }

}
