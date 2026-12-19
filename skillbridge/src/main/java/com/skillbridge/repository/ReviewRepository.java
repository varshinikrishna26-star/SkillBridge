package com.skillbridge.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.skillbridge.entity.Review;
import com.skillbridge.entity.User;
import com.skillbridge.entity.Course;

@Repository
public interface ReviewRepository extends JpaRepository<Review, Long> {

    List<Review> findByCourse(Course course);

    List<Review> findByStudent(User student);

    Optional<Review> findByStudentAndCourse(User student, Course course);

    List<Review> findByCourseId(Long courseId);

    @Query("SELECT AVG(r.rating) FROM Review r WHERE r.course.id = :courseId")
    Double findAverageRatingByCourseId(@Param("courseId") Long courseId);
}