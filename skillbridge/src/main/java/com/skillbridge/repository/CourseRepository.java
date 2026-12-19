package com.skillbridge.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.skillbridge.entity.Course;

@Repository
public interface CourseRepository extends JpaRepository<Course, Long> {

// Search courses by title
List<Course> findByTitleContainingIgnoreCase(String title);

// Find courses by category
List<Course> findByCategoryIgnoreCase(String category);

// Find courses by level
List<Course> findByLevelIgnoreCase(String level);

// Find courses created by a particular mentor
List<Course> findByMentorId(Long mentorId);

}