package com.recruitflow.scraping;

import com.microsoft.playwright.*;

import java.nio.file.Paths;

public class LinkedInSessionTest {
    public static void main(String[] args) {

        try (Playwright playwright = Playwright.create()) {

            Browser browser = playwright.chromium().launch(
                    new BrowserType.LaunchOptions()
                            .setHeadless(false)
            );


            LinkedInScraper scraper = new LinkedInScraper();
            BrowserContext context = scraper.createAuthenticatedContext(browser);

            Page page = context.newPage();

            scraper.searchPosts(page, "Data Analyst");

            page.waitForTimeout(15000);

            browser.close();
        }
    }
}
