package com.skillbridge.dto;

public class QuizPerformanceResponse {

    private long totalAttempts;
    private long passedAttempts;
    private long failedAttempts;
    private double passPercentage;

    public QuizPerformanceResponse(
            long totalAttempts,
            long passedAttempts,
            long failedAttempts,
            double passPercentage) {

        this.totalAttempts = totalAttempts;
        this.passedAttempts = passedAttempts;
        this.failedAttempts = failedAttempts;
        this.passPercentage = passPercentage;
    }

    public long getTotalAttempts() {
        return totalAttempts;
    }

    public long getPassedAttempts() {
        return passedAttempts;
    }

    public long getFailedAttempts() {
        return failedAttempts;
    }

    public double getPassPercentage() {
        return passPercentage;
    }
}