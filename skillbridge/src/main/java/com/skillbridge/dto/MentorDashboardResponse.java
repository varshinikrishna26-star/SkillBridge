package com.skillbridge.dto;

public class MentorDashboardResponse {

private String mentorName;
private long totalCourses;
private long totalEnrolledStudents;
private long totalLessons;
private long totalQuizzes;

public MentorDashboardResponse() {
}

public MentorDashboardResponse(
        String mentorName,
        long totalCourses,
        long totalEnrolledStudents,
        long totalLessons,
        long totalQuizzes) {

    this.mentorName = mentorName;
    this.totalCourses = totalCourses;
    this.totalEnrolledStudents = totalEnrolledStudents;
    this.totalLessons = totalLessons;
    this.totalQuizzes = totalQuizzes;
}

public String getMentorName() {
    return mentorName;
}

public void setMentorName(String mentorName) {
    this.mentorName = mentorName;
}

public long getTotalCourses() {
    return totalCourses;
}

public void setTotalCourses(long totalCourses) {
    this.totalCourses = totalCourses;
}

public long getTotalEnrolledStudents() {
    return totalEnrolledStudents;
}

public void setTotalEnrolledStudents(long totalEnrolledStudents) {
    this.totalEnrolledStudents = totalEnrolledStudents;
}

public long getTotalLessons() {
    return totalLessons;
}

public void setTotalLessons(long totalLessons) {
    this.totalLessons = totalLessons;
}

public long getTotalQuizzes() {
    return totalQuizzes;
}

public void setTotalQuizzes(long totalQuizzes) {
    this.totalQuizzes = totalQuizzes;
}

}