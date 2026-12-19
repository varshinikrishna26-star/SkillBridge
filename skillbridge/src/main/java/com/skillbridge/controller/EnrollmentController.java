package com.skillbridge.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import com.skillbridge.entity.Enrollment;
import com.skillbridge.service.EnrollmentService;

@RestController
@RequestMapping("/api/enrollments")
@CrossOrigin(origins = "http://localhost:5173")
public class EnrollmentController {

private final EnrollmentService enrollmentService;

public EnrollmentController(EnrollmentService enrollmentService) {
    this.enrollmentService = enrollmentService;
}

// Student enrolls in a course
@PostMapping("/courses/{courseId}")
public ResponseEntity<Enrollment> enrollStudent(
        @PathVariable Long courseId,
        Authentication authentication) {

    Enrollment enrollment = enrollmentService.enrollStudent(
            authentication.getName(),
            courseId
    );

    return ResponseEntity.status(HttpStatus.CREATED)
            .body(enrollment);
}

// Student views their enrolled courses
@GetMapping("/my-courses")
public ResponseEntity<List<Enrollment>> getMyEnrollments(
        Authentication authentication) {

    List<Enrollment> enrollments =
            enrollmentService.getStudentEnrollments(
                    authentication.getName()
            );

    return ResponseEntity.ok(enrollments);
}

}