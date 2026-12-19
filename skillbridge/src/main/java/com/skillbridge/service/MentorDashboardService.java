package com.skillbridge.service;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.springframework.stereotype.Service;

import com.skillbridge.dto.MentorDashboardResponse;
import com.skillbridge.entity.Course;
import com.skillbridge.entity.Enrollment;
import com.skillbridge.entity.Lesson;
import com.skillbridge.entity.Quiz;
import com.skillbridge.entity.User;
import com.skillbridge.repository.CourseRepository;
import com.skillbridge.repository.EnrollmentRepository;
import com.skillbridge.repository.LessonRepository;
import com.skillbridge.repository.QuizRepository;
import com.skillbridge.repository.UserRepository;

@Service
public class MentorDashboardService {

private final UserRepository userRepository;
private final CourseRepository courseRepository;
private final EnrollmentRepository enrollmentRepository;
private final LessonRepository lessonRepository;
private final QuizRepository quizRepository;

public MentorDashboardService(
        UserRepository userRepository,
        CourseRepository courseRepository,
        EnrollmentRepository enrollmentRepository,
        LessonRepository lessonRepository,
        QuizRepository quizRepository) {

    this.userRepository = userRepository;
    this.courseRepository = courseRepository;
    this.enrollmentRepository = enrollmentRepository;
    this.lessonRepository = lessonRepository;
    this.quizRepository = quizRepository;
}

public MentorDashboardResponse getMentorDashboard(String email) {

    User mentor = userRepository.findByEmail(email);

    if (mentor == null) {
        throw new RuntimeException("Mentor not found");
    }

    List<Course> courses =
            courseRepository.findByMentorId(mentor.getId());

    long totalCourses = courses.size();

    Set<Long> studentIds = new HashSet<>();
    long totalLessons = 0;
    long totalQuizzes = 0;

    for (Course course : courses) {

        List<Enrollment> enrollments =
                enrollmentRepository.findByCourseId(course.getId());

        for (Enrollment enrollment : enrollments) {
            studentIds.add(enrollment.getStudent().getId());
        }

        List<Lesson> lessons =
                lessonRepository.findByCourseId(course.getId());

        totalLessons += lessons.size();

        List<Quiz> quizzes =
                quizRepository.findByCourseId(course.getId());

        totalQuizzes += quizzes.size();
    }

    return new MentorDashboardResponse(
            mentor.getFullName(),
            totalCourses,
            studentIds.size(),
            totalLessons,
            totalQuizzes
    );
}

}