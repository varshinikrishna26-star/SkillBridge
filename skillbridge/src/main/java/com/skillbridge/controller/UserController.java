package com.skillbridge.controller;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

import com.skillbridge.dto.UserResponse;
import com.skillbridge.entity.User;
import com.skillbridge.service.UserService;

@RestController
@RequestMapping("/api/users")
@CrossOrigin(origins = "http://localhost:5173")
public class UserController {

private final UserService userService;

public UserController(UserService userService) {
    this.userService = userService;
}

// USER REGISTRATION API
@PostMapping("/register")
public ResponseEntity<UserResponse> registerUser(
        @Valid @RequestBody User user) {

    User savedUser = userService.registerUser(user);

    return ResponseEntity
            .status(HttpStatus.CREATED)
            .body(new UserResponse(savedUser));
}

// GET USER BY EMAIL API
@GetMapping("/{email}")
public ResponseEntity<UserResponse> getUserByEmail(
        @PathVariable String email) {

    User user = userService.getUserByEmail(email);

    if (user == null) {
        return ResponseEntity.notFound().build();
    }

    return ResponseEntity.ok(new UserResponse(user));
}

// GET ALL USERS API - ADMIN ONLY
@GetMapping("/admin/all")
public ResponseEntity<List<UserResponse>> getAllUsers() {

    List<UserResponse> users = userService.getAllUsers()
            .stream()
            .map(UserResponse::new)
            .collect(Collectors.toList());

    return ResponseEntity.ok(users);
}

}