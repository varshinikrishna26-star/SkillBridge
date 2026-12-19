package com.skillbridge.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.CrossOrigin;

import com.skillbridge.dto.StudentDashboardResponse;
import com.skillbridge.dto.MentorDashboardResponse;
import com.skillbridge.dto.AdminDashboardResponse;

import com.skillbridge.service.StudentDashboardService;
import com.skillbridge.service.MentorDashboardService;
import com.skillbridge.service.AdminDashboardService;

@RestController
@RequestMapping("/api/dashboard")
@CrossOrigin(origins = "http://localhost:5173")
public class DashboardController {

private final StudentDashboardService studentDashboardService;
private final MentorDashboardService mentorDashboardService;
private final AdminDashboardService adminDashboardService;

public DashboardController(
        StudentDashboardService studentDashboardService,
        MentorDashboardService mentorDashboardService,
        AdminDashboardService adminDashboardService) {

    this.studentDashboardService = studentDashboardService;
    this.mentorDashboardService = mentorDashboardService;
    this.adminDashboardService = adminDashboardService;
}

// Student Dashboard
@GetMapping("/student")
public ResponseEntity<StudentDashboardResponse> studentDashboard(
        Authentication authentication) {

    String email = authentication.getName();

    StudentDashboardResponse response =
            studentDashboardService.getStudentDashboard(email);

    return ResponseEntity.ok(response);
}

// Mentor Dashboard
@GetMapping("/mentor")
public ResponseEntity<MentorDashboardResponse> mentorDashboard(
        Authentication authentication) {

    String email = authentication.getName();

    MentorDashboardResponse response =
            mentorDashboardService.getMentorDashboard(email);

    return ResponseEntity.ok(response);
}

// Admin Dashboard
@GetMapping("/admin")
public ResponseEntity<AdminDashboardResponse> adminDashboard() {

    AdminDashboardResponse response =
            adminDashboardService.getAdminDashboard();

    return ResponseEntity.ok(response);
}

}