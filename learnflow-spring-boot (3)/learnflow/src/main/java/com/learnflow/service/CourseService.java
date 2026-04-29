package com.learnflow.service;

import com.learnflow.dto.CourseDto;
import com.learnflow.model.Course;
import com.learnflow.model.CourseContent;
import com.learnflow.model.Enrollment;
import com.learnflow.model.User;
import com.learnflow.repository.CourseContentRepository;
import com.learnflow.repository.CourseRepository;
import com.learnflow.repository.EnrollmentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CourseService {

    private final CourseRepository courseRepository;
    private final CourseContentRepository contentRepository;
    private final EnrollmentRepository enrollmentRepository;

    public List<CourseDto.CourseResponse> getApprovedCourses(String search, String category) {
        List<Course> courses;
        if (search != null && !search.isBlank()) {
            courses = courseRepository.searchApproved(search);
        } else if (category != null && !category.isBlank() && !category.equals("All")) {
            courses = courseRepository.findApprovedByCategory(category);
        } else {
            courses = courseRepository.findByStatus(Course.Status.APPROVED);
        }
        return courses.stream().map(CourseDto.CourseResponse::new).collect(Collectors.toList());
    }

    public List<CourseDto.CourseResponse> getAllCourses() {
        return courseRepository.findAll().stream()
            .map(CourseDto.CourseResponse::new).collect(Collectors.toList());
    }

    public List<CourseDto.CourseResponse> getInstructorCourses(User instructor) {
        return courseRepository.findByInstructor(instructor).stream()
            .map(CourseDto.CourseResponse::new).collect(Collectors.toList());
    }

    public CourseDto.CourseResponse getCourseById(Long id) {
        Course c = courseRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Course not found"));
        return new CourseDto.CourseResponse(c);
    }

    @Transactional
    public CourseDto.CourseResponse createCourse(CourseDto.CreateRequest req, User instructor) {
        Course course = new Course();
        course.setTitle(req.getTitle());
        course.setDescription(req.getDescription());
        course.setDuration(req.getDuration());
        course.setCategory(req.getCategory());
        course.setInstructor(instructor);
        course.setStatus(Course.Status.PENDING);
        return new CourseDto.CourseResponse(courseRepository.save(course));
    }

    @Transactional
    public CourseDto.CourseResponse updateCourse(Long id, CourseDto.UpdateRequest req, User user) {
        Course course = courseRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Course not found"));
        boolean isAdmin = user.getRole() == User.Role.ADMIN;
        boolean isOwner = course.getInstructor().getId().equals(user.getId());
        if (!isAdmin && !isOwner) throw new RuntimeException("Unauthorized");
        if (req.getTitle() != null && !req.getTitle().isBlank()) course.setTitle(req.getTitle());
        if (req.getDescription() != null) course.setDescription(req.getDescription());
        if (req.getDuration() != null) course.setDuration(req.getDuration());
        if (req.getCategory() != null) course.setCategory(req.getCategory());
        return new CourseDto.CourseResponse(courseRepository.save(course));
    }

    /**
     * Deletes a course safely:
     * 1. Remove all student enrollments for this course
     * 2. Remove all content items
     * 3. Delete the course itself
     */
    @Transactional
    public void deleteCourse(Long id, User user) {
        Course course = courseRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Course not found"));
        boolean isAdmin = user.getRole() == User.Role.ADMIN;
        boolean isOwner = course.getInstructor().getId().equals(user.getId());
        if (!isAdmin && !isOwner) throw new RuntimeException("Unauthorized");

        // Step 1: delete all enrollments for this course
        List<Enrollment> enrollments = enrollmentRepository.findByCourse(course);
        enrollmentRepository.deleteAll(enrollments);

        // Step 2: delete all content items (orphanRemoval handles this too,
        // but being explicit avoids any lazy-load issues)
        contentRepository.deleteAll(course.getContents());
        course.getContents().clear();

        // Step 3: delete the course
        courseRepository.delete(course);
    }

    @Transactional
    public CourseDto.CourseResponse updateStatus(Long id, String status) {
        Course course = courseRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Course not found"));
        course.setStatus(Course.Status.valueOf(status.toUpperCase()));
        return new CourseDto.CourseResponse(courseRepository.save(course));
    }

    @Transactional
    public CourseDto.CourseResponse addContent(Long courseId, CourseDto.ContentRequest req, User user) {
        Course course = courseRepository.findById(courseId)
            .orElseThrow(() -> new RuntimeException("Course not found"));
        boolean isAdmin = user.getRole() == User.Role.ADMIN;
        boolean isOwner = course.getInstructor().getId().equals(user.getId());
        if (!isAdmin && !isOwner) throw new RuntimeException("Unauthorized");
        CourseContent content = new CourseContent();
        content.setTitle(req.getTitle());
        content.setType(CourseContent.ContentType.valueOf(req.getType().toUpperCase()));
        content.setUrl(req.getUrl());
        content.setCourse(course);
        contentRepository.save(content);
        course.getContents().add(content);
        return new CourseDto.CourseResponse(courseRepository.findById(courseId).get());
    }

    @Transactional
    public void removeContent(Long courseId, Long contentId, User user) {
        Course course = courseRepository.findById(courseId)
            .orElseThrow(() -> new RuntimeException("Course not found"));
        boolean isAdmin = user.getRole() == User.Role.ADMIN;
        boolean isOwner = course.getInstructor().getId().equals(user.getId());
        if (!isAdmin && !isOwner) throw new RuntimeException("Unauthorized");
        contentRepository.deleteById(contentId);
    }

    public List<String> getCategories() {
        return courseRepository.findByStatus(Course.Status.APPROVED).stream()
            .map(Course::getCategory)
            .filter(c -> c != null && !c.isBlank())
            .distinct()
            .sorted()
            .collect(Collectors.toList());
    }
}
