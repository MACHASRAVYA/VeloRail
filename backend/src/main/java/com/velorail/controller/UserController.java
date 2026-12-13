
package com.velorail.controller;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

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

    // Activate or deactivate a passenger - Admin only
    @PatchMapping("/admin/{userId}/status")
    public ResponseEntity<Map<String, Object>> updateUserStatus(
            @PathVariable Long userId,
            @RequestBody Map<String, Boolean> request) {

        Boolean enabled = request.get("enabled");

        if (enabled == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Enabled status is required"
            );
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "User not found"
                ));

        if (user.getRole() != UserRole.PASSENGER) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Only passenger accounts can be modified"
            );
        }

        user.setEnabled(enabled);
        userRepository.save(user);

        return ResponseEntity.ok(Map.of(
                "message", "User status updated successfully",
                "userId", user.getUserId(),
                "enabled", user.isEnabled()
        ));
    }
}
