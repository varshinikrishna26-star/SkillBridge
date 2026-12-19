package com.skillbridge.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.skillbridge.entity.Enrollment;
import com.skillbridge.entity.User;
import com.skillbridge.entity.Course;

@Repository
public interface EnrollmentRepository extends JpaRepository<Enrollment, Long> {

List<Enrollment> findByStudent(User student);

List<Enrollment> findByCourse(Course course);

boolean existsByStudentAndCourse(User student, Course course);

List<Enrollment> findByStudentId(Long studentId);

List<Enrollment> findByCourseId(Long courseId);

}