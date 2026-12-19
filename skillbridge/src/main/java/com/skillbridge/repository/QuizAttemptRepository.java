package com.skillbridge.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.skillbridge.entity.QuizAttempt;

@Repository
public interface QuizAttemptRepository
        extends JpaRepository<QuizAttempt, Long> {

    // Get all attempts by a student
    List<QuizAttempt> findByStudentId(Long studentId);

    // Get all attempts for a quiz
    List<QuizAttempt> findByQuizId(Long quizId);

    // Get attempts by student and quiz
    List<QuizAttempt> findByStudentIdAndQuizId(
            Long studentId, Long quizId);

    // Get a particular attempt belonging to a student
    Optional<QuizAttempt> findByIdAndStudentId(
            Long attemptId, Long studentId);

    // Count total attempts by a student
    long countByStudentId(Long studentId);

    // Count passed attempts by a student
    long countByStudentIdAndPassedTrue(Long studentId);

    // Count failed attempts by a student
    long countByStudentIdAndPassedFalse(Long studentId);
}