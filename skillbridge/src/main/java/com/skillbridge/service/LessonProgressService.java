package com.skillbridge.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.skillbridge.entity.Lesson;
import com.skillbridge.entity.LessonProgress;
import com.skillbridge.entity.User;
import com.skillbridge.enums.UserRole;

import com.skillbridge.repository.LessonProgressRepository;
import com.skillbridge.repository.LessonRepository;
import com.skillbridge.repository.UserRepository;

@Service
public class LessonProgressService {

    private final LessonProgressRepository progressRepository;
    private final UserRepository userRepository;
    private final LessonRepository lessonRepository;

    public LessonProgressService(
            LessonProgressRepository progressRepository,
            UserRepository userRepository,
            LessonRepository lessonRepository) {

        this.progressRepository = progressRepository;
        this.userRepository = userRepository;
        this.lessonRepository = lessonRepository;
    }

    // START LESSON
    @Transactional
    public LessonProgress startLesson(String email, Long lessonId) {

        User student = userRepository.findByEmail(email);

        if (student == null || student.getRole() != UserRole.STUDENT) {
            throw new RuntimeException("Student not found or unauthorized");
        }

        Lesson lesson = lessonRepository.findById(lessonId)
                .orElseThrow(() -> new RuntimeException("Lesson not found"));

        LessonProgress progress =
                progressRepository.findByStudentAndLesson(student, lesson)
                .orElse(null);

        if (progress != null) {
            return progress;
        }

        progress = new LessonProgress();
        progress.setStudent(student);
        progress.setLesson(lesson);
        progress.setStatus("IN_PROGRESS");
        progress.setStartedAt(LocalDateTime.now());

        return progressRepository.save(progress);
    }

    // MARK LESSON AS COMPLETED
    @Transactional
    public LessonProgress completeLesson(String email, Long lessonId) {

        User student = userRepository.findByEmail(email);

        if (student == null || student.getRole() != UserRole.STUDENT) {
            throw new RuntimeException("Student not found or unauthorized");
        }

        Lesson lesson = lessonRepository.findById(lessonId)
                .orElseThrow(() -> new RuntimeException("Lesson not found"));

        LessonProgress progress =
                progressRepository.findByStudentAndLesson(student, lesson)
                .orElse(null);

        if (progress == null) {
            progress = new LessonProgress();
            progress.setStudent(student);
            progress.setLesson(lesson);
            progress.setStartedAt(LocalDateTime.now());
        }

        progress.setStatus("COMPLETED");
        progress.setCompletedAt(LocalDateTime.now());

        return progressRepository.save(progress);
    }

    // GET STUDENT PROGRESS
    @Transactional(readOnly = true)
    public List<LessonProgress> getStudentProgress(String email) {

        User student = userRepository.findByEmail(email);

        if (student == null || student.getRole() != UserRole.STUDENT) {
            throw new RuntimeException("Student not found or unauthorized");
        }

        return progressRepository.findByStudent(student);
    }
}