package com.learnflow.repository;

import com.learnflow.model.CourseContent;
import com.learnflow.model.Course;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface CourseContentRepository extends JpaRepository<CourseContent, Long> {
    List<CourseContent> findByCourse(Course course);
}
