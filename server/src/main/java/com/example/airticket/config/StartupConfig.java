package com.example.airticket.config;

import com.example.airticket.entity.User;
import com.example.airticket.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class StartupConfig implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {
        log.info("Initializing default users...");
        
        // Check if default admin user exists
        var adminOptional = userRepository.findByUsername("admin");
        if (adminOptional.isEmpty()) {
            log.info("Creating admin user...");
            User admin = new User();
            admin.setUsername("admin");
            admin.setPassword(passwordEncoder.encode("admin123"));
            admin.setFull_name("Admin User");
            admin.setRole(User.Role.ADMIN);
            userRepository.save(admin);
            log.info("Admin user created successfully");
        } else {
            log.info("Admin user already exists, updating password...");
            User admin = adminOptional.get();
            admin.setPassword(passwordEncoder.encode("admin123"));
            userRepository.save(admin);
            log.info("Admin user password updated");
        }

        // Check if default user exists
        var userOptional = userRepository.findByUsername("user");
        if (userOptional.isEmpty()) {
            log.info("Creating regular user...");
            User user = new User();
            user.setUsername("user");
            user.setPassword(passwordEncoder.encode("admin123"));
            user.setFull_name("Regular User");
            user.setRole(User.Role.USER);
            userRepository.save(user);
            log.info("Regular user created successfully");
        } else {
            log.info("Regular user already exists, updating password...");
            User user = userOptional.get();
            user.setPassword(passwordEncoder.encode("admin123"));
            userRepository.save(user);
            log.info("Regular user password updated");
        }
        
        log.info("User initialization completed");
    }
}