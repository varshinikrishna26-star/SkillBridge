package com.skillbridge.controller;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import com.skillbridge.dto.LessonResponse;
import com.skillbridge.entity.LessonProgress;
import com.skillbridge.service.LessonProgressService;

@RestController
@RequestMapping("/api/progress")
@CrossOrigin(origins = "http://localhost:5173")
public class LessonProgressController {

    private final LessonProgressService progressService;

    public LessonProgressController(
            LessonProgressService progressService) {
        this.progressService = progressService;
    }

    // START LESSON
    @PostMapping("/start/{lessonId}")
    public ResponseEntity<String> startLesson(
            @PathVariable Long lessonId,
            Authentication authentication) {

        progressService.startLesson(
                authentication.getName(), lessonId);

        return ResponseEntity.ok("Lesson started successfully!");
    }

    // COMPLETE LESSON
    @PutMapping("/complete/{lessonId}")
    public ResponseEntity<String> completeLesson(
            @PathVariable Long lessonId,
            Authentication authentication) {

        progressService.completeLesson(
                authentication.getName(), lessonId);

        return ResponseEntity.ok("Lesson completed successfully!");
    }

    // GET STUDENT PROGRESS
    @GetMapping("/my-progress")
    public ResponseEntity<List<LessonProgressResponse>> getMyProgress(
            Authentication authentication) {

        List<LessonProgress> progressList =
                progressService.getStudentProgress(
                        authentication.getName());

        List<LessonProgressResponse> response = progressList.stream()
                .map(LessonProgressResponse::new)
                .collect(Collectors.toList());

        return ResponseEntity.ok(response);
    }

    // RESPONSE DTO
    public static class LessonProgressResponse {

        private Long id;
        private Long lessonId;
        private String lessonTitle;
        private String status;
        private java.time.LocalDateTime startedAt;
        private java.time.LocalDateTime completedAt;

        public LessonProgressResponse(LessonProgress progress) {
            this.id = progress.getId();
            this.lessonId = progress.getLesson().getId();
            this.lessonTitle = progress.getLesson().getTitle();
            this.status = progress.getStatus();
            this.startedAt = progress.getStartedAt();
            this.completedAt = progress.getCompletedAt();
        }

        public Long getId() {
            return id;
        }

        public Long getLessonId() {
            return lessonId;
        }

        public String getLessonTitle() {
            return lessonTitle;
        }

        public String getStatus() {
            return status;
        }

        public java.time.LocalDateTime getStartedAt() {
            return startedAt;
        }

        public java.time.LocalDateTime getCompletedAt() {
            return completedAt;
        }
    }
}