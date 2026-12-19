package com.skillbridge.dto;

import java.time.LocalDateTime;

public class ReviewResponse {

    private Long id;
    private String studentName;
    private Long courseId;
    private int rating;
    private String comment;
    private LocalDateTime createdAt;

    public ReviewResponse(Long id, String studentName, Long courseId,
                           int rating, String comment, LocalDateTime createdAt) {
        this.id = id;
        this.studentName = studentName;
        this.courseId = courseId;
        this.rating = rating;
        this.comment = comment;
        this.createdAt = createdAt;
    }

    public Long getId() {
        return id;
    }

    public String getStudentName() {
        return studentName;
    }

    public Long getCourseId() {
        return courseId;
    }

    public int getRating() {
        return rating;
    }

    public String getComment() {
        return comment;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}