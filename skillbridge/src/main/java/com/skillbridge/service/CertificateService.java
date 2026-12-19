package com.skillbridge.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.skillbridge.dto.CertificateResponse;
import com.skillbridge.entity.Certificate;
import com.skillbridge.entity.Course;
import com.skillbridge.entity.User;
import com.skillbridge.enums.UserRole;
import com.skillbridge.repository.CertificateRepository;
import com.skillbridge.repository.CourseRepository;
import com.skillbridge.repository.LessonProgressRepository;
import com.skillbridge.repository.LessonRepository;
import com.skillbridge.repository.QuizAttemptRepository;
import com.skillbridge.repository.UserRepository;

@Service
public class CertificateService {

private final CertificateRepository certificateRepository;
private final UserRepository userRepository;
private final CourseRepository courseRepository;
private final LessonRepository lessonRepository;
private final LessonProgressRepository lessonProgressRepository;
private final QuizAttemptRepository quizAttemptRepository;

public CertificateService(
        CertificateRepository certificateRepository,
        UserRepository userRepository,
        CourseRepository courseRepository,
        LessonRepository lessonRepository,
        LessonProgressRepository lessonProgressRepository,
        QuizAttemptRepository quizAttemptRepository) {

    this.certificateRepository = certificateRepository;
    this.userRepository = userRepository;
    this.courseRepository = courseRepository;
    this.lessonRepository = lessonRepository;
    this.lessonProgressRepository = lessonProgressRepository;
    this.quizAttemptRepository = quizAttemptRepository;
}

@Transactional
public CertificateResponse generateCertificate(String email, Long courseId) {

    User student = userRepository.findByEmail(email);

    if (student == null) {
        throw new RuntimeException("Student not found");
    }

    if (student.getRole() != UserRole.STUDENT) {
        throw new RuntimeException("Only students can generate certificates");
    }

    Course course = courseRepository.findById(courseId)
            .orElseThrow(() -> new RuntimeException("Course not found"));

    int totalLessons = lessonRepository.findByCourseId(courseId).size();

    if (totalLessons == 0) {
        throw new RuntimeException("No lessons available for this course");
    }

    long completedLessons =
            lessonProgressRepository.countByStudentIdAndLessonCourseIdAndStatus(
                    student.getId(), courseId, "COMPLETED");

    if (completedLessons < totalLessons) {
        throw new RuntimeException(
                "Complete all lessons before generating certificate");
    }

    boolean quizPassed = quizAttemptRepository.findAll().stream()
            .anyMatch(attempt ->
                    attempt.getStudent().getId().equals(student.getId())
                    && attempt.getQuiz().getCourse().getId().equals(courseId)
                    && Boolean.TRUE.equals(attempt.getPassed()));

    if (!quizPassed) {
        throw new RuntimeException(
                "Pass the course quiz before generating certificate");
    }

    Certificate certificate = certificateRepository
            .findByStudentIdAndCourseId(student.getId(), courseId)
            .orElse(null);

    if (certificate == null) {
        certificate = new Certificate();
        certificate.setStudent(student);
        certificate.setCourse(course);
        certificate = certificateRepository.save(certificate);
    }

    return convertToResponse(certificate);
}

@Transactional(readOnly = true)
public List<CertificateResponse> getMyCertificates(String email) {

    User student = userRepository.findByEmail(email);

    if (student == null) {
        throw new RuntimeException("Student not found");
    }

    return certificateRepository.findByStudentId(student.getId())
            .stream()
            .map(this::convertToResponse)
            .collect(Collectors.toList());
}

private CertificateResponse convertToResponse(Certificate certificate) {

    return new CertificateResponse(
            certificate.getId(),
            certificate.getCertificateId(),
            certificate.getStudent().getFullName(),
            certificate.getCourse().getTitle(),
            certificate.getIssuedAt()
    );
}

}