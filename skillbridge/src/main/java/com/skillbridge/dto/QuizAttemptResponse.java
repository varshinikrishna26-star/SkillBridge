package com.skillbridge.dto;

import java.time.LocalDateTime;

public class QuizAttemptResponse {

    private Long attemptId;
    private Long quizId;
    private String quizTitle;
    private Integer score;
    private Integer totalMarks;
    private Boolean passed;
    private LocalDateTime attemptedAt;

    public QuizAttemptResponse() {
    }

    public QuizAttemptResponse(Long attemptId, Long quizId,
            String quizTitle, Integer score, Integer totalMarks,
            Boolean passed, LocalDateTime attemptedAt) {
        this.attemptId = attemptId;
        this.quizId = quizId;
        this.quizTitle = quizTitle;
        this.score = score;
        this.totalMarks = totalMarks;
        this.passed = passed;
        this.attemptedAt = attemptedAt;
    }

    public Long getAttemptId() {
        return attemptId;
    }

    public Long getQuizId() {
        return quizId;
    }

    public String getQuizTitle() {
        return quizTitle;
    }

    public Integer getScore() {
        return score;
    }

    public Integer getTotalMarks() {
        return totalMarks;
    }

    public Boolean getPassed() {
        return passed;
    }

    public LocalDateTime getAttemptedAt() {
        return attemptedAt;
    }
}