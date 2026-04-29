package com.learnflow.service;

import com.learnflow.dto.EnrollmentDto;
import com.learnflow.model.Course;
import com.learnflow.model.Enrollment;
import com.learnflow.model.User;
import com.learnflow.repository.CourseRepository;
import com.learnflow.repository.EnrollmentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class EnrollmentService {

    private final EnrollmentRepository enrollmentRepository;
    private final CourseRepository courseRepository;

    @Transactional
    public EnrollmentDto enroll(Long courseId, User student) {
        Course course = courseRepository.findById(courseId)
            .orElseThrow(() -> new RuntimeException("Course not found"));

        if (course.getStatus() != Course.Status.APPROVED) {
            throw new RuntimeException("Course is not available for enrollment");
        }
        if (enrollmentRepository.existsByStudentAndCourse(student, course)) {
            throw new RuntimeException("Already enrolled in this course");
        }

        Enrollment enrollment = new Enrollment();
        enrollment.setStudent(student);
        enrollment.setCourse(course);
        return new EnrollmentDto(enrollmentRepository.save(enrollment));
    }

    public List<EnrollmentDto> getMyEnrollments(User student) {
        return enrollmentRepository.findByStudent(student).stream()
            .map(EnrollmentDto::new)
            .collect(Collectors.toList());
    }

    public boolean isEnrolled(Long courseId, User student) {
        return courseRepository.findById(courseId)
            .map(c -> enrollmentRepository.existsByStudentAndCourse(student, c))
            .orElse(false);
    }
}
