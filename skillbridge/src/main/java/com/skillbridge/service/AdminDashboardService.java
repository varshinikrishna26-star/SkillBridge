package com.skillbridge.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.skillbridge.dto.AdminDashboardResponse;
import com.skillbridge.entity.User;
import com.skillbridge.enums.UserRole;
import com.skillbridge.repository.CourseRepository;
import com.skillbridge.repository.EnrollmentRepository;
import com.skillbridge.repository.QuizRepository;
import com.skillbridge.repository.UserRepository;

@Service
public class AdminDashboardService {

private final UserRepository userRepository;
private final CourseRepository courseRepository;
private final EnrollmentRepository enrollmentRepository;
private final QuizRepository quizRepository;

public AdminDashboardService(
        UserRepository userRepository,
        CourseRepository courseRepository,
        EnrollmentRepository enrollmentRepository,
        QuizRepository quizRepository) {

    this.userRepository = userRepository;
    this.courseRepository = courseRepository;
    this.enrollmentRepository = enrollmentRepository;
    this.quizRepository = quizRepository;
}

public AdminDashboardResponse getAdminDashboard() {

    List<User> users = userRepository.findAll();

    long totalUsers = users.size();
    long totalStudents = 0;
    long totalMentors = 0;

    for (User user : users) {

        if (user.getRole() == UserRole.STUDENT) {
            totalStudents++;
        }

        if (user.getRole() == UserRole.MENTOR) {
            totalMentors++;
        }
    }

    long totalCourses = courseRepository.count();
    long totalEnrollments = enrollmentRepository.count();
    long totalQuizzes = quizRepository.count();

    return new AdminDashboardResponse(
            totalUsers,
            totalStudents,
            totalMentors,
            totalCourses,
            totalEnrollments,
            totalQuizzes
    );
}

}