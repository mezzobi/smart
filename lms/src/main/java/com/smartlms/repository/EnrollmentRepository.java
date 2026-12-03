package com.smartlms.repository;

import com.smartlms.domain.Enrollment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface EnrollmentRepository extends JpaRepository<Enrollment, Long> {
    Optional<Enrollment> findByStudentEmailIgnoreCaseAndCourseId(String studentEmail, Long courseId);
}
