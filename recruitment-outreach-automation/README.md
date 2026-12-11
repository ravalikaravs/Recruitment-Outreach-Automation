# Recruitment & Outreach Automation System

An AI-powered recruitment and outreach automation backend built using Java and Spring Boot.

## Overview

This project automates parts of the job application and recruiter outreach process. It helps candidates discover relevant job opportunities, customize resumes for specific roles, and prepare personalized email drafts.

## Key Features

- Candidate registration and management
- Job role preferences
- LinkedIn job post scraping
- Job post filtering and duplicate detection
- AI-powered resume customization using Google Gemini
- Customized resume generation in PDF format
- Personalized recruiter email draft generation
- Email draft management and approval workflow
- Follow-up management
- Analytics and automation endpoints

## Technology Stack

- Java
- Spring Boot
- Spring Data JPA / Hibernate
- MySQL
- Google Gemini API
- Maven
- Playwright
- Swagger / OpenAPI
- Postman

## Project Structure

The application follows a modular backend architecture with modules for candidates, jobs, recruiters, scraping, AI, resumes, email drafts, follow-ups, analytics, and automation.

## Running the Project

1. Clone the repository.
2. Configure your MySQL database.
3. Configure the required environment variables and API credentials.
4. Build the project using Maven:

   ```bash
   mvn clean install
   ```

5. Run the Spring Boot application:

   ```bash
   mvn spring-boot:run
   ```

6. Access the API documentation through Swagger UI:

   `http://localhost:8080/swagger-ui/index.html`

## Important Note

The system generates personalized email drafts for review. Emails are not sent automatically; sending requires a separate approval action.

## Future Improvements

- Improved scraping reliability
- Better handling of AI API quotas and failures
- Enhanced automation monitoring
- Additional analytics and reporting
