package com.smartlms.api;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.Min;

import java.time.Instant;
import java.util.List;
import java.util.Map;

public final class ApiDtos {
    private ApiDtos() {
    }

    public record CourseRequest(
            @NotBlank @Size(max = 200) String title,
            @NotBlank @Size(max = 5000) String description,
            @NotBlank @Size(max = 200) String instructor) {
    }

    public record LessonRequest(
            @NotBlank @Size(max = 200) String title,
            @NotBlank @Size(max = 20000) String content,
            @NotNull @Min(1) Integer position) {
    }

    public record EnrollmentRequest(@Email @NotBlank String studentEmail, @NotNull Long courseId) {
    }

    public record QuestionRequest(
            @NotBlank @Size(max = 1500) String prompt,
            @NotEmpty @Size(min = 2, max = 8) List<@NotBlank String> options,
            @NotBlank String correctAnswer) {
    }

    public record QuizRequest(
            @NotBlank @Size(max = 200) String title,
            @NotEmpty List<@Valid QuestionRequest> questions) {
    }

    public record QuizAttemptRequest(@NotNull Long enrollmentId, @NotNull Map<Long, String> answers) {
    }

    public record TutorRequest(
            @Email @NotBlank String studentEmail,
            Long courseId,
            @NotBlank @Size(max = 4000) String question) {
    }

    public record LessonSummary(Long id, String title, int position) {
    }

    public record LessonDetails(Long id, String title, String content, int position, Long courseId) {
    }

    public record CourseResponse(
            Long id, String title, String description, String instructor, Instant createdAt,
            List<LessonSummary> lessons) {
    }

    public record EnrollmentResponse(
            Long id, String studentEmail, Long courseId, String courseTitle, Instant enrolledAt,
            int completedLessons, int totalLessons, int progressPercent) {
    }

    public record QuestionResponse(Long id, String prompt, List<String> options) {
    }

    public record QuizResponse(Long id, String title, Long lessonId, List<QuestionResponse> questions) {
    }

    public record QuizResult(Long quizId, int correctAnswers, int totalQuestions, int scorePercent,
                             Map<Long, Boolean> results) {
    }

    public record TutorResponse(String answer) {
    }

    public record ErrorResponse(String error, Instant timestamp) {
    }
}
