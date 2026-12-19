package com.skillbridge.service;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.skillbridge.dto.QuizAttemptResponse;
import com.skillbridge.dto.QuizSubmissionRequest;
import com.skillbridge.dto.StudentAnswerRequest;
import com.skillbridge.dto.QuizPerformanceResponse;

import com.skillbridge.entity.User;
import com.skillbridge.entity.Quiz;
import com.skillbridge.entity.QuizQuestion;
import com.skillbridge.entity.QuizAttempt;

import com.skillbridge.repository.QuizAttemptRepository;
import com.skillbridge.repository.QuizRepository;
import com.skillbridge.repository.QuizQuestionRepository;
import com.skillbridge.repository.UserRepository;
import com.skillbridge.repository.EnrollmentRepository;

@Service
public class QuizAttemptService {

    private final QuizAttemptRepository attemptRepository;
    private final QuizRepository quizRepository;
    private final QuizQuestionRepository questionRepository;
    private final UserRepository userRepository;
    private final EnrollmentRepository enrollmentRepository;

    public QuizAttemptService(
            QuizAttemptRepository attemptRepository,
            QuizRepository quizRepository,
            QuizQuestionRepository questionRepository,
            UserRepository userRepository,
            EnrollmentRepository enrollmentRepository) {

        this.attemptRepository = attemptRepository;
        this.quizRepository = quizRepository;
        this.questionRepository = questionRepository;
        this.userRepository = userRepository;
        this.enrollmentRepository = enrollmentRepository;
    }

    // ==========================================
    // METHOD 1: SUBMIT QUIZ AND CALCULATE MARKS
    // ==========================================

    @Transactional
    public QuizAttemptResponse submitQuiz(
            QuizSubmissionRequest request, String email) {

        User student = userRepository.findByEmail(email);

        if (student == null) {
            throw new RuntimeException("Student not found");
        }

        Quiz quiz = quizRepository.findById(request.getQuizId())
                .orElseThrow(() ->
                        new RuntimeException("Quiz not found"));

        boolean enrolled = enrollmentRepository
                .existsByStudentAndCourse(student, quiz.getCourse());

        if (!enrolled) {
            throw new RuntimeException(
                    "You are not enrolled in this course");
        }

        List<QuizQuestion> questions =
                questionRepository.findByQuizId(quiz.getId());

        if (questions.isEmpty()) {
            throw new RuntimeException(
                    "No questions available for this quiz");
        }

        Set<Long> submittedQuestionIds = new HashSet<>();

        for (StudentAnswerRequest answer : request.getAnswers()) {

            if (answer.getQuestionId() == null) {
                throw new RuntimeException("Question ID is required");
            }

            if (answer.getSelectedOption() == null) {
                throw new RuntimeException("Selected option is required");
            }

            if (!submittedQuestionIds.add(answer.getQuestionId())) {
                throw new RuntimeException(
                        "Duplicate question ID submitted");
            }

            questions.stream()
                    .filter(q -> q.getId().equals(answer.getQuestionId()))
                    .findFirst()
                    .orElseThrow(() ->
                            new RuntimeException(
                                    "Invalid question for this quiz"));

            String selectedOption =
                    answer.getSelectedOption().trim().toUpperCase();

            if (!Set.of("A", "B", "C", "D").contains(selectedOption)) {
                throw new RuntimeException(
                        "Selected option must be A, B, C or D");
            }
        }

        if (submittedQuestionIds.size() != questions.size()) {
            throw new RuntimeException(
                    "Please submit answers for all quiz questions");
        }

        int totalMarks = 0;
        int score = 0;

        for (QuizQuestion question : questions) {

            totalMarks += question.getMarks();

            StudentAnswerRequest answer = request.getAnswers()
                    .stream()
                    .filter(a -> a.getQuestionId()
                            .equals(question.getId()))
                    .findFirst()
                    .orElseThrow();

            String selectedOption =
                    answer.getSelectedOption().trim().toUpperCase();

            String correctOption =
                    question.getCorrectOption().trim().toUpperCase();

            if (selectedOption.equals(correctOption)) {
                score += question.getMarks();
            }
        }

        boolean passed = score >= quiz.getPassingMarks();

        QuizAttempt attempt = new QuizAttempt();

        attempt.setStudent(student);
        attempt.setQuiz(quiz);
        attempt.setScore(score);
        attempt.setTotalMarks(totalMarks);
        attempt.setPassed(passed);

        QuizAttempt savedAttempt =
                attemptRepository.save(attempt);

        return new QuizAttemptResponse(
                savedAttempt.getId(),
                quiz.getId(),
                quiz.getTitle(),
                savedAttempt.getScore(),
                savedAttempt.getTotalMarks(),
                savedAttempt.getPassed(),
                savedAttempt.getAttemptedAt()
        );
    }

    // ==========================================
    // METHOD 2: GET STUDENT QUIZ ATTEMPT HISTORY
    // ==========================================

    @Transactional(readOnly = true)
    public List<QuizAttemptResponse> getMyAttempts(String email) {

        User student = userRepository.findByEmail(email);

        if (student == null) {
            throw new RuntimeException("Student not found");
        }

        List<QuizAttempt> attempts =
                attemptRepository.findByStudentId(student.getId());

        return attempts.stream()
                .map(attempt -> new QuizAttemptResponse(
                        attempt.getId(),
                        attempt.getQuiz().getId(),
                        attempt.getQuiz().getTitle(),
                        attempt.getScore(),
                        attempt.getTotalMarks(),
                        attempt.getPassed(),
                        attempt.getAttemptedAt()
                ))
                .toList();
    }

    // ==========================================
    // METHOD 3: GET INDIVIDUAL QUIZ ATTEMPT DETAILS
    // ==========================================

    @Transactional(readOnly = true)
    public QuizAttemptResponse getAttemptDetails(
            Long attemptId, String email) {

        User student = userRepository.findByEmail(email);

        if (student == null) {
            throw new RuntimeException("Student not found");
        }

        QuizAttempt attempt = attemptRepository
                .findByIdAndStudentId(attemptId, student.getId())
                .orElseThrow(() ->
                        new RuntimeException("Quiz attempt not found"));

        return new QuizAttemptResponse(
                attempt.getId(),
                attempt.getQuiz().getId(),
                attempt.getQuiz().getTitle(),
                attempt.getScore(),
                attempt.getTotalMarks(),
                attempt.getPassed(),
                attempt.getAttemptedAt()
        );
    }

    // ==========================================
    // METHOD 4: GET QUIZ PERFORMANCE STATISTICS
    // ==========================================

    @Transactional(readOnly = true)
    public QuizPerformanceResponse getQuizPerformance(String email) {

        // Find student
        User student = userRepository.findByEmail(email);

        if (student == null) {
            throw new RuntimeException("Student not found");
        }

        Long studentId = student.getId();

        // Calculate total attempts
        long totalAttempts =
                attemptRepository.countByStudentId(studentId);

        // Calculate passed attempts
        long passedAttempts =
                attemptRepository.countByStudentIdAndPassedTrue(studentId);

        // Calculate failed attempts
        long failedAttempts =
                attemptRepository.countByStudentIdAndPassedFalse(studentId);

        // Calculate pass percentage
        double passPercentage = 0.0;

        if (totalAttempts > 0) {
            passPercentage =
                    (passedAttempts * 100.0) / totalAttempts;
        }

        // Return performance statistics
        return new QuizPerformanceResponse(
                totalAttempts,
                passedAttempts,
                failedAttempts,
                Math.round(passPercentage * 100.0) / 100.0
        );
    }

}