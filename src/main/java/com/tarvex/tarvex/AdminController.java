package com.tarvex.tarvex;

import java.util.List;
import java.util.Map;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final AppUserRepository repository;

    public AdminController(AppUserRepository repository) {
        this.repository = repository;
    }

    @GetMapping("/users")
    public List<Map<String, Object>> getUsers() {
        return repository.findAll().stream()
                .map(user -> Map.<String, Object>of(
                        "id", user.getId(),
                        "username", user.getUsername(),
                        "role", user.getRole() == null ? "USER" : user.getRole()
                ))
                .toList();
    }

    @PutMapping("/users/{id}/role")
    public Map<String, String> updateRole(
            @PathVariable Long id,
            @RequestParam String role,
            Authentication authentication) {

        if (!role.equals("ADMIN") && !role.equals("WORKER")) {
            throw new IllegalArgumentException("Invalid role");
        }

        AppUser user = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (user.getUsername().equals(authentication.getName())) {
            throw new IllegalArgumentException(
                    "You cannot change your own role"
            );
        }

        user.setRole(role);
        repository.save(user);

        return Map.of("message", "User role updated successfully");
    }
}