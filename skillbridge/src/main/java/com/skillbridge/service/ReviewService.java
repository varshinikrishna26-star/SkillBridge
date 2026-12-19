package com.skillbridge.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.skillbridge.dto.ReviewResponse;
import com.skillbridge.entity.Review;
import com.skillbridge.entity.User;
import com.skillbridge.entity.Course;
import com.skillbridge.repository.ReviewRepository;
import com.skillbridge.repository.UserRepository;
import com.skillbridge.repository.CourseRepository;

@Service
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final UserRepository userRepository;
    private final CourseRepository courseRepository;

    public ReviewService(ReviewRepository reviewRepository,
                         UserRepository userRepository,
                         CourseRepository courseRepository) {
        this.reviewRepository = reviewRepository;
        this.userRepository = userRepository;
        this.courseRepository = courseRepository;
    }

    public ReviewResponse addReview(String email, Long courseId,
                                    int rating, String comment) {

        if (rating < 1 || rating > 5) {
            throw new IllegalArgumentException(
                    "Rating must be between 1 and 5");
        }

        User student = userRepository.findByEmail(email);

        if (student == null) {
            throw new RuntimeException("Student not found");
        }

        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new RuntimeException("Course not found"));

        if (reviewRepository.findByStudentAndCourse(student, course).isPresent()) {
            throw new IllegalArgumentException(
                    "You have already reviewed this course");
        }

        Review review = new Review();
        review.setStudent(student);
        review.setCourse(course);
        review.setRating(rating);
        review.setComment(comment);

        Review savedReview = reviewRepository.save(review);

        return convertToResponse(savedReview);
    }

    public List<ReviewResponse> getCourseReviews(Long courseId) {

        if (!courseRepository.existsById(courseId)) {
            throw new RuntimeException("Course not found");
        }

        return reviewRepository.findByCourseId(courseId)
                .stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    private ReviewResponse convertToResponse(Review review) {
        return new ReviewResponse(
                review.getId(),
                review.getStudent().getFullName(),
                review.getCourse().getId(),
                review.getRating(),
                review.getComment(),
                review.getCreatedAt()
        );
    }
}