package com.smartlms.domain;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.time.Instant;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "enrollments",
        uniqueConstraints = @UniqueConstraint(columnNames = {"student_email", "course_id"}),
        indexes = @Index(name = "idx_enrollment_email", columnList = "student_email"))
public class Enrollment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "student_email", nullable = false)
    private String studentEmail;

    private Instant enrolledAt = Instant.now();

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "course_id", nullable = false)
    private Course course;

    @ElementCollection
    @CollectionTable(name = "completed_lessons", joinColumns = @JoinColumn(name = "enrollment_id"))
    @Column(name = "lesson_id")
    private Set<Long> completedLessonIds = new HashSet<>();

    protected Enrollment() {
    }

    public Enrollment(String studentEmail, Course course) {
        this.studentEmail = studentEmail;
        this.course = course;
    }

    public boolean markLessonComplete(Long lessonId) {
        return completedLessonIds.add(lessonId);
    }

    public Long getId() { return id; }
    public String getStudentEmail() { return studentEmail; }
    public Instant getEnrolledAt() { return enrolledAt; }
    public Course getCourse() { return course; }
    public Set<Long> getCompletedLessonIds() { return completedLessonIds; }
}
