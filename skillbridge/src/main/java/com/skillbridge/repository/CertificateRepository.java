package com.skillbridge.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.skillbridge.entity.Certificate;

@Repository
public interface CertificateRepository extends JpaRepository<Certificate, Long> {

List<Certificate> findByStudentId(Long studentId);

Optional<Certificate> findByStudentIdAndCourseId(Long studentId, Long courseId);

boolean existsByStudentIdAndCourseId(Long studentId, Long courseId);

}