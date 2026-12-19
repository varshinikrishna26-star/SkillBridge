package com.skillbridge.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.skillbridge.entity.CourseReview;
import com.skillbridge.entity.Course;
import com.skillbridge.entity.User;

@Repository
public interface CourseReviewRepository
        extends JpaRepository<CourseReview, Long> {

    // Get all reviews for a course
    List<CourseReview> findByCourse(Course course);

    // Get reviews submitted by a student
    List<CourseReview> findByStudent(User student);

    // Find a student's review for a particular course
    Optional<CourseReview> findByStudentAndCourse(
            User student, Course course);

    // Check whether a student has already reviewed a course
    boolean existsByStudentAndCourse(
            User student, Course course);

    // Get reviews using course ID
    List<CourseReview> findByCourseId(Long courseId);
}