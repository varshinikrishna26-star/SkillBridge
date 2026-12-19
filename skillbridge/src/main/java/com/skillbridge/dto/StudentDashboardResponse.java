package com.skillbridge.dto;

public class StudentDashboardResponse {

    private String studentName;
    private long enrolledCourses;
    private long completedLessons;
    private long totalQuizAttempts;
    private long passedQuizzes;
    private long failedQuizzes;
    private double quizPassPercentage;
    private double courseCompletionPercentage;

    // Default constructor
    public StudentDashboardResponse() {
    }

    // Parameterized constructor
    public StudentDashboardResponse(
            String studentName,
            long enrolledCourses,
            long completedLessons,
            long totalQuizAttempts,
            long passedQuizzes,
            long failedQuizzes,
            double quizPassPercentage,
            double courseCompletionPercentage) {

        this.studentName = studentName;
        this.enrolledCourses = enrolledCourses;
        this.completedLessons = completedLessons;
        this.totalQuizAttempts = totalQuizAttempts;
        this.passedQuizzes = passedQuizzes;
        this.failedQuizzes = failedQuizzes;
        this.quizPassPercentage = quizPassPercentage;
        this.courseCompletionPercentage = courseCompletionPercentage;
    }

    public String getStudentName() {
        return studentName;
    }

    public void setStudentName(String studentName) {
        this.studentName = studentName;
    }

    public long getEnrolledCourses() {
        return enrolledCourses;
    }

    public void setEnrolledCourses(long enrolledCourses) {
        this.enrolledCourses = enrolledCourses;
    }

    public long getCompletedLessons() {
        return completedLessons;
    }

    public void setCompletedLessons(long completedLessons) {
        this.completedLessons = completedLessons;
    }

    public long getTotalQuizAttempts() {
        return totalQuizAttempts;
    }

    public void setTotalQuizAttempts(long totalQuizAttempts) {
        this.totalQuizAttempts = totalQuizAttempts;
    }

    public long getPassedQuizzes() {
        return passedQuizzes;
    }

    public void setPassedQuizzes(long passedQuizzes) {
        this.passedQuizzes = passedQuizzes;
    }

    public long getFailedQuizzes() {
        return failedQuizzes;
    }

    public void setFailedQuizzes(long failedQuizzes) {
        this.failedQuizzes = failedQuizzes;
    }

    public double getQuizPassPercentage() {
        return quizPassPercentage;
    }

    public void setQuizPassPercentage(double quizPassPercentage) {
        this.quizPassPercentage = quizPassPercentage;
    }

    public double getCourseCompletionPercentage() {
        return courseCompletionPercentage;
    }

    public void setCourseCompletionPercentage(double courseCompletionPercentage) {
        this.courseCompletionPercentage = courseCompletionPercentage;
    }
}