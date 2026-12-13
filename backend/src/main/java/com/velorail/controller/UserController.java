
package com.velorail.controller;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.velorail.model.User;
import com.velorail.enums.UserRole;
import com.velorail.repository.UserRepository;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserRepository userRepository;

    public UserController(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    // Get all registered passengers - Admin only
    @GetMapping("/admin/all")
    public ResponseEntity<List<Map<String, Object>>> getAllUsers() {

        List<Map<String, Object>> users = userRepository.findAll()
                .stream()
                .filter(user -> user.getRole() == UserRole.PASSENGER)
                .map(user -> Map.<String, Object>of(
                        "userId", user.getUserId(),
                        "fullName", user.getFullName(),
                        "email", user.getEmail(),
                        "role", user.getRole().name(),
                        "enabled", user.isEnabled()
                ))
                .collect(Collectors.toList());

        return ResponseEntity.ok(users);
    }
}
