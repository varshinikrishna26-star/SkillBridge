package com.skillbridge.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.skillbridge.entity.Course;
import com.skillbridge.entity.Quiz;
import com.skillbridge.repository.CourseRepository;
import com.skillbridge.repository.QuizRepository;

@Service
public class QuizService {

    private final QuizRepository quizRepository;
    private final CourseRepository courseRepository;

    public QuizService(
            QuizRepository quizRepository,
            CourseRepository courseRepository) {

        this.quizRepository = quizRepository;
        this.courseRepository = courseRepository;
    }

    // Create a new quiz
    @Transactional
    public Quiz createQuiz(Long courseId, Quiz quiz) {

        Course course = courseRepository.findById(courseId)
                .orElseThrow(() ->
                    new RuntimeException("Course not found"));

        if (quiz.getPassingMarks() > quiz.getTotalMarks()) {
            throw new RuntimeException(
                    "Passing marks cannot exceed total marks");
        }

        quiz.setId(null);
        quiz.setCourse(course);

        return quizRepository.save(quiz);
    }

    // Get all quizzes
    @Transactional(readOnly = true)
    public List<Quiz> getAllQuizzes() {
        return quizRepository.findAll();
    }

    // Get quiz by ID
    @Transactional(readOnly = true)
    public Quiz getQuizById(Long quizId) {

        return quizRepository.findById(quizId)
                .orElseThrow(() ->
                    new RuntimeException("Quiz not found"));
    }

    // Get quizzes by course
    @Transactional(readOnly = true)
    public List<Quiz> getQuizzesByCourse(Long courseId) {

        if (!courseRepository.existsById(courseId)) {
            throw new RuntimeException("Course not found");
        }

        return quizRepository.findByCourseId(courseId);
    }

    // Search quizzes by title
    @Transactional(readOnly = true)
    public List<Quiz> searchQuizzes(String title) {
        return quizRepository.findByTitleContainingIgnoreCase(title);
    }

    // Update quiz
    @Transactional
    public Quiz updateQuiz(Long quizId, Quiz updatedQuiz) {

        Quiz existingQuiz = getQuizById(quizId);

        if (updatedQuiz.getPassingMarks() > updatedQuiz.getTotalMarks()) {
            throw new RuntimeException(
                    "Passing marks cannot exceed total marks");
        }

        existingQuiz.setTitle(updatedQuiz.getTitle());
        existingQuiz.setDescription(updatedQuiz.getDescription());
        existingQuiz.setTotalMarks(updatedQuiz.getTotalMarks());
        existingQuiz.setPassingMarks(updatedQuiz.getPassingMarks());
        existingQuiz.setTimeLimit(updatedQuiz.getTimeLimit());

        return quizRepository.save(existingQuiz);
    }

    // Delete quiz
    @Transactional
    public void deleteQuiz(Long quizId) {

        Quiz quiz = getQuizById(quizId);
        quizRepository.delete(quiz);
    }
}