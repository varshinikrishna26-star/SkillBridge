package com.skillbridge;

import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import com.skillbridge.entity.User;
import com.skillbridge.enums.UserRole;
import com.skillbridge.repository.UserRepository;

@Component
public class AdminAccountInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public AdminAccountInitializer(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder) {

        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {

        String adminEmail = "admin@skillbridge.com";
        String adminPassword = System.getenv("ADMIN_PASSWORD");

        if (userRepository.findByEmail(adminEmail) == null) {

            if (adminPassword == null || adminPassword.isBlank()) {
                throw new IllegalStateException(
                    "ADMIN_PASSWORD environment variable is missing!"
                );
            }

            User admin = new User();

            admin.setFullName("SkillBridge Admin");
            admin.setEmail(adminEmail);
            admin.setPassword(passwordEncoder.encode(adminPassword));
            admin.setRole(UserRole.ADMIN);

            userRepository.save(admin);

            System.out.println("Admin account created successfully!");

        } else {
            System.out.println("Admin account already exists!");
        }
    }
}