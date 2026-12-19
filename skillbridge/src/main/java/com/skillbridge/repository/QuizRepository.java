package com.skillbridge.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.skillbridge.entity.Quiz;
import com.skillbridge.entity.Course;

@Repository
public interface QuizRepository extends JpaRepository<Quiz, Long> {

    // Find all quizzes belonging to a course
    List<Quiz> findByCourse(Course course);

    // Find quizzes using course ID
    List<Quiz> findByCourseId(Long courseId);

    // Search quizzes by title
    List<Quiz> findByTitleContainingIgnoreCase(String title);

}