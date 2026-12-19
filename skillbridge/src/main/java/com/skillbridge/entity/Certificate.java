package com.skillbridge.entity;

import java.time.LocalDateTime;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(
name = "certificates",
uniqueConstraints = {
@UniqueConstraint(columnNames = {"student_id", "course_id"})
}
)
public class Certificate {

@Id
@GeneratedValue(strategy = GenerationType.IDENTITY)
private Long id;

@Column(unique = true, nullable = false)
private String certificateId = UUID.randomUUID().toString();

@ManyToOne(fetch = FetchType.LAZY)
@JoinColumn(name = "student_id", nullable = false)
private User student;

@ManyToOne(fetch = FetchType.LAZY)
@JoinColumn(name = "course_id", nullable = false)
private Course course;

private LocalDateTime issuedAt = LocalDateTime.now();

public Certificate() {
}

public Long getId() {
    return id;
}

public String getCertificateId() {
    return certificateId;
}

public User getStudent() {
    return student;
}

public void setStudent(User student) {
    this.student = student;
}

public Course getCourse() {
    return course;
}

public void setCourse(Course course) {
    this.course = course;
}

public LocalDateTime getIssuedAt() {
    return issuedAt;
}

}