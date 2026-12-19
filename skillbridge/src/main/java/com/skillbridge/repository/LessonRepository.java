package com.skillbridge.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.skillbridge.entity.Lesson;
import com.skillbridge.entity.Course;

@Repository
public interface LessonRepository extends JpaRepository<Lesson, Long> {

// Get all lessons belonging to a course
List<Lesson> findByCourse(Course course);

// Get lessons using course ID
List<Lesson> findByCourseId(Long courseId);

// Search lessons by title
List<Lesson> findByTitleContainingIgnoreCase(String title);

// Check whether a lesson exists in a course
boolean existsByTitleAndCourse(String title, Course course);

}