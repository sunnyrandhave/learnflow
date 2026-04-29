package com.learnflow.service;

import com.learnflow.dto.UserDto;
import com.learnflow.model.Course;
import com.learnflow.model.Enrollment;
import com.learnflow.model.User;
import com.learnflow.repository.CourseContentRepository;
import com.learnflow.repository.CourseRepository;
import com.learnflow.repository.EnrollmentRepository;
import com.learnflow.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AdminService {

    private final UserRepository userRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final CourseRepository courseRepository;
    private final CourseContentRepository courseContentRepository;

    public List<UserDto> getAllUsers() {
        return userRepository.findAll().stream()
                .map(UserDto::new)
                .collect(Collectors.toList());
    }

    /**
     * Deletes a user and all associated data in the correct FK order:
     *
     * For STUDENT:  enrollments → user
     * For INSTRUCTOR: enrollments-on-their-courses → course-contents → courses → student-enrollments → user
     * For ADMIN:    user only (admins don't own courses)
     */
    @Transactional
    public void deleteUser(Long id, User currentUser) {
        if (currentUser.getId().equals(id)) {
            throw new RuntimeException("Cannot delete your own account");
        }

        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // 1. Delete student enrollments (courses they enrolled in)
        List<Enrollment> studentEnrollments = enrollmentRepository.findByStudent(user);
        enrollmentRepository.deleteAll(studentEnrollments);

        // 2. If instructor: delete everything tied to their courses
        if (user.getRole() == User.Role.INSTRUCTOR) {
            List<Course> instructorCourses = courseRepository.findByInstructor(user);
            for (Course course : instructorCourses) {
                // 2a. Delete all student enrollments in this course
                List<Enrollment> courseEnrollments = enrollmentRepository.findByCourse(course);
                enrollmentRepository.deleteAll(courseEnrollments);
                // 2b. Delete all content items of this course
                courseContentRepository.deleteAll(course.getContents());
            }
            // 2c. Now delete the courses themselves
            courseRepository.deleteAll(instructorCourses);
        }

        // 3. Finally delete the user
        userRepository.delete(user);
    }

    public Map<String, Long> getDashboardStats(CourseRepository courseRepo) {
        return Map.of(
            "totalUsers",       userRepository.count(),
            "totalCourses",     courseRepo.count(),
            "approvedCourses",  (long) courseRepo.findByStatus(Course.Status.APPROVED).size(),
            "pendingCourses",   (long) courseRepo.findByStatus(Course.Status.PENDING).size(),
            "totalEnrollments", enrollmentRepository.count()
        );
    }
}
