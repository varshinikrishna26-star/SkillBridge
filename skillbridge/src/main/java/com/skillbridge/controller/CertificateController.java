package com.skillbridge.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import com.skillbridge.dto.CertificateResponse;
import com.skillbridge.service.CertificateService;

@RestController
@RequestMapping("/api/certificates")
@CrossOrigin(origins = "http://localhost:5173")
public class CertificateController {

    private final CertificateService certificateService;

    public CertificateController(CertificateService certificateService) {
        this.certificateService = certificateService;
    }

    // Generate certificate
    @PostMapping("/generate/{courseId}")
    public ResponseEntity<CertificateResponse> generateCertificate(
            @PathVariable Long courseId,
            Authentication authentication) {

        String email = authentication.getName();

        CertificateResponse response =
                certificateService.generateCertificate(email, courseId);

        return ResponseEntity.ok(response);
    }

    // Get logged-in student's certificates
    @GetMapping("/my-certificates")
    public ResponseEntity<List<CertificateResponse>> getMyCertificates(
            Authentication authentication) {

        String email = authentication.getName();

        List<CertificateResponse> certificates =
                certificateService.getMyCertificates(email);

        return ResponseEntity.ok(certificates);
    }
}