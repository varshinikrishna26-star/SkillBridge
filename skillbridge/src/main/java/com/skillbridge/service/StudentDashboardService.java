package com.skillbridge.service;

import org.springframework.stereotype.Service;

import com.skillbridge.dto.StudentDashboardResponse;
import com.skillbridge.entity.User;
import com.skillbridge.repository.UserRepository;
import com.skillbridge.repository.EnrollmentRepository;
import com.skillbridge.repository.LessonRepository;
import com.skillbridge.repository.LessonProgressRepository;
import com.skillbridge.repository.QuizAttemptRepository;

@Service
public class StudentDashboardService {

    private final UserRepository userRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final LessonRepository lessonRepository;
    private final LessonProgressRepository lessonProgressRepository;
    private final QuizAttemptRepository quizAttemptRepository;

    public StudentDashboardService(
            UserRepository userRepository,
            EnrollmentRepository enrollmentRepository,
            LessonRepository lessonRepository,
            LessonProgressRepository lessonProgressRepository,
            QuizAttemptRepository quizAttemptRepository) {

        this.userRepository = userRepository;
        this.enrollmentRepository = enrollmentRepository;
        this.lessonRepository = lessonRepository;
        this.lessonProgressRepository = lessonProgressRepository;
        this.quizAttemptRepository = quizAttemptRepository;
    }

    public StudentDashboardResponse getStudentDashboard(String email) {

        User student = userRepository.findByEmail(email);

        if (student == null) {
            throw new RuntimeException("Student not found");
        }

        Long studentId = student.getId();

        // Count enrolled courses
        var enrollments =
                enrollmentRepository.findByStudentId(studentId);

        long enrolledCourses = enrollments.size();

        // Count completed lessons
        long completedLessons =
                lessonProgressRepository.countByStudentIdAndStatus(
                        studentId, "COMPLETED");

        // Calculate overall course completion
        long totalLessons = 0;
        long completedEnrolledLessons = 0;

        for (var enrollment : enrollments) {

            Long courseId = enrollment.getCourse().getId();

            long courseTotalLessons =
                    lessonRepository.findByCourseId(courseId).size();

            long courseCompletedLessons =
                    lessonProgressRepository
                    .countByStudentIdAndLessonCourseIdAndStatus(
                            studentId, courseId, "COMPLETED");

            totalLessons += courseTotalLessons;
            completedEnrolledLessons += courseCompletedLessons;
        }

        double courseCompletionPercentage = totalLessons == 0
                ? 0.0
                : Math.round(
                        (completedEnrolledLessons * 10000.0) / totalLessons
                  ) / 100.0;

        // Quiz statistics
        long totalQuizAttempts =
                quizAttemptRepository.countByStudentId(studentId);

        long passedQuizzes =
                quizAttemptRepository.countByStudentIdAndPassedTrue(studentId);

        long failedQuizzes =
                quizAttemptRepository.countByStudentIdAndPassedFalse(studentId);

        double passPercentage = totalQuizAttempts == 0
                ? 0.0
                : Math.round(
                        (passedQuizzes * 10000.0) / totalQuizAttempts
                  ) / 100.0;

        return new StudentDashboardResponse(
                student.getFullName(),
                enrolledCourses,
                completedLessons,
                totalQuizAttempts,
                passedQuizzes,
                failedQuizzes,
                passPercentage,
                courseCompletionPercentage
        );
    }
}