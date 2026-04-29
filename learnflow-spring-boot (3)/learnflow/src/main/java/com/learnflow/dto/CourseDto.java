package com.learnflow.dto;

import com.learnflow.model.Course;
import com.learnflow.model.CourseContent;
import lombok.Data;
import jakarta.validation.constraints.NotBlank;

import java.util.List;
import java.util.stream.Collectors;

public class CourseDto {

    @Data
    public static class CreateRequest {
        @NotBlank private String title;
        private String description;
        private String duration;
        private String category;
    }

    @Data
    public static class UpdateRequest {
        private String title;
        private String description;
        private String duration;
        private String category;
    }

    @Data
    public static class ContentRequest {
        @NotBlank private String title;
        private String type; // VIDEO or DOCUMENT
        @NotBlank private String url;
    }

    @Data
    public static class CourseResponse {
        private Long id;
        private String title;
        private String description;
        private String duration;
        private String category;
        private String status;
        private String instructorName;
        private Long instructorId;
        private int enrollmentCount;
        private List<ContentResponse> contents;

        public CourseResponse(Course c) {
            this.id = c.getId();
            this.title = c.getTitle();
            this.description = c.getDescription();
            this.duration = c.getDuration();
            this.category = c.getCategory();
            this.status = c.getStatus().name();
            this.instructorName = c.getInstructor() != null ? c.getInstructor().getName() : "";
            this.instructorId = c.getInstructor() != null ? c.getInstructor().getId() : null;
            this.enrollmentCount = c.getEnrollments() != null ? c.getEnrollments().size() : 0;
            this.contents = c.getContents() != null
                ? c.getContents().stream().map(ContentResponse::new).collect(Collectors.toList())
                : List.of();
        }
    }

    @Data
    public static class ContentResponse {
        private Long id;
        private String title;
        private String type;
        private String url;

        public ContentResponse(CourseContent cc) {
            this.id = cc.getId();
            this.title = cc.getTitle();
            this.type = cc.getType().name();
            this.url = cc.getUrl();
        }
    }
}
