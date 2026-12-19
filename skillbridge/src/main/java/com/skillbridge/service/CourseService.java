package com.skillbridge.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.skillbridge.entity.Course;
import com.skillbridge.entity.User;
import com.skillbridge.enums.UserRole;
import com.skillbridge.repository.CourseRepository;
import com.skillbridge.repository.UserRepository;

@Service
public class CourseService {

    private final CourseRepository courseRepository;
    private final UserRepository userRepository;

    public CourseService(
            CourseRepository courseRepository,
            UserRepository userRepository) {

        this.courseRepository = courseRepository;
        this.userRepository = userRepository;
    }

    // Get mentor using logged-in email
    private User getMentor(String mentorEmail) {

        User mentor = userRepository.findByEmail(mentorEmail);

        if (mentor == null) {
            throw new RuntimeException("Mentor not found");
        }

        return mentor;
    }

    // ADMIN: Get and validate mentor using ID
    private User getMentorById(Long mentorId) {

        User mentor = userRepository.findById(mentorId)
                .orElseThrow(() ->
                        new RuntimeException("Mentor not found"));

        if (mentor.getRole() != UserRole.MENTOR) {
            throw new RuntimeException(
                    "Selected user is not a mentor");
        }

        return mentor;
    }

    // MENTOR: Create course
    public Course createCourse(Course course, String mentorEmail) {

        User mentor = getMentor(mentorEmail);

        course.setId(null);
        course.setMentor(mentor);

        return courseRepository.save(course);
    }

    // ADMIN: Create course and assign mentor
    public Course adminCreateCourse(
            Course course,
            Long mentorId) {

        User mentor = getMentorById(mentorId);

        course.setId(null);
        course.setMentor(mentor);

        return courseRepository.save(course);
    }

    // Get all courses
    public List<Course> getAllCourses() {

        return courseRepository.findAll();
    }

    // Get courses created by logged-in mentor
    public List<Course> getMyCourses(String mentorEmail) {

        User mentor = getMentor(mentorEmail);

        return courseRepository.findByMentorId(mentor.getId());
    }

    // Get course by ID
    public Course getCourseById(Long id) {

        return courseRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Course not found with ID: " + id));
    }

    // Search courses by title
    public List<Course> searchCourses(String title) {

        return courseRepository
                .findByTitleContainingIgnoreCase(title);
    }

    // Filter by category
    public List<Course> getCoursesByCategory(String category) {

        return courseRepository
                .findByCategoryIgnoreCase(category);
    }

    // Filter by level
    public List<Course> getCoursesByLevel(String level) {

        return courseRepository
                .findByLevelIgnoreCase(level);
    }

    // MENTOR: Update only mentor's own course
    public Course updateCourse(
            Long id,
            Course updatedCourse,
            String mentorEmail) {

        User mentor = getMentor(mentorEmail);

        Course existingCourse = getCourseById(id);

        if (existingCourse.getMentor() == null ||
                !existingCourse.getMentor().getId()
                        .equals(mentor.getId())) {

            throw new RuntimeException(
                    "You are not allowed to update this course");
        }

        existingCourse.setTitle(updatedCourse.getTitle());
        existingCourse.setDescription(updatedCourse.getDescription());
        existingCourse.setCategory(updatedCourse.getCategory());
        existingCourse.setLevel(updatedCourse.getLevel());
        existingCourse.setDuration(updatedCourse.getDuration());

        return courseRepository.save(existingCourse);
    }

    // ADMIN: Update any course
    public Course adminUpdateCourse(
            Long id,
            Course updatedCourse,
            Long mentorId) {

        Course existingCourse = getCourseById(id);

        existingCourse.setTitle(updatedCourse.getTitle());
        existingCourse.setDescription(updatedCourse.getDescription());
        existingCourse.setCategory(updatedCourse.getCategory());
        existingCourse.setLevel(updatedCourse.getLevel());
        existingCourse.setDuration(updatedCourse.getDuration());

        // Change mentor only if mentorId is provided
        if (mentorId != null) {

            User mentor = getMentorById(mentorId);

            existingCourse.setMentor(mentor);
        }

        return courseRepository.save(existingCourse);
    }

    // MENTOR: Delete only mentor's own course
    public void deleteCourse(Long id, String mentorEmail) {

        User mentor = getMentor(mentorEmail);

        Course course = getCourseById(id);

        if (course.getMentor() == null ||
                !course.getMentor().getId()
                        .equals(mentor.getId())) {

            throw new RuntimeException(
                    "You are not allowed to delete this course");
        }

        courseRepository.delete(course);
    }
}