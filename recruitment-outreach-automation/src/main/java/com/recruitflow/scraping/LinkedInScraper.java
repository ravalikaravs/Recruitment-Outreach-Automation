package com.recruitflow.scraping;

import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserContext;
import com.microsoft.playwright.Page;
import org.springframework.stereotype.Component;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@Component
public class LinkedInScraper {
    public BrowserContext createAuthenticatedContext(Browser browser) {

        // 1. Locate the saved LinkedIn session
        Path sessionPath = Paths.get("session.json");

        // 2. Check whether the session file exists
        if (!Files.exists(sessionPath)) {
            throw new IllegalStateException(
                    "LinkedIn session file not found."
            );
        }

        // 3. Create a browser context using the saved session
        BrowserContext context = browser.newContext(
                new Browser.NewContextOptions()
                        .setStorageStatePath(sessionPath)
        );

        return context;
    }


    public void searchPosts(Page page, String role) {

        String encodedRole = URLEncoder.encode(
                role,
                StandardCharsets.UTF_8
        );

        String searchUrl =
                "https://www.linkedin.com/search/results/content/"
                        + "?keywords=" + encodedRole
                        + "&datePosted=%5B%22past-24h%22%5D";

        page.navigate(searchUrl);
    }

}
