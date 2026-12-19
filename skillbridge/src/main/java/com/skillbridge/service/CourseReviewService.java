package com.skillbridge.service;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.skillbridge.entity.Course;
import com.skillbridge.entity.CourseReview;
import com.skillbridge.entity.User;
import com.skillbridge.enums.UserRole;

import com.skillbridge.repository.CourseRepository;
import com.skillbridge.repository.CourseReviewRepository;
import com.skillbridge.repository.EnrollmentRepository;
import com.skillbridge.repository.UserRepository;

@Service
public class CourseReviewService {

    private final CourseReviewRepository reviewRepository;
    private final UserRepository userRepository;
    private final CourseRepository courseRepository;
    private final EnrollmentRepository enrollmentRepository;

    public CourseReviewService(
            CourseReviewRepository reviewRepository,
            UserRepository userRepository,
            CourseRepository courseRepository,
            EnrollmentRepository enrollmentRepository) {

        this.reviewRepository = reviewRepository;
        this.userRepository = userRepository;
        this.courseRepository = courseRepository;
        this.enrollmentRepository = enrollmentRepository;
    }

    // SUBMIT COURSE REVIEW
    @Transactional
    public CourseReview addReview(
            String email, Long courseId, CourseReview review) {

        User student = userRepository.findByEmail(email);

        if (student == null || student.getRole() != UserRole.STUDENT) {
            throw new RuntimeException("Only students can submit reviews");
        }

        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new RuntimeException("Course not found"));

        boolean enrolled = enrollmentRepository
                .existsByStudentAndCourse(student, course);

        if (!enrolled) {
            throw new RuntimeException(
                    "You must enroll in this course before reviewing it");
        }

        if (reviewRepository.existsByStudentAndCourse(student, course)) {
            throw new RuntimeException(
                    "You have already reviewed this course");
        }

        review.setStudent(student);
        review.setCourse(course);

        return reviewRepository.save(review);
    }

    // UPDATE COURSE REVIEW
    @Transactional
    public CourseReview updateReview(
            String email, Long reviewId, CourseReview updatedReview) {

        User student = userRepository.findByEmail(email);

        if (student == null || student.getRole() != UserRole.STUDENT) {
            throw new RuntimeException("Unauthorized user");
        }

        CourseReview existingReview = reviewRepository.findById(reviewId)
                .orElseThrow(() -> new RuntimeException("Review not found"));

        if (!existingReview.getStudent().getId().equals(student.getId())) {
            throw new RuntimeException(
                    "You can update only your own review");
        }

        existingReview.setRating(updatedReview.getRating());
        existingReview.setComment(updatedReview.getComment());

        return reviewRepository.save(existingReview);
    }

    // GET REVIEWS BY COURSE
    @Transactional(readOnly = true)
    public List<CourseReview> getReviewsByCourse(Long courseId) {

        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new RuntimeException("Course not found"));

        return reviewRepository.findByCourse(course);
    }

    // GET REVIEWS BY STUDENT
    @Transactional(readOnly = true)
    public List<CourseReview> getMyReviews(String email) {

        User student = userRepository.findByEmail(email);

        if (student == null || student.getRole() != UserRole.STUDENT) {
            throw new RuntimeException("Student not found or unauthorized");
        }

        return reviewRepository.findByStudent(student);
    }

    // CALCULATE AVERAGE RATING
    @Transactional(readOnly = true)
    public double getAverageRating(Long courseId) {

        List<CourseReview> reviews = getReviewsByCourse(courseId);

        if (reviews.isEmpty()) {
            return 0.0;
        }

        return reviews.stream()
                .mapToInt(CourseReview::getRating)
                .average()
                .orElse(0.0);
    }

    // DELETE OWN REVIEW
    @Transactional
    public void deleteReview(String email, Long reviewId) {

        User student = userRepository.findByEmail(email);

        if (student == null || student.getRole() != UserRole.STUDENT) {
            throw new RuntimeException("Unauthorized user");
        }

        CourseReview review = reviewRepository.findById(reviewId)
                .orElseThrow(() -> new RuntimeException("Review not found"));

        if (!review.getStudent().getId().equals(student.getId())) {
            throw new RuntimeException(
                    "You can delete only your own review");
        }

        reviewRepository.delete(review);
    }
}