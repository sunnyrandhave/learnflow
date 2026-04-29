package com.learnflow.dto;

import com.learnflow.model.Enrollment;
import lombok.Data;

import java.time.LocalDate;

@Data
public class EnrollmentDto {
    private Long id;
    private Long courseId;
    private String courseTitle;
    private String category;
    private String duration;
    private String instructorName;
    private String status;
    private LocalDate enrollmentDate;

    public EnrollmentDto(Enrollment e) {
        this.id = e.getId();
        this.courseId = e.getCourse().getId();
        this.courseTitle = e.getCourse().getTitle();
        this.category = e.getCourse().getCategory();
        this.duration = e.getCourse().getDuration();
        this.instructorName = e.getCourse().getInstructor() != null
            ? e.getCourse().getInstructor().getName() : "";
        this.status = e.getCourse().getStatus().name();
        this.enrollmentDate = e.getEnrollmentDate();
    }
}
