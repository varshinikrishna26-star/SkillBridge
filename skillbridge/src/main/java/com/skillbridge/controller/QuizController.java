package com.skillbridge.controller;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

import com.skillbridge.entity.Quiz;
import com.skillbridge.service.QuizService;

@RestController
@RequestMapping("/api/quizzes")
@CrossOrigin(origins = "http://localhost:5173")
public class QuizController {

    private final QuizService quizService;

    public QuizController(QuizService quizService) {
        this.quizService = quizService;
    }

    // Create quiz
    @PostMapping("/course/{courseId}")
    public ResponseEntity<QuizResponse> createQuiz(
            @PathVariable Long courseId,
            @Valid @RequestBody Quiz quiz) {

        Quiz savedQuiz = quizService.createQuiz(courseId, quiz);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new QuizResponse(savedQuiz));
    }

    // Get all quizzes
    @GetMapping
    public ResponseEntity<List<QuizResponse>> getAllQuizzes() {

        List<QuizResponse> response = quizService.getAllQuizzes()
                .stream()
                .map(QuizResponse::new)
                .collect(Collectors.toList());

        return ResponseEntity.ok(response);
    }

    // Get quiz by ID
    @GetMapping("/{quizId}")
    public ResponseEntity<QuizResponse> getQuizById(
            @PathVariable Long quizId) {

        Quiz quiz = quizService.getQuizById(quizId);

        return ResponseEntity.ok(new QuizResponse(quiz));
    }

    // Get quizzes by course
    @GetMapping("/course/{courseId}")
    public ResponseEntity<List<QuizResponse>> getQuizzesByCourse(
            @PathVariable Long courseId) {

        List<QuizResponse> response =
                quizService.getQuizzesByCourse(courseId)
                .stream()
                .map(QuizResponse::new)
                .collect(Collectors.toList());

        return ResponseEntity.ok(response);
    }

    // Search quizzes
    @GetMapping("/search")
    public ResponseEntity<List<QuizResponse>> searchQuizzes(
            @RequestParam String title) {

        List<QuizResponse> response =
                quizService.searchQuizzes(title)
                .stream()
                .map(QuizResponse::new)
                .collect(Collectors.toList());

        return ResponseEntity.ok(response);
    }

    // Update quiz
    @PutMapping("/{quizId}")
    public ResponseEntity<QuizResponse> updateQuiz(
            @PathVariable Long quizId,
            @Valid @RequestBody Quiz updatedQuiz) {

        Quiz quiz = quizService.updateQuiz(quizId, updatedQuiz);

        return ResponseEntity.ok(new QuizResponse(quiz));
    }

    // Delete quiz
    @DeleteMapping("/{quizId}")
    public ResponseEntity<String> deleteQuiz(
            @PathVariable Long quizId) {

        quizService.deleteQuiz(quizId);

        return ResponseEntity.ok("Quiz deleted successfully!");
    }

    // DTO response
    public static class QuizResponse {

        private Long id;
        private String title;
        private String description;
        private Integer totalMarks;
        private Integer passingMarks;
        private Integer timeLimit;
        private Long courseId;
        private String courseTitle;
        private LocalDateTime createdAt;

        public QuizResponse(Quiz quiz) {
            this.id = quiz.getId();
            this.title = quiz.getTitle();
            this.description = quiz.getDescription();
            this.totalMarks = quiz.getTotalMarks();
            this.passingMarks = quiz.getPassingMarks();
            this.timeLimit = quiz.getTimeLimit();
            this.courseId = quiz.getCourse().getId();
            this.courseTitle = quiz.getCourse().getTitle();
            this.createdAt = quiz.getCreatedAt();
        }

        public Long getId() { return id; }
        public String getTitle() { return title; }
        public String getDescription() { return description; }
        public Integer getTotalMarks() { return totalMarks; }
        public Integer getPassingMarks() { return passingMarks; }
        public Integer getTimeLimit() { return timeLimit; }
        public Long getCourseId() { return courseId; }
        public String getCourseTitle() { return courseTitle; }
        public LocalDateTime getCreatedAt() { return createdAt; }
    }
}