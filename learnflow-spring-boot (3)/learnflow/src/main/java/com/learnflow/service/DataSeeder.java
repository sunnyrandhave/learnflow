package com.learnflow.service;

import com.learnflow.model.*;
import com.learnflow.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final CourseRepository courseRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final CourseContentRepository contentRepository;

    @Override
    public void run(String... args) {
        if (userRepository.count() > 0) return;

        User admin = createUser("Admin", "admin@learnflow.com", "admin123", User.Role.ADMIN);
        User alice = createUser("Alice Instructor", "alice@learnflow.com", "alice123", User.Role.INSTRUCTOR);
        User bob   = createUser("Bob Instructor",   "bob@learnflow.com",   "bob123",   User.Role.INSTRUCTOR);
        User sam   = createUser("Sam Student",       "sam@learnflow.com",   "sam123",   User.Role.STUDENT);
        User jess  = createUser("Jess Student",      "jess@learnflow.com",  "jess123",  User.Role.STUDENT);

        Course c1 = createCourse("Python for Beginners",
            "Learn Python from scratch with hands-on exercises and real-world projects covering variables, functions, and OOP.",
            "8 weeks", "Programming", alice, Course.Status.APPROVED);
        Course c2 = createCourse("Data Science Fundamentals",
            "Master data analysis, visualization, and ML basics using Python, Pandas, NumPy and Scikit-learn.",
            "10 weeks", "Data Science", alice, Course.Status.APPROVED);
        Course c3 = createCourse("Web Development with React",
            "Build modern, responsive web apps using React, Hooks, Context API and ecosystem tools.",
            "6 weeks", "Web Dev", bob, Course.Status.APPROVED);
        Course c4 = createCourse("Advanced SQL & Databases",
            "Deep dive into complex queries, optimization, indexing and relational database design.",
            "4 weeks", "Databases", bob, Course.Status.PENDING);
        Course c5 = createCourse("UI/UX Design Essentials",
            "Fundamentals of UI/UX design covering Figma, wireframing, prototyping and design systems.",
            "5 weeks", "Design", alice, Course.Status.APPROVED);

        addContent(c1, "Introduction to Python",  CourseContent.ContentType.VIDEO,    "https://example.com/videos/python-intro");
        addContent(c1, "Python Cheatsheet PDF",   CourseContent.ContentType.DOCUMENT, "https://example.com/docs/python-cheatsheet");
        addContent(c1, "OOP in Python",           CourseContent.ContentType.VIDEO,    "https://example.com/videos/python-oop");
        addContent(c2, "Pandas Deep Dive",        CourseContent.ContentType.VIDEO,    "https://example.com/videos/pandas");
        addContent(c2, "Data Viz with Matplotlib",CourseContent.ContentType.VIDEO,    "https://example.com/videos/matplotlib");
        addContent(c2, "Dataset Reference Guide", CourseContent.ContentType.DOCUMENT, "https://example.com/docs/datasets");
        addContent(c3, "React Hooks Explained",   CourseContent.ContentType.VIDEO,    "https://example.com/videos/react-hooks");
        addContent(c3, "Component Patterns Guide",CourseContent.ContentType.DOCUMENT, "https://example.com/docs/react-patterns");
        addContent(c5, "Figma Crash Course",      CourseContent.ContentType.VIDEO,    "https://example.com/videos/figma");
        addContent(c5, "Design System Templates", CourseContent.ContentType.DOCUMENT, "https://example.com/docs/design-system");

        enroll(sam,  c1); enroll(sam,  c3);
        enroll(jess, c1); enroll(jess, c2); enroll(jess, c5);

        log.info("=================================================");
        log.info(" LearnFlow demo data loaded successfully");
        log.info(" Admin:      admin@learnflow.com / admin123");
        log.info(" Instructor: alice@learnflow.com / alice123");
        log.info(" Instructor: bob@learnflow.com   / bob123");
        log.info(" Student:    sam@learnflow.com   / sam123");
        log.info(" Student:    jess@learnflow.com  / jess123");
        log.info(" Open: http://localhost:8080");
        log.info("=================================================");
    }

    private User createUser(String name, String email, String pw, User.Role role) {
        User u = new User();
        u.setName(name); u.setEmail(email); u.setPassword(pw); u.setRole(role);
        return userRepository.save(u);
    }

    private Course createCourse(String title, String desc, String duration,
                                 String category, User instructor, Course.Status status) {
        Course c = new Course();
        c.setTitle(title); c.setDescription(desc); c.setDuration(duration);
        c.setCategory(category); c.setInstructor(instructor); c.setStatus(status);
        return courseRepository.save(c);
    }

    private void addContent(Course course, String title, CourseContent.ContentType type, String url) {
        CourseContent cc = new CourseContent();
        cc.setTitle(title); cc.setType(type); cc.setUrl(url); cc.setCourse(course);
        contentRepository.save(cc);
    }

    private void enroll(User student, Course course) {
        Enrollment e = new Enrollment();
        e.setStudent(student); e.setCourse(course); e.setEnrollmentDate(LocalDate.now());
        enrollmentRepository.save(e);
    }
}
