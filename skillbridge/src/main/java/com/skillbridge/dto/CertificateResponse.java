package com.skillbridge.dto;

import java.time.LocalDateTime;

public class CertificateResponse {

private Long id;
private String certificateId;
private String studentName;
private String courseName;
private LocalDateTime issuedAt;

public CertificateResponse(Long id, String certificateId,
        String studentName, String courseName, LocalDateTime issuedAt) {
    this.id = id;
    this.certificateId = certificateId;
    this.studentName = studentName;
    this.courseName = courseName;
    this.issuedAt = issuedAt;
}

public Long getId() {
    return id;
}

public String getCertificateId() {
    return certificateId;
}

public String getStudentName() {
    return studentName;
}

public String getCourseName() {
    return courseName;
}

public LocalDateTime getIssuedAt() {
    return issuedAt;
}

}