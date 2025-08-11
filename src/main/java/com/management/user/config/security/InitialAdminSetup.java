package com.management.user.config.security;

import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import com.management.user.model.User;
import com.management.user.repository.UserRepository;

@Component
public class InitialAdminSetup implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public InitialAdminSetup(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) throws Exception {
        // Check if an admin user already exists
        if (userRepository.findByEmail("admin@example.com").isEmpty()) {
            System.out.println("Creating initial admin user...");

            User admin = new User();
            admin.setFullName("Initial Admin");
            admin.setPhone("9865326598");
            admin.setEmail("admin@example.com");
            admin.setPasswordHash(passwordEncoder.encode("secureadminpassword")); // Use a strong, encoded password
            admin.setRole("ADMIN"); // Assuming you have a role field/mechanism
            admin.setIsActive(true);
            admin.setIsVerified(true);
            userRepository.save(admin);
            System.out.println("Initial admin user created successfully.");
        } else {
            System.out.println("Admin user already exists. Skipping initial setup.");
        }
    }
}