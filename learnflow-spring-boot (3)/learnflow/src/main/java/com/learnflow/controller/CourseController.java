package com.learnflow.controller;

import com.learnflow.dto.CourseDto;
import com.learnflow.model.User;
import com.learnflow.repository.UserRepository;
import com.learnflow.service.CourseService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/courses")
@RequiredArgsConstructor
public class CourseController {

    private final CourseService courseService;
    private final UserRepository userRepository;

    @GetMapping("/approved")
    public ResponseEntity<List<CourseDto.CourseResponse>> getApproved(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String category) {
        return ResponseEntity.ok(courseService.getApprovedCourses(search, category));
    }

    @GetMapping("/categories")
    public ResponseEntity<List<String>> getCategories() {
        return ResponseEntity.ok(courseService.getCategories());
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getCourse(@PathVariable Long id) {
        try {
            return ResponseEntity.ok(courseService.getCourseById(id));
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping("/mine")
    public ResponseEntity<?> getMyCourses(@RequestParam Long userId) {
        User user = getUser(userId);
        return ResponseEntity.ok(courseService.getInstructorCourses(user));
    }

    @PostMapping
    public ResponseEntity<?> createCourse(
            @Valid @RequestBody CourseDto.CreateRequest req,
            @RequestParam Long userId) {
        try {
            User user = getUser(userId);
            return ResponseEntity.ok(courseService.createCourse(req, user));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateCourse(
            @PathVariable Long id,
            @RequestBody CourseDto.UpdateRequest req,
            @RequestParam Long userId) {
        try {
            User user = getUser(userId);
            return ResponseEntity.ok(courseService.updateCourse(id, req, user));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteCourse(
            @PathVariable Long id,
            @RequestParam Long userId) {
        try {
            User user = getUser(userId);
            courseService.deleteCourse(id, user);
            return ResponseEntity.ok(Map.of("message", "Course deleted"));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/{id}/content")
    public ResponseEntity<?> addContent(
            @PathVariable Long id,
            @RequestBody CourseDto.ContentRequest req,
            @RequestParam Long userId) {
        try {
            User user = getUser(userId);
            return ResponseEntity.ok(courseService.addContent(id, req, user));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @DeleteMapping("/{courseId}/content/{contentId}")
    public ResponseEntity<?> removeContent(
            @PathVariable Long courseId,
            @PathVariable Long contentId,
            @RequestParam Long userId) {
        try {
            User user = getUser(userId);
            courseService.removeContent(courseId, contentId, user);
            return ResponseEntity.ok(Map.of("message", "Content removed"));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    private User getUser(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }
}
