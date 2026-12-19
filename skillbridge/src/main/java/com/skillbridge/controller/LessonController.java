package com.skillbridge.controller;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

import com.skillbridge.dto.LessonResponse;
import com.skillbridge.entity.Lesson;
import com.skillbridge.service.LessonService;

@RestController
@RequestMapping("/api/lessons")
@CrossOrigin(origins = "http://localhost:5173")
public class LessonController {

    private final LessonService lessonService;

    public LessonController(LessonService lessonService) {
        this.lessonService = lessonService;
    }

    // CREATE LESSON
    @PostMapping("/course/{courseId}")
    public ResponseEntity<LessonResponse> createLesson(
            @PathVariable Long courseId,
            @Valid @RequestBody Lesson lesson) {

        Lesson savedLesson =
                lessonService.createLesson(courseId, lesson);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new LessonResponse(savedLesson));
    }

    // GET ALL LESSONS
    @GetMapping
    public ResponseEntity<List<LessonResponse>> getAllLessons() {

        List<LessonResponse> response =
                lessonService.getAllLessons()
                .stream()
                .map(LessonResponse::new)
                .collect(Collectors.toList());

        return ResponseEntity.ok(response);
    }

    // GET LESSONS BY COURSE
    @GetMapping("/course/{courseId}")
    public ResponseEntity<List<LessonResponse>> getLessonsByCourse(
            @PathVariable Long courseId) {

        List<LessonResponse> response =
                lessonService.getLessonsByCourse(courseId)
                .stream()
                .map(LessonResponse::new)
                .collect(Collectors.toList());

        return ResponseEntity.ok(response);
    }

    // GET LESSON BY ID
    @GetMapping("/{lessonId}")
    public ResponseEntity<LessonResponse> getLessonById(
            @PathVariable Long lessonId) {

        Lesson lesson = lessonService.getLessonById(lessonId);

        return ResponseEntity.ok(new LessonResponse(lesson));
    }

    // UPDATE LESSON
    @PutMapping("/{lessonId}")
    public ResponseEntity<LessonResponse> updateLesson(
            @PathVariable Long lessonId,
            @Valid @RequestBody Lesson lesson) {

        Lesson updatedLesson =
                lessonService.updateLesson(lessonId, lesson);

        return ResponseEntity.ok(new LessonResponse(updatedLesson));
    }

    // DELETE LESSON
    @DeleteMapping("/{lessonId}")
    public ResponseEntity<String> deleteLesson(
            @PathVariable Long lessonId) {

        lessonService.deleteLesson(lessonId);

        return ResponseEntity.ok("Lesson deleted successfully!");
    }

    // SEARCH LESSONS
    @GetMapping("/search")
    public ResponseEntity<List<LessonResponse>> searchLessons(
            @RequestParam String title) {

        List<LessonResponse> response =
                lessonService.searchLessons(title)
                .stream()
                .map(LessonResponse::new)
                .collect(Collectors.toList());

        return ResponseEntity.ok(response);
    }
}