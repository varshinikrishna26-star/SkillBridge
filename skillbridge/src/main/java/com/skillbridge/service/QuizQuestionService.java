package com.skillbridge.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.skillbridge.dto.StudentQuestionResponse;
import com.skillbridge.entity.Quiz;
import com.skillbridge.entity.QuizQuestion;
import com.skillbridge.repository.QuizQuestionRepository;
import com.skillbridge.repository.QuizRepository;

@Service
public class QuizQuestionService {

    private final QuizQuestionRepository questionRepository;
    private final QuizRepository quizRepository;

    public QuizQuestionService(
            QuizQuestionRepository questionRepository,
            QuizRepository quizRepository) {
        this.questionRepository = questionRepository;
        this.quizRepository = quizRepository;
    }

    // Add question to a quiz
    @Transactional
    public QuizQuestion addQuestion(Long quizId, QuizQuestion question) {

        Quiz quiz = quizRepository.findById(quizId)
                .orElseThrow(() -> new RuntimeException("Quiz not found"));

        validateCorrectOption(question.getCorrectOption());

        question.setId(null);
        question.setQuiz(quiz);

        return questionRepository.save(question);
    }

    // Get all questions
    @Transactional(readOnly = true)
    public List<QuizQuestion> getAllQuestions() {
        return questionRepository.findAll();
    }

    // Get questions by quiz (Mentor/Admin)
    @Transactional(readOnly = true)
    public List<QuizQuestion> getQuestionsByQuiz(Long quizId) {

        if (!quizRepository.existsById(quizId)) {
            throw new RuntimeException("Quiz not found");
        }

        return questionRepository.findByQuizId(quizId);
    }

    // Get question by ID
    @Transactional(readOnly = true)
    public QuizQuestion getQuestionById(Long questionId) {
        return questionRepository.findById(questionId)
                .orElseThrow(() -> new RuntimeException("Question not found"));
    }

    // Update question
    @Transactional
    public QuizQuestion updateQuestion(Long questionId, QuizQuestion updatedQuestion) {

        QuizQuestion existingQuestion = getQuestionById(questionId);

        validateCorrectOption(updatedQuestion.getCorrectOption());

        existingQuestion.setQuestionText(updatedQuestion.getQuestionText());
        existingQuestion.setOptionA(updatedQuestion.getOptionA());
        existingQuestion.setOptionB(updatedQuestion.getOptionB());
        existingQuestion.setOptionC(updatedQuestion.getOptionC());
        existingQuestion.setOptionD(updatedQuestion.getOptionD());
        existingQuestion.setCorrectOption(updatedQuestion.getCorrectOption());
        existingQuestion.setMarks(updatedQuestion.getMarks());

        return questionRepository.save(existingQuestion);
    }

    // Delete question
    @Transactional
    public void deleteQuestion(Long questionId) {

        QuizQuestion question = getQuestionById(questionId);
        questionRepository.delete(question);
    }

    // Search questions
    @Transactional(readOnly = true)
    public List<QuizQuestion> searchQuestions(String text) {
        return questionRepository.findByQuestionTextContainingIgnoreCase(text);
    }

    // Get questions for students WITHOUT correct answers
    @Transactional(readOnly = true)
    public List<StudentQuestionResponse> getStudentQuestions(Long quizId) {

        if (!quizRepository.existsById(quizId)) {
            throw new RuntimeException("Quiz not found");
        }

        return questionRepository.findByQuizId(quizId)
                .stream()
                .map(question -> new StudentQuestionResponse(
                        question.getId(),
                        question.getQuestionText(),
                        question.getOptionA(),
                        question.getOptionB(),
                        question.getOptionC(),
                        question.getOptionD(),
                        question.getMarks()
                ))
                .toList();
    }

    // Validate correct option
    private void validateCorrectOption(String correctOption) {

        if (correctOption == null ||
                !List.of("A", "B", "C", "D").contains(correctOption.trim().toUpperCase())) {

            throw new RuntimeException(
                    "Correct option must be A, B, C, or D");
        }
    }
}