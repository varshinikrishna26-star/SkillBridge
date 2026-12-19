package com.skillbridge.controller;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

import com.skillbridge.dto.StudentQuestionResponse;
import com.skillbridge.entity.QuizQuestion;
import com.skillbridge.service.QuizQuestionService;

@RestController
@RequestMapping("/api/quiz-questions")
@CrossOrigin(origins = "http://localhost:5173")
public class QuizQuestionController {

    private final QuizQuestionService questionService;

    public QuizQuestionController(QuizQuestionService questionService) {
        this.questionService = questionService;
    }

    // Add question to quiz (Mentor/Admin)
    @PostMapping("/quiz/{quizId}")
    public ResponseEntity<QuestionResponse> addQuestion(
            @PathVariable Long quizId,
            @Valid @RequestBody QuizQuestion question) {

        QuizQuestion savedQuestion =
                questionService.addQuestion(quizId, question);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new QuestionResponse(savedQuestion, true));
    }

    // Get all questions (Mentor/Admin)
    @GetMapping
    public ResponseEntity<List<QuestionResponse>> getAllQuestions() {

        List<QuestionResponse> response = questionService.getAllQuestions()
                .stream()
                .map(question -> new QuestionResponse(question, true))
                .collect(Collectors.toList());

        return ResponseEntity.ok(response);
    }

    // Get questions by quiz (Mentor/Admin)
    @GetMapping("/quiz/{quizId}")
    public ResponseEntity<List<QuestionResponse>> getQuestionsByQuiz(
            @PathVariable Long quizId) {

        List<QuestionResponse> response =
                questionService.getQuestionsByQuiz(quizId)
                .stream()
                .map(question -> new QuestionResponse(question, true))
                .collect(Collectors.toList());

        return ResponseEntity.ok(response);
    }

    // Get question by ID (Mentor/Admin)
    @GetMapping("/{questionId}")
    public ResponseEntity<QuestionResponse> getQuestionById(
            @PathVariable Long questionId) {

        QuizQuestion question =
                questionService.getQuestionById(questionId);

        return ResponseEntity.ok(new QuestionResponse(question, true));
    }

    // Update question (Mentor/Admin)
    @PutMapping("/{questionId}")
    public ResponseEntity<QuestionResponse> updateQuestion(
            @PathVariable Long questionId,
            @Valid @RequestBody QuizQuestion updatedQuestion) {

        QuizQuestion question =
                questionService.updateQuestion(questionId, updatedQuestion);

        return ResponseEntity.ok(new QuestionResponse(question, true));
    }

    // Delete question (Mentor/Admin)
    @DeleteMapping("/{questionId}")
    public ResponseEntity<String> deleteQuestion(
            @PathVariable Long questionId) {

        questionService.deleteQuestion(questionId);

        return ResponseEntity.ok("Question deleted successfully!");
    }

    // Search questions (Mentor/Admin)
    @GetMapping("/search")
    public ResponseEntity<List<QuestionResponse>> searchQuestions(
            @RequestParam String text) {

        List<QuestionResponse> response =
                questionService.searchQuestions(text)
                .stream()
                .map(question -> new QuestionResponse(question, true))
                .collect(Collectors.toList());

        return ResponseEntity.ok(response);
    }

    // Get quiz questions for students WITHOUT correct answers
    @GetMapping("/student/quiz/{quizId}")
    public ResponseEntity<List<StudentQuestionResponse>> getStudentQuestions(
            @PathVariable Long quizId) {

        List<StudentQuestionResponse> response =
                questionService.getStudentQuestions(quizId);

        return ResponseEntity.ok(response);
    }

    // Mentor/Admin response DTO
    public static class QuestionResponse {

        private Long id;
        private String questionText;
        private String optionA;
        private String optionB;
        private String optionC;
        private String optionD;
        private String correctOption;
        private Integer marks;
        private Long quizId;
        private LocalDateTime createdAt;

        public QuestionResponse(QuizQuestion question, boolean showAnswer) {

            this.id = question.getId();
            this.questionText = question.getQuestionText();
            this.optionA = question.getOptionA();
            this.optionB = question.getOptionB();
            this.optionC = question.getOptionC();
            this.optionD = question.getOptionD();
            this.marks = question.getMarks();
            this.quizId = question.getQuiz().getId();
            this.createdAt = question.getCreatedAt();

            if (showAnswer) {
                this.correctOption = question.getCorrectOption();
            }
        }

        public Long getId() { return id; }
        public String getQuestionText() { return questionText; }
        public String getOptionA() { return optionA; }
        public String getOptionB() { return optionB; }
        public String getOptionC() { return optionC; }
        public String getOptionD() { return optionD; }
        public String getCorrectOption() { return correctOption; }
        public Integer getMarks() { return marks; }
        public Long getQuizId() { return quizId; }
        public LocalDateTime getCreatedAt() { return createdAt; }
    }
}