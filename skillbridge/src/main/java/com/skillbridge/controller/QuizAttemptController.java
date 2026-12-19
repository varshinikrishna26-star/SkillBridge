package com.skillbridge.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import com.skillbridge.dto.QuizSubmissionRequest;
import com.skillbridge.dto.QuizAttemptResponse;
import com.skillbridge.dto.QuizPerformanceResponse;
import com.skillbridge.service.QuizAttemptService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/quiz-attempts")
@CrossOrigin(origins = "http://localhost:5173")
public class QuizAttemptController {

    private final QuizAttemptService attemptService;

    public QuizAttemptController(QuizAttemptService attemptService) {
        this.attemptService = attemptService;
    }

    // ==========================================
    // METHOD 1: SUBMIT QUIZ AND GET RESULT
    // ==========================================

    @PostMapping("/submit")
    public ResponseEntity<QuizAttemptResponse> submitQuiz(
            @Valid @RequestBody QuizSubmissionRequest request,
            Authentication authentication) {

        String email = authentication.getName();

        QuizAttemptResponse response =
                attemptService.submitQuiz(request, email);

        return ResponseEntity.ok(response);
    }

    // ==========================================
    // METHOD 2: GET STUDENT QUIZ ATTEMPT HISTORY
    // ==========================================

    @GetMapping("/my-attempts")
    public ResponseEntity<List<QuizAttemptResponse>> getMyAttempts(
            Authentication authentication) {

        String email = authentication.getName();

        List<QuizAttemptResponse> attempts =
                attemptService.getMyAttempts(email);

        return ResponseEntity.ok(attempts);
    }

    // ==========================================
    // METHOD 3: GET INDIVIDUAL QUIZ ATTEMPT DETAILS
    // ==========================================

    @GetMapping("/{attemptId}")
    public ResponseEntity<QuizAttemptResponse> getAttemptDetails(
            @PathVariable Long attemptId,
            Authentication authentication) {

        return ResponseEntity.ok(
                attemptService.getAttemptDetails(
                        attemptId,
                        authentication.getName()
                )
        );
    }

    // ==========================================
    // METHOD 4: GET QUIZ PERFORMANCE STATISTICS
    // ==========================================

    @GetMapping("/performance")
    public ResponseEntity<QuizPerformanceResponse> getQuizPerformance(
            Authentication authentication) {

        QuizPerformanceResponse response =
                attemptService.getQuizPerformance(
                        authentication.getName()
                );

        return ResponseEntity.ok(response);
    }
}