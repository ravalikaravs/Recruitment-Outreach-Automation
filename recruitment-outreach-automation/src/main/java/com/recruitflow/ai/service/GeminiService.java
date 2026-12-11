package com.recruitflow.ai.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Map;

@Service
public class GeminiService {

    @Value("${gemini.api.key}")
    private String apiKey;

    @Value("${gemini.api.url}")
    private String apiUrl;

    @Value("${gemini.api.model}")
    private String model;

    private final RestClient restClient;

    public GeminiService(RestClient.Builder builder) {
        this.restClient = builder.build();
    }

    public String customizeResume(String resumeText, String jobDescription) {

        String prompt = """
            You are an expert resume writer.

            Customize the candidate's resume for the job description provided.

            Rules:
            1. Use only information present in the original resume.
            2. Do not invent skills, qualifications, projects, or experience.
            3. Highlight relevant existing skills and experience.
            4. Improve wording and professional presentation.
            5. Keep the resume truthful.
            6. Return only the customized resume text.

            ORIGINAL RESUME:
            %s

            JOB DESCRIPTION:
            %s
            """.formatted(resumeText, jobDescription);

        Map<String, Object> requestBody = Map.of(
                "contents", List.of(
                        Map.of(
                                "parts", List.of(
                                        Map.of("text", prompt)
                                )
                        )
                )
        );

        Map<?, ?> response = restClient.post()
                .uri(apiUrl + model + ":generateContent")
                .header("x-goog-api-key", apiKey)
                .body(requestBody)
                .retrieve()
                .body(Map.class);

        if (response == null || !response.containsKey("candidates")) {
            throw new IllegalStateException("Gemini returned an empty response.");
        }

        List<?> candidates = (List<?>) response.get("candidates");

        if (candidates.isEmpty()) {
            throw new IllegalStateException("Gemini did not generate a response.");
        }

        Map<?, ?> candidate = (Map<?, ?>) candidates.get(0);
        Map<?, ?> content = (Map<?, ?>) candidate.get("content");
        List<?> parts = (List<?>) content.get("parts");
        Map<?, ?> firstPart = (Map<?, ?>) parts.get(0);

        return firstPart.get("text").toString();
    }
}