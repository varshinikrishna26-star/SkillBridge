package com.skillbridge.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.skillbridge.entity.User;
import com.skillbridge.enums.UserRole;
import com.skillbridge.repository.UserRepository;
import com.skillbridge.security.JwtService;

@Service
public class UserService {

private final UserRepository userRepository;
private final PasswordEncoder passwordEncoder;
private final JwtService jwtService;

public UserService(UserRepository userRepository,
                   PasswordEncoder passwordEncoder,
                   JwtService jwtService) {

    this.userRepository = userRepository;
    this.passwordEncoder = passwordEncoder;
    this.jwtService = jwtService;
}

// USER REGISTRATION
public User registerUser(User user) {

    if (user.getRole() == null ||
        (user.getRole() != UserRole.STUDENT &&
         user.getRole() != UserRole.MENTOR)) {

        throw new IllegalArgumentException(
            "Only STUDENT and MENTOR registration is allowed!");
    }

    user.setEmail(user.getEmail().trim().toLowerCase());

    if (userRepository.existsByEmail(user.getEmail())) {
        throw new RuntimeException("Email already registered!");
    }

    user.setPassword(passwordEncoder.encode(user.getPassword()));

    return userRepository.save(user);
}

// GET USER BY EMAIL
public User getUserByEmail(String email) {

    if (email == null || email.trim().isEmpty()) {
        return null;
    }

    return userRepository.findByEmail(email.trim().toLowerCase());
}

// GET ALL USERS - ADMIN
public List<User> getAllUsers() {

    return userRepository.findAll();
}

// USER LOGIN
public String loginUser(String email, String password) {

    if (email == null || password == null ||
        email.trim().isEmpty() || password.isEmpty()) {

        throw new RuntimeException("Email and password are required!");
    }

    email = email.trim().toLowerCase();

    User user = userRepository.findByEmail(email);

    System.out.println("LOGIN DEBUG - User found: " + (user != null));

    if (user == null) {
        throw new RuntimeException("Invalid email or password!");
    }

    boolean passwordMatches =
            passwordEncoder.matches(password, user.getPassword());

    System.out.println("LOGIN DEBUG - Password matches: " + passwordMatches);

    if (!passwordMatches) {
        throw new RuntimeException("Invalid email or password!");
    }

    return jwtService.generateToken(
        user.getEmail(),
        user.getRole().name()
    );
}

}