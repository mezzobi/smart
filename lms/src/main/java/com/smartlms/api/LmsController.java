package com.smartlms.api;

import com.smartlms.service.AiTutorService;
import com.smartlms.service.LmsService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api")
public class LmsController {
    private final LmsService lmsService;
    private final AiTutorService aiTutorService;

    public LmsController(LmsService lmsService, AiTutorService aiTutorService) {
        this.lmsService = lmsService;
        this.aiTutorService = aiTutorService;
    }

    @PostMapping("/courses")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiDtos.CourseResponse createCourse(@Valid @RequestBody ApiDtos.CourseRequest request) {
        return lmsService.createCourse(request);
    }

    @GetMapping("/courses")
    public List<ApiDtos.CourseResponse> listCourses() {
        return lmsService.listCourses();
    }

    @GetMapping("/courses/{courseId}")
    public ApiDtos.CourseResponse getCourse(@PathVariable Long courseId) {
        return lmsService.getCourse(courseId);
    }

    @PostMapping("/courses/{courseId}/lessons")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiDtos.LessonDetails createLesson(@PathVariable Long courseId,
                                               @Valid @RequestBody ApiDtos.LessonRequest request) {
        return lmsService.createLesson(courseId, request);
    }

    @GetMapping("/lessons/{lessonId}")
    public ApiDtos.LessonDetails getLesson(@PathVariable Long lessonId) {
        return lmsService.getLesson(lessonId);
    }

    @PostMapping("/enrollments")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiDtos.EnrollmentResponse enroll(@Valid @RequestBody ApiDtos.EnrollmentRequest request) {
        return lmsService.enroll(request);
    }

    @GetMapping("/enrollments/{enrollmentId}")
    public ApiDtos.EnrollmentResponse getEnrollment(@PathVariable Long enrollmentId) {
        return lmsService.getEnrollment(enrollmentId);
    }

    @PostMapping("/enrollments/{enrollmentId}/lessons/{lessonId}/complete")
    public ApiDtos.EnrollmentResponse completeLesson(@PathVariable Long enrollmentId,
                                                      @PathVariable Long lessonId) {
        return lmsService.completeLesson(enrollmentId, lessonId);
    }

    @PostMapping("/lessons/{lessonId}/quizzes")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiDtos.QuizResponse createQuiz(@PathVariable Long lessonId,
                                            @Valid @RequestBody ApiDtos.QuizRequest request) {
        return lmsService.createQuiz(lessonId, request);
    }

    @GetMapping("/quizzes/{quizId}")
    public ApiDtos.QuizResponse getQuiz(@PathVariable Long quizId) {
        return lmsService.getQuiz(quizId);
    }

    @PostMapping("/quizzes/{quizId}/attempts")
    public ApiDtos.QuizResult submitQuiz(@PathVariable Long quizId,
                                          @Valid @RequestBody ApiDtos.QuizAttemptRequest request) {
        return lmsService.submitQuiz(quizId, request);
    }

    @PostMapping("/ai/tutor")
    public ApiDtos.TutorResponse tutor(@Valid @RequestBody ApiDtos.TutorRequest request) {
        return aiTutorService.answer(request);
    }
}
