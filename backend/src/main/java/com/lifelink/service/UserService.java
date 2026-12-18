
package com.lifelink.service;

import com.lifelink.entity.User;
import com.lifelink.repository.UserRepository;
import com.lifelink.security.JwtUtil;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    // Constructor Injection
    public UserService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            JwtUtil jwtUtil) {

        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
    }

    // Register User
    @Transactional
    public User registerUser(User user) {

        // Validate email
        if (user.getEmail() == null ||
                user.getEmail().isBlank()) {

            throw new RuntimeException("Email is required!");
        }

        String email = user.getEmail().trim();

        // Validate password
        if (user.getPassword() == null ||
                user.getPassword().length() < 8) {

            throw new RuntimeException(
                    "Password must contain at least 8 characters!");
        }

        // Validate role
        if (user.getRole() == null) {
            throw new RuntimeException("Role is required!");
        }

        String role = user.getRole()
                .trim()
                .toUpperCase(Locale.ROOT);

        if (!role.equals("DONOR") &&
                !role.equals("RECIPIENT")) {

            throw new RuntimeException("Invalid role!");
        }

        // Check duplicate email
        if (userRepository.existsByEmail(email)) {
            throw new RuntimeException(
                    "Email already registered!");
        }

        user.setEmail(email);
        user.setRole(role);

        // Encrypt password
        user.setPassword(
                passwordEncoder.encode(user.getPassword()));

        return userRepository.save(user);
    }

    // Reset Admin Password
    @Transactional
    public void resetAdminPassword(
            String email, String newPassword) {

        User admin = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("Admin not found!"));

        if (admin.getRole() == null ||
                !admin.getRole().equalsIgnoreCase("ADMIN")) {

            throw new RuntimeException(
                    "This user is not an ADMIN!");
        }

        if (newPassword == null ||
                newPassword.length() < 8) {

            throw new RuntimeException(
                    "Password must contain at least 8 characters!");
        }

        admin.setPassword(
                passwordEncoder.encode(newPassword));

        userRepository.save(admin);
    }

    // Login User
    @Transactional(readOnly = true)
    public String loginUser(
            String email, String password) {

        if (email == null || email.isBlank() ||
                password == null || password.isBlank()) {

            throw new RuntimeException(
                    "Email and password are required!");
        }

        String normalizedEmail = email.trim();

        // Find user
        User user = userRepository.findByEmail(normalizedEmail)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Invalid email or password!"));

        // Verify password
        if (!passwordEncoder.matches(
                password, user.getPassword())) {

            throw new RuntimeException(
                    "Invalid email or password!");
        }

        // Generate JWT token
        return jwtUtil.generateToken(user.getEmail());
    }
}
