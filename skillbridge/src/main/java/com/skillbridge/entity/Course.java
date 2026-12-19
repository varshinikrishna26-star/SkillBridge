package com.skillbridge.entity;

import java.time.LocalDateTime;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Entity
@Table(name = "courses")
public class Course {

@Id
@GeneratedValue(strategy = GenerationType.IDENTITY)
private Long id;

@NotBlank(message = "Course title is required")
@Column(nullable = false)
private String title;

@NotBlank(message = "Course description is required")
@Size(min = 10, message = "Description must contain at least 10 characters")
@Column(nullable = false, length = 2000)
private String description;

@NotBlank(message = "Category is required")
@Column(nullable = false)
private String category;

@Column(nullable = false)
private String level;

private String duration;

private LocalDateTime createdAt;

// Mentor who created this course
@ManyToOne(fetch = FetchType.LAZY)
@JoinColumn(name = "mentor_id")
private User mentor;

@PrePersist
protected void onCreate() {
    createdAt = LocalDateTime.now();
}

public Course() {
}

public Long getId() {
    return id;
}

public void setId(Long id) {
    this.id = id;
}

public String getTitle() {
    return title;
}

public void setTitle(String title) {
    this.title = title;
}

public String getDescription() {
    return description;
}

public void setDescription(String description) {
    this.description = description;
}

public String getCategory() {
    return category;
}

public void setCategory(String category) {
    this.category = category;
}

public String getLevel() {
    return level;
}

public void setLevel(String level) {
    this.level = level;
}

public String getDuration() {
    return duration;
}

public void setDuration(String duration) {
    this.duration = duration;
}

public LocalDateTime getCreatedAt() {
    return createdAt;
}

public void setCreatedAt(LocalDateTime createdAt) {
    this.createdAt = createdAt;
}

public User getMentor() {
    return mentor;
}

public void setMentor(User mentor) {
    this.mentor = mentor;
}

}