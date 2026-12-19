package com.skillbridge.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.skillbridge.entity.Course;
import com.skillbridge.entity.Lesson;
import com.skillbridge.repository.CourseRepository;
import com.skillbridge.repository.LessonRepository;

@Service
public class LessonService {

private final LessonRepository lessonRepository;
private final CourseRepository courseRepository;

public LessonService(
        LessonRepository lessonRepository,
        CourseRepository courseRepository) {

    this.lessonRepository = lessonRepository;
    this.courseRepository = courseRepository;
}

// Create a lesson for a course
public Lesson createLesson(Long courseId, Lesson lesson) {

    Course course = courseRepository.findById(courseId)
            .orElseThrow(() ->
                new RuntimeException("Course not found"));

    lesson.setCourse(course);

    return lessonRepository.save(lesson);
}

// Get all lessons
public List<Lesson> getAllLessons() {

    return lessonRepository.findAll();
}

// Get lessons belonging to a course
@Transactional(readOnly = true)
public List<Lesson> getLessonsByCourse(Long courseId) {

    Course course = courseRepository.findById(courseId)
            .orElseThrow(() ->
                new RuntimeException("Course not found"));

    return lessonRepository.findByCourse(course);
}

// Get lesson by ID
@Transactional(readOnly = true)
public Lesson getLessonById(Long lessonId) {

    return lessonRepository.findById(lessonId)
            .orElseThrow(() ->
                new RuntimeException("Lesson not found"));
}

// Update lesson
public Lesson updateLesson(Long lessonId, Lesson updatedLesson) {

    Lesson existingLesson = getLessonById(lessonId);

    existingLesson.setTitle(updatedLesson.getTitle());
    existingLesson.setContent(updatedLesson.getContent());
    existingLesson.setDuration(updatedLesson.getDuration());
    existingLesson.setLessonOrder(updatedLesson.getLessonOrder());

    return lessonRepository.save(existingLesson);
}

// Delete lesson
public void deleteLesson(Long lessonId) {

    Lesson lesson = getLessonById(lessonId);

    lessonRepository.delete(lesson);
}

// Search lessons by title
public List<Lesson> searchLessons(String title) {

    return lessonRepository.findByTitleContainingIgnoreCase(title);
}

}