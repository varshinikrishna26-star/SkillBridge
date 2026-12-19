package com.skillbridge.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

import com.skillbridge.entity.Course;
import com.skillbridge.service.CourseService;

@RestController
@RequestMapping("/api/courses")
@CrossOrigin(origins = "http://localhost:5173")
public class CourseController {

    private final CourseService courseService;

    public CourseController(CourseService courseService) {
        this.courseService = courseService;
    }

    // MENTOR: Create own course
    @PostMapping
    public ResponseEntity<Course> createCourse(
            @Valid @RequestBody Course course,
            Authentication authentication) {

        String mentorEmail = authentication.getName();

        Course savedCourse =
                courseService.createCourse(course, mentorEmail);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(savedCourse);
    }

    // ADMIN: Create course and assign mentor
    @PostMapping("/admin")
    public ResponseEntity<Course> adminCreateCourse(
            @Valid @RequestBody Course course,
            @RequestParam Long mentorId) {

        Course savedCourse =
                courseService.adminCreateCourse(course, mentorId);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(savedCourse);
    }

    // ADMIN: View all courses
    @GetMapping
    public ResponseEntity<List<Course>> getAllCourses() {

        return ResponseEntity.ok(
                courseService.getAllCourses());
    }

    // MENTOR: View own courses
    @GetMapping("/my-courses")
    public ResponseEntity<List<Course>> getMyCourses(
            Authentication authentication) {

        String mentorEmail = authentication.getName();

        return ResponseEntity.ok(
                courseService.getMyCourses(mentorEmail));
    }

    // ADMIN: Update any course
    @PutMapping("/admin/{id}")
    public ResponseEntity<Course> adminUpdateCourse(
            @PathVariable Long id,
            @Valid @RequestBody Course course,
            @RequestParam(required = false) Long mentorId) {

        return ResponseEntity.ok(
                courseService.adminUpdateCourse(
                        id, course, mentorId));
    }

    // View course by ID
    @GetMapping("/{id}")
    public ResponseEntity<Course> getCourseById(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                courseService.getCourseById(id));
    }

    // Search courses by title
    @GetMapping("/search")
    public ResponseEntity<List<Course>> searchCourses(
            @RequestParam String title) {

        return ResponseEntity.ok(
                courseService.searchCourses(title));
    }

    // Filter courses by category
    @GetMapping("/category/{category}")
    public ResponseEntity<List<Course>> getCoursesByCategory(
            @PathVariable String category) {

        return ResponseEntity.ok(
                courseService.getCoursesByCategory(category));
    }

    // Filter courses by level
    @GetMapping("/level/{level}")
    public ResponseEntity<List<Course>> getCoursesByLevel(
            @PathVariable String level) {

        return ResponseEntity.ok(
                courseService.getCoursesByLevel(level));
    }

    // MENTOR: Update own course
    @PutMapping("/{id}")
    public ResponseEntity<Course> updateCourse(
            @PathVariable Long id,
            @Valid @RequestBody Course course,
            Authentication authentication) {

        String mentorEmail = authentication.getName();

        return ResponseEntity.ok(
                courseService.updateCourse(
                        id, course, mentorEmail));
    }

    // MENTOR: Delete own course
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteCourse(
            @PathVariable Long id,
            Authentication authentication) {

        String mentorEmail = authentication.getName();

        courseService.deleteCourse(id, mentorEmail);

        return ResponseEntity.ok(
                "Course deleted successfully!");
    }
}