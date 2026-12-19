package com.skillbridge.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.skillbridge.entity.User;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

// Find user by email
User findByEmail(String email);

// Check whether email already exists
boolean existsByEmail(String email);

}