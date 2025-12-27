package com.example.airticket.controller;

import com.example.airticket.dto.AuthRequest;
import com.example.airticket.dto.AuthResponse;
import com.example.airticket.entity.User;
import com.example.airticket.repository.UserRepository;
import com.example.airticket.config.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:5173")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final UserRepository userRepository;
    private final JwtUtil jwtUtil;
    private final PasswordEncoder passwordEncoder;

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody AuthRequest request) {
        try {
            // Debug: Check if user exists and password format
            User user = userRepository.findByUsername(request.getUsername()).orElse(null);
            if (user != null) {
                System.out.println("User found: " + user.getUsername());
                System.out.println("Stored password (first 20 chars): " + user.getPassword().substring(0, Math.min(20, user.getPassword().length())));
                System.out.println("Input password: " + request.getPassword());
                System.out.println("Password matches: " + passwordEncoder.matches(request.getPassword(), user.getPassword()));
            } else {
                System.out.println("User not found: " + request.getUsername());
            }

            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            request.getUsername(),
                            request.getPassword()
                    )
            );

            SecurityContextHolder.getContext().setAuthentication(authentication);
            User authenticatedUser = (User) authentication.getPrincipal();
            String jwt = jwtUtil.generateToken(authenticatedUser);

            AuthResponse response = new AuthResponse(jwt, authenticatedUser.getId(), authenticatedUser.getUsername(), authenticatedUser.getRole().name());
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            e.printStackTrace(); // Print stack trace for debugging
            Map<String, Object> error = new HashMap<>();
            error.put("message", "Invalid credentials: " + e.getMessage());
            error.put("code", "AUTH_ERROR");
            return ResponseEntity.status(401).body(error);
        }
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody User user) {
        if (userRepository.findByUsername(user.getUsername()).isPresent()) {
            Map<String, Object> error = new HashMap<>();
            error.put("message", "Username already exists");
            error.put("code", "USER_EXISTS");
            return ResponseEntity.badRequest().body(error);
        }

        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.setRole(User.Role.USER); // Default role is USER
        User savedUser = userRepository.save(user);

        String jwt = jwtUtil.generateToken(savedUser);
        AuthResponse response = new AuthResponse(jwt, savedUser.getId(), savedUser.getUsername(), savedUser.getRole().name());
        return ResponseEntity.ok(response);
    }
}