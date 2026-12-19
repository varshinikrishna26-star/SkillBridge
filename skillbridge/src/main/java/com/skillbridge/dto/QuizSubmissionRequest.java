package com.skillbridge.dto;

import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

public class QuizSubmissionRequest {

    @NotNull(message = "Quiz ID is required")
    private Long quizId;

    @NotEmpty(message = "At least one answer is required")
    @Valid
    private List<StudentAnswerRequest> answers;

    public QuizSubmissionRequest() {
    }

    public Long getQuizId() {
        return quizId;
    }

    public void setQuizId(Long quizId) {
        this.quizId = quizId;
    }

    public List<StudentAnswerRequest> getAnswers() {
        return answers;
    }

    public void setAnswers(List<StudentAnswerRequest> answers) {
        this.answers = answers;
    }
}