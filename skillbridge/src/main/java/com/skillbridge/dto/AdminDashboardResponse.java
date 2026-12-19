package com.skillbridge.dto;

public class AdminDashboardResponse {

private long totalUsers;
private long totalStudents;
private long totalMentors;
private long totalCourses;
private long totalEnrollments;
private long totalQuizzes;

public AdminDashboardResponse() {
}

public AdminDashboardResponse(
        long totalUsers,
        long totalStudents,
        long totalMentors,
        long totalCourses,
        long totalEnrollments,
        long totalQuizzes) {

    this.totalUsers = totalUsers;
    this.totalStudents = totalStudents;
    this.totalMentors = totalMentors;
    this.totalCourses = totalCourses;
    this.totalEnrollments = totalEnrollments;
    this.totalQuizzes = totalQuizzes;
}

public long getTotalUsers() {
    return totalUsers;
}

public void setTotalUsers(long totalUsers) {
    this.totalUsers = totalUsers;
}

public long getTotalStudents() {
    return totalStudents;
}

public void setTotalStudents(long totalStudents) {
    this.totalStudents = totalStudents;
}

public long getTotalMentors() {
    return totalMentors;
}

public void setTotalMentors(long totalMentors) {
    this.totalMentors = totalMentors;
}

public long getTotalCourses() {
    return totalCourses;
}

public void setTotalCourses(long totalCourses) {
    this.totalCourses = totalCourses;
}

public long getTotalEnrollments() {
    return totalEnrollments;
}

public void setTotalEnrollments(long totalEnrollments) {
    this.totalEnrollments = totalEnrollments;
}

public long getTotalQuizzes() {
    return totalQuizzes;
}

public void setTotalQuizzes(long totalQuizzes) {
    this.totalQuizzes = totalQuizzes;
}

}