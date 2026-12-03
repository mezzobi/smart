package com.smartlms.service;

import com.smartlms.api.ApiDtos;
import com.smartlms.domain.Course;
import com.smartlms.domain.Enrollment;
import com.smartlms.domain.Lesson;
import com.smartlms.domain.Question;
import com.smartlms.domain.Quiz;
import com.smartlms.repository.CourseRepository;
import com.smartlms.repository.EnrollmentRepository;
import com.smartlms.repository.LessonRepository;
import com.smartlms.repository.QuizRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;

@Service
public class LmsService {
    private final CourseRepository courseRepository;
    private final LessonRepository lessonRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final QuizRepository quizRepository;

    public LmsService(CourseRepository courseRepository, LessonRepository lessonRepository,
                      EnrollmentRepository enrollmentRepository, QuizRepository quizRepository) {
        this.courseRepository = courseRepository;
        this.lessonRepository = lessonRepository;
        this.enrollmentRepository = enrollmentRepository;
        this.quizRepository = quizRepository;
    }

    @Transactional
    public ApiDtos.CourseResponse createCourse(ApiDtos.CourseRequest request) {
        Course course = courseRepository.save(new Course(request.title().trim(),
                request.description().trim(), request.instructor().trim()));
        return toCourseResponse(course);
    }

    @Transactional(readOnly = true)
    public List<ApiDtos.CourseResponse> listCourses() {
        return courseRepository.findAll().stream().map(this::toCourseResponse).toList();
    }

    @Transactional(readOnly = true)
    public ApiDtos.CourseResponse getCourse(Long courseId) {
        return toCourseResponse(findCourse(courseId));
    }

    @Transactional
    public ApiDtos.LessonDetails createLesson(Long courseId, ApiDtos.LessonRequest request) {
        Course course = findCourse(courseId);
        Lesson lesson = new Lesson(request.title().trim(), request.content().trim(), request.position());
        course.addLesson(lesson);
        courseRepository.save(course);
        return toLessonDetails(lesson);
    }

    @Transactional(readOnly = true)
    public ApiDtos.LessonDetails getLesson(Long lessonId) {
        return toLessonDetails(findLesson(lessonId));
    }

    @Transactional
    public ApiDtos.EnrollmentResponse enroll(ApiDtos.EnrollmentRequest request) {
        Course course = findCourse(request.courseId());
        String email = request.studentEmail().trim().toLowerCase(Locale.ROOT);
        if (enrollmentRepository.findByStudentEmailIgnoreCaseAndCourseId(email, course.getId()).isPresent()) {
            throw new ConflictException("Student is already enrolled in this course");
        }
        return toEnrollmentResponse(enrollmentRepository.save(new Enrollment(email, course)));
    }

    @Transactional(readOnly = true)
    public ApiDtos.EnrollmentResponse getEnrollment(Long enrollmentId) {
        return toEnrollmentResponse(findEnrollment(enrollmentId));
    }

    @Transactional
    public ApiDtos.EnrollmentResponse completeLesson(Long enrollmentId, Long lessonId) {
        Enrollment enrollment = findEnrollment(enrollmentId);
        Lesson lesson = findLesson(lessonId);
        if (!Objects.equals(enrollment.getCourse().getId(), lesson.getCourse().getId())) {
            throw new ConflictException("Lesson does not belong to the enrolled course");
        }
        enrollment.markLessonComplete(lessonId);
        return toEnrollmentResponse(enrollment);
    }

    @Transactional
    public ApiDtos.QuizResponse createQuiz(Long lessonId, ApiDtos.QuizRequest request) {
        Lesson lesson = findLesson(lessonId);
        Quiz quiz = new Quiz(request.title().trim(), lesson);
        for (ApiDtos.QuestionRequest questionRequest : request.questions()) {
            String correctAnswer = questionRequest.correctAnswer().trim();
            List<String> options = questionRequest.options().stream().map(String::trim).toList();
            if (options.stream().noneMatch(option -> option.equalsIgnoreCase(correctAnswer))) {
                throw new IllegalArgumentException("The correct answer must match one of the question options");
            }
            quiz.addQuestion(new Question(questionRequest.prompt().trim(), options, correctAnswer));
        }
        return toQuizResponse(quizRepository.save(quiz));
    }

    @Transactional(readOnly = true)
    public ApiDtos.QuizResponse getQuiz(Long quizId) {
        return toQuizResponse(findQuiz(quizId));
    }

    @Transactional
    public ApiDtos.QuizResult submitQuiz(Long quizId, ApiDtos.QuizAttemptRequest request) {
        Quiz quiz = findQuiz(quizId);
        Enrollment enrollment = findEnrollment(request.enrollmentId());
        if (!Objects.equals(enrollment.getCourse().getId(), quiz.getLesson().getCourse().getId())) {
            throw new ConflictException("Student is not enrolled in the quiz's course");
        }
        Map<Long, Question> questionsById = new LinkedHashMap<>();
        for (Question question : quiz.getQuestions()) {
            questionsById.put(question.getId(), question);
        }
        if (!questionsById.keySet().containsAll(request.answers().keySet())) {
            throw new IllegalArgumentException("Answers contain a question that does not belong to this quiz");
        }

        Map<Long, Boolean> results = new LinkedHashMap<>();
        int correct = 0;
        for (Question question : quiz.getQuestions()) {
            String answer = request.answers().get(question.getId());
            boolean isCorrect = answer != null && answer.trim().equalsIgnoreCase(question.getCorrectAnswer());
            results.put(question.getId(), isCorrect);
            if (isCorrect) {
                correct++;
            }
        }
        int total = quiz.getQuestions().size();
        int score = total == 0 ? 0 : (correct * 100) / total;
        return new ApiDtos.QuizResult(quiz.getId(), correct, total, score, results);
    }

    @Transactional(readOnly = true)
    public Course findCourse(Long courseId) {
        return courseRepository.findById(courseId)
                .orElseThrow(() -> new ResourceNotFoundException("Course " + courseId + " was not found"));
    }

    @Transactional(readOnly = true)
    public boolean isEnrolled(String email, Long courseId) {
        return enrollmentRepository.findByStudentEmailIgnoreCaseAndCourseId(email, courseId).isPresent();
    }

    private Lesson findLesson(Long lessonId) {
        return lessonRepository.findById(lessonId)
                .orElseThrow(() -> new ResourceNotFoundException("Lesson " + lessonId + " was not found"));
    }

    private Enrollment findEnrollment(Long enrollmentId) {
        return enrollmentRepository.findById(enrollmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Enrollment " + enrollmentId + " was not found"));
    }

    private Quiz findQuiz(Long quizId) {
        return quizRepository.findById(quizId)
                .orElseThrow(() -> new ResourceNotFoundException("Quiz " + quizId + " was not found"));
    }

    private ApiDtos.CourseResponse toCourseResponse(Course course) {
        List<ApiDtos.LessonSummary> lessons = course.getLessons().stream()
                .sorted((first, second) -> Integer.compare(first.getPosition(), second.getPosition()))
                .map(lesson -> new ApiDtos.LessonSummary(lesson.getId(), lesson.getTitle(), lesson.getPosition()))
                .toList();
        return new ApiDtos.CourseResponse(course.getId(), course.getTitle(), course.getDescription(),
                course.getInstructor(), course.getCreatedAt(), lessons);
    }

    private ApiDtos.LessonDetails toLessonDetails(Lesson lesson) {
        return new ApiDtos.LessonDetails(lesson.getId(), lesson.getTitle(), lesson.getContent(),
                lesson.getPosition(), lesson.getCourse().getId());
    }

    private ApiDtos.EnrollmentResponse toEnrollmentResponse(Enrollment enrollment) {
        int total = enrollment.getCourse().getLessons().size();
        int completed = enrollment.getCompletedLessonIds().size();
        int percent = total == 0 ? 0 : (completed * 100) / total;
        return new ApiDtos.EnrollmentResponse(enrollment.getId(), enrollment.getStudentEmail(),
                enrollment.getCourse().getId(), enrollment.getCourse().getTitle(), enrollment.getEnrolledAt(),
                completed, total, percent);
    }

    private ApiDtos.QuizResponse toQuizResponse(Quiz quiz) {
        List<ApiDtos.QuestionResponse> questions = quiz.getQuestions().stream()
                .map(question -> new ApiDtos.QuestionResponse(
                        question.getId(), question.getPrompt(), question.getOptions()))
                .toList();
        return new ApiDtos.QuizResponse(quiz.getId(), quiz.getTitle(), quiz.getLesson().getId(), questions);
    }
}
