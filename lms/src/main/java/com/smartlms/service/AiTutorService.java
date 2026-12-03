package com.smartlms.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.smartlms.api.ApiDtos;
import com.smartlms.domain.Course;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Map;

@Service
public class AiTutorService {
    private final RestClient restClient;
    private final LmsService lmsService;
    private final String apiKey;
    private final String apiUrl;
    private final String model;

    public AiTutorService(RestClient.Builder restClientBuilder,
                          LmsService lmsService,
                          @Value("${ai.api-key:}") String apiKey,
                          @Value("${ai.api-url}") String apiUrl,
                          @Value("${ai.model}") String model) {
        this.restClient = restClientBuilder.build();
        this.lmsService = lmsService;
        this.apiKey = apiKey;
        this.apiUrl = apiUrl;
        this.model = model;
    }

    public ApiDtos.TutorResponse answer(ApiDtos.TutorRequest request) {
        if (apiKey.isBlank()) {
            throw new AiNotConfiguredException("AI tutoring is unavailable: set the AI_API_KEY environment variable");
        }

        String courseContext = "No specific course selected.";
        if (request.courseId() != null) {
            Course course = lmsService.findCourse(request.courseId());
            if (!lmsService.isEnrolled(request.studentEmail(), course.getId())) {
                throw new ConflictException("Student must be enrolled in the selected course to use its AI tutor");
            }
            courseContext = "Course: " + course.getTitle() + "\nCourse description: " + course.getDescription();
        }

        Map<String, Object> payload = Map.of(
                "model", model,
                "messages", List.of(
                        Map.of("role", "system", "content",
                                "You are a supportive learning tutor. Explain concepts clearly, guide the learner "
                                        + "step by step, and encourage understanding instead of simply giving answers. "
                                        + "Use the supplied course context when relevant. " + courseContext),
                        Map.of("role", "user", "content", request.question())
                )
        );

        JsonNode response = restClient.post()
                .uri(apiUrl)
                .contentType(MediaType.APPLICATION_JSON)
                .header("Authorization", "Bearer " + apiKey)
                .body(payload)
                .retrieve()
                .body(JsonNode.class);
        JsonNode content = response == null ? null : response.path("choices").path(0).path("message").path("content");
        if (content == null || !content.isTextual() || content.asText().isBlank()) {
            throw new AiProviderException("AI provider returned an empty or invalid response");
        }
        return new ApiDtos.TutorResponse(content.asText());
    }
}
