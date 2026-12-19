package com.skillbridge.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.skillbridge.entity.LessonProgress;
import com.skillbridge.entity.User;
import com.skillbridge.entity.Lesson;

@Repository
public interface LessonProgressRepository
        extends JpaRepository<LessonProgress, Long> {

    List<LessonProgress> findByStudent(User student);

    List<LessonProgress> findByLesson(Lesson lesson);

    Optional<LessonProgress> findByStudentAndLesson(
            User student, Lesson lesson);

    List<LessonProgress> findByStudentId(Long studentId);

    List<LessonProgress> findByStudentIdAndStatus(
            Long studentId, String status);

    // Count all completed lessons for a student
    long countByStudentIdAndStatus(
            Long studentId, String status);

    // Count completed lessons for a student in a specific course
    long countByStudentIdAndLessonCourseIdAndStatus(
            Long studentId, Long courseId, String status);

    boolean existsByStudentAndLesson(
            User student, Lesson lesson);
}