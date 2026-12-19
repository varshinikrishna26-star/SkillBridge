package com.skillbridge.controller;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

import com.skillbridge.entity.CourseReview;
import com.skillbridge.service.CourseReviewService;

@RestController
@RequestMapping("/api/reviews")
@CrossOrigin(origins = "http://localhost:5173")
public class CourseReviewController {

    private final CourseReviewService reviewService;

    public CourseReviewController(CourseReviewService reviewService) {
        this.reviewService = reviewService;
    }

    // SUBMIT REVIEW
    @PostMapping("/course/{courseId}")
    public ResponseEntity<ReviewResponse> addReview(
            @PathVariable Long courseId,
            @Valid @RequestBody CourseReview review,
            Authentication authentication) {

        CourseReview savedReview = reviewService.addReview(
                authentication.getName(), courseId, review);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new ReviewResponse(savedReview));
    }

    // UPDATE REVIEW
    @PutMapping("/{reviewId}")
    public ResponseEntity<ReviewResponse> updateReview(
            @PathVariable Long reviewId,
            @Valid @RequestBody CourseReview review,
            Authentication authentication) {

        CourseReview updatedReview = reviewService.updateReview(
                authentication.getName(), reviewId, review);

        return ResponseEntity.ok(new ReviewResponse(updatedReview));
    }

    // GET REVIEWS BY COURSE
    @GetMapping("/course/{courseId}")
    public ResponseEntity<List<ReviewResponse>> getReviewsByCourse(
            @PathVariable Long courseId) {

        List<ReviewResponse> response =
                reviewService.getReviewsByCourse(courseId)
                .stream()
                .map(ReviewResponse::new)
                .collect(Collectors.toList());

        return ResponseEntity.ok(response);
    }

    // GET MY REVIEWS
    @GetMapping("/my-reviews")
    public ResponseEntity<List<ReviewResponse>> getMyReviews(
            Authentication authentication) {

        List<ReviewResponse> response =
                reviewService.getMyReviews(authentication.getName())
                .stream()
                .map(ReviewResponse::new)
                .collect(Collectors.toList());

        return ResponseEntity.ok(response);
    }

    // GET AVERAGE RATING
    @GetMapping("/course/{courseId}/average")
    public ResponseEntity<Double> getAverageRating(
            @PathVariable Long courseId) {

        return ResponseEntity.ok(
                reviewService.getAverageRating(courseId));
    }

    // DELETE REVIEW
    @DeleteMapping("/{reviewId}")
    public ResponseEntity<String> deleteReview(
            @PathVariable Long reviewId,
            Authentication authentication) {

        reviewService.deleteReview(
                authentication.getName(), reviewId);

        return ResponseEntity.ok("Review deleted successfully!");
    }

    // REVIEW RESPONSE DTO
    public static class ReviewResponse {

        private Long id;
        private Long courseId;
        private String courseTitle;
        private String studentName;
        private Integer rating;
        private String comment;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;

        public ReviewResponse(CourseReview review) {
            this.id = review.getId();
            this.courseId = review.getCourse().getId();
            this.courseTitle = review.getCourse().getTitle();
            this.studentName = review.getStudent().getFullName();
            this.rating = review.getRating();
            this.comment = review.getComment();
            this.createdAt = review.getCreatedAt();
            this.updatedAt = review.getUpdatedAt();
        }

        public Long getId() {
            return id;
        }

        public Long getCourseId() {
            return courseId;
        }

        public String getCourseTitle() {
            return courseTitle;
        }

        public String getStudentName() {
            return studentName;
        }

        public Integer getRating() {
            return rating;
        }

        public String getComment() {
            return comment;
        }

        public LocalDateTime getCreatedAt() {
            return createdAt;
        }

        public LocalDateTime getUpdatedAt() {
            return updatedAt;
        }
    }
}