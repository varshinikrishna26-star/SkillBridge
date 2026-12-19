package com.skillbridge.dto;

import java.time.LocalDateTime;

import com.skillbridge.entity.Lesson;

public class LessonResponse {

    private Long id;
    private String title;
    private String content;
    private String duration;
    private Integer lessonOrder;
    private Long courseId;
    private String courseTitle;
    private LocalDateTime createdAt;

    public LessonResponse(Lesson lesson) {

        this.id = lesson.getId();
        this.title = lesson.getTitle();
        this.content = lesson.getContent();
        this.duration = lesson.getDuration();
        this.lessonOrder = lesson.getLessonOrder();

        this.courseId = lesson.getCourse().getId();
        this.courseTitle = lesson.getCourse().getTitle();

        this.createdAt = lesson.getCreatedAt();
    }

    public Long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getContent() {
        return content;
    }

    public String getDuration() {
        return duration;
    }

    public Integer getLessonOrder() {
        return lessonOrder;
    }

    public Long getCourseId() {
        return courseId;
    }

    public String getCourseTitle() {
        return courseTitle;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}