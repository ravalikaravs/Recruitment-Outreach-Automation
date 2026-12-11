package com.recruitflow.scraping;

import com.microsoft.playwright.*;

import java.nio.file.Paths;
import java.util.Scanner;

public class LinkedInLogin {

    public static void main(String[] args){
        try (Playwright playwright = Playwright.create()) {

            Browser browser = playwright.chromium().launch(
                    new BrowserType.LaunchOptions()
                            .setHeadless(false)
            );

            BrowserContext context = browser.newContext();

            Page page = context.newPage();

            page.navigate("https://www.linkedin.com/login");

            System.out.println("Log in to LinkedIn in the browser.");

            System.out.println("After successful login, press ENTER here.");

            Scanner scanner = new Scanner(System.in);
            scanner.nextLine();

            context.storageState(
                    new BrowserContext.StorageStateOptions()
                            .setPath(Paths.get("session.json"))
            );

            System.out.println("LinkedIn session saved successfully.");

            browser.close();
        }
    }
}
