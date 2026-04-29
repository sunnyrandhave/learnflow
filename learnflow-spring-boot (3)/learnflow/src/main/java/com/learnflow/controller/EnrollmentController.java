package com.learnflow.controller;

import com.learnflow.dto.EnrollmentDto;
import com.learnflow.model.User;
import com.learnflow.repository.UserRepository;
import com.learnflow.service.EnrollmentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/enrollments")
@RequiredArgsConstructor
public class EnrollmentController {

    private final EnrollmentService enrollmentService;
    private final UserRepository userRepository;

    @PostMapping("/{courseId}")
    public ResponseEntity<?> enroll(
            @PathVariable Long courseId,
            @RequestParam Long userId) {
        try {
            User student = getUser(userId);
            return ResponseEntity.ok(enrollmentService.enroll(courseId, student));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/mine")
    public ResponseEntity<List<EnrollmentDto>> getMyEnrollments(@RequestParam Long userId) {
        User student = getUser(userId);
        return ResponseEntity.ok(enrollmentService.getMyEnrollments(student));
    }

    @GetMapping("/check/{courseId}")
    public ResponseEntity<Map<String, Boolean>> checkEnrollment(
            @PathVariable Long courseId,
            @RequestParam Long userId) {
        User student = getUser(userId);
        boolean enrolled = enrollmentService.isEnrolled(courseId, student);
        return ResponseEntity.ok(Map.of("enrolled", enrolled));
    }

    private User getUser(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }
}
