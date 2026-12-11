package com.recruitflow.scraping;
import com.microsoft.playwright.*;

public class BrowserTest {

    public static void main(String[] args) {

        try (Playwright playwright = Playwright.create()) {

            Browser browser = playwright.chromium().launch(
                    new BrowserType.LaunchOptions().setHeadless(false)
            );
            Page page = browser.newPage();
            page.navigate("https://www.google.com");
            page.waitForTimeout(10000);
        }
    }

}
