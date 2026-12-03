package com.smartlms.service;

import com.smartlms.api.ApiDtos;
import com.smartlms.domain.Lesson;
import com.smartlms.repository.CourseRepository;
import com.smartlms.repository.EnrollmentRepository;
import com.smartlms.repository.LessonRepository;
import com.smartlms.repository.QuizRepository;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class LmsServiceTest {
    private final CourseRepository courseRepository = mock(CourseRepository.class);
    private final LessonRepository lessonRepository = mock(LessonRepository.class);
    private final EnrollmentRepository enrollmentRepository = mock(EnrollmentRepository.class);
    private final QuizRepository quizRepository = mock(QuizRepository.class);
    private final LmsService service = new LmsService(
            courseRepository, lessonRepository, enrollmentRepository, quizRepository);

    @Test
    void quizCreationRejectsCorrectAnswerNotPresentAmongChoices() {
        when(lessonRepository.findById(12L)).thenReturn(Optional.of(new Lesson("Intro", "Content", 1)));
        ApiDtos.QuizRequest request = new ApiDtos.QuizRequest("Basics", List.of(
                new ApiDtos.QuestionRequest("Choose one", List.of("A", "B"), "C")));

        assertThrows(IllegalArgumentException.class, () -> service.createQuiz(12L, request));
        verify(quizRepository, never()).save(org.mockito.ArgumentMatchers.any());
    }
}
