package com.skillbridge.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.skillbridge.entity.Course;
import com.skillbridge.entity.Enrollment;
import com.skillbridge.entity.User;
import com.skillbridge.enums.UserRole;
import com.skillbridge.repository.CourseRepository;
import com.skillbridge.repository.EnrollmentRepository;
import com.skillbridge.repository.UserRepository;

@Service
public class EnrollmentService {

private final EnrollmentRepository enrollmentRepository;
private final UserRepository userRepository;
private final CourseRepository courseRepository;

public EnrollmentService(
        EnrollmentRepository enrollmentRepository,
        UserRepository userRepository,
        CourseRepository courseRepository) {

    this.enrollmentRepository = enrollmentRepository;
    this.userRepository = userRepository;
    this.courseRepository = courseRepository;
}

// Student enrollment using authenticated email
public Enrollment enrollStudent(String email, Long courseId) {

    User student = userRepository.findByEmail(email);

    if (student == null) {
        throw new RuntimeException("Student not found");
    }

    if (student.getRole() != UserRole.STUDENT) {
        throw new RuntimeException("Only students can enroll in courses");
    }

    Course course = courseRepository.findById(courseId)
            .orElseThrow(() ->
                new RuntimeException("Course not found"));

    if (enrollmentRepository.existsByStudentAndCourse(student, course)) {
        throw new RuntimeException("Already enrolled in this course");
    }

    Enrollment enrollment = new Enrollment();
    enrollment.setStudent(student);
    enrollment.setCourse(course);
    enrollment.setStatus("ENROLLED");

    return enrollmentRepository.save(enrollment);
}

// Get courses enrolled by the authenticated student
@Transactional(readOnly = true)
public List<Enrollment> getStudentEnrollments(String email) {

    User student = userRepository.findByEmail(email);

    if (student == null || student.getRole() != UserRole.STUDENT) {
        throw new RuntimeException("Student not found or unauthorized");
    }

    return enrollmentRepository.findByStudent(student);
}

// Get students enrolled in a particular course
@Transactional(readOnly = true)
public List<Enrollment> getCourseEnrollments(Long courseId) {

    Course course = courseRepository.findById(courseId)
            .orElseThrow(() ->
                new RuntimeException("Course not found"));

    return enrollmentRepository.findByCourse(course);
}

}