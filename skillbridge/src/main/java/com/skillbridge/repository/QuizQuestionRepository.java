package com.skillbridge.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.skillbridge.entity.QuizQuestion;

@Repository
public interface QuizQuestionRepository
        extends JpaRepository<QuizQuestion, Long> {

    List<QuizQuestion> findByQuizId(Long quizId);

    List<QuizQuestion> findByQuestionTextContainingIgnoreCase(
            String questionText);

    long countByQuizId(Long quizId);
}