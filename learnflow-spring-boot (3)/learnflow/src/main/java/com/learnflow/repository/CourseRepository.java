package com.learnflow.repository;

import com.learnflow.model.Course;
import com.learnflow.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface CourseRepository extends JpaRepository<Course, Long> {
    List<Course> findByInstructor(User instructor);
    List<Course> findByStatus(Course.Status status);

    @Query("SELECT c FROM Course c WHERE c.status = 'APPROVED' AND " +
           "(LOWER(c.title) LIKE LOWER(CONCAT('%', :q, '%')) OR " +
           "LOWER(c.description) LIKE LOWER(CONCAT('%', :q, '%')))")
    List<Course> searchApproved(@Param("q") String query);

    @Query("SELECT c FROM Course c WHERE c.status = 'APPROVED' AND " +
           "(:category IS NULL OR c.category = :category)")
    List<Course> findApprovedByCategory(@Param("category") String category);
}
