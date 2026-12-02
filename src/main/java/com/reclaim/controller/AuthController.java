package com.reclaim.controller;

import com.reclaim.model.User;
import com.reclaim.service.UserService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*")
public class AuthController {

    public static final String SESSION_USER_EMAIL = "RECLAIM_USER_EMAIL";

    @Autowired
    private UserService userService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> payload, HttpSession session) {
        String email = payload.get("email") != null ? payload.get("email").trim() : "";
        String password = payload.get("password") != null ? payload.get("password") : "";

        if (email.isEmpty() || password.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("message", "Email and password are required."));
        }

        Optional<User> userOpt = userService.getUserByEmail(email);
        if (userOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("message", "Invalid email or password."));
        }

        User user = userOpt.get();
        if (!passwordEncoder.matches(password, user.getPasswordHash())) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("message", "Invalid email or password."));
        }

        if (!"ACTIVE".equalsIgnoreCase(user.getStatus())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("message", "This account is suspended."));
        }

        session.setAttribute(SESSION_USER_EMAIL, user.getEmail());
        return ResponseEntity.ok(toUserView(user));
    }

    @GetMapping("/me")
    public ResponseEntity<?> getCurrentUser(HttpSession session) {
        Object emailObj = session.getAttribute(SESSION_USER_EMAIL);
        if (emailObj instanceof String email) {
            Optional<User> userOpt = userService.getUserByEmail(email);
            if (userOpt.isPresent()) {
                return ResponseEntity.ok(toUserView(userOpt.get()));
            }
        }
        return ResponseEntity.ok(Map.of("authenticated", false));
    }

    @PostMapping("/logout")
    public ResponseEntity<?> logout(HttpSession session) {
        session.invalidate();
        return ResponseEntity.ok(Map.of("message", "Signed out successfully."));
    }

    /**
     * Enforces role-based access using the active user session.
     */
    public static User enforceRoleIfAuthenticated(HttpSession session, UserService userService, String... allowedRoles) {
        Object emailObj = session.getAttribute(SESSION_USER_EMAIL);
        if (!(emailObj instanceof String email)) {
            throw new org.springframework.web.server.ResponseStatusException(
                    HttpStatus.UNAUTHORIZED, "Please sign in to perform this action.");
        }
        User user = userService.getUserByEmail(email)
                .orElseThrow(() -> new org.springframework.web.server.ResponseStatusException(
                        HttpStatus.UNAUTHORIZED, "Session expired. Please sign in again."));
        for (String allowed : allowedRoles) {
            if (allowed.equalsIgnoreCase(user.getRole())) {
                return user;
            }
        }
        throw new org.springframework.web.server.ResponseStatusException(
                HttpStatus.FORBIDDEN,
                "Access denied for role '" + user.getRole() + "'. Required: " + String.join(" or ", allowedRoles));
    }

    private Map<String, Object> toUserView(User user) {
        Map<String, Object> map = new HashMap<>();
        map.put("authenticated", true);
        map.put("id", user.getId());
        map.put("name", user.getName());
        map.put("email", user.getEmail());
        map.put("role", user.getRole());
        map.put("status", user.getStatus());
        return map;
    }
}
