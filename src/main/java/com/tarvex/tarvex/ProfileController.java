package com.tarvex.tarvex;

import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Controller
public class ProfileController {

    private final AppUserRepository repository;
    private final PasswordEncoder passwordEncoder;
    private final ActivityLogService activityLogService;

    public ProfileController(
            AppUserRepository repository,
            PasswordEncoder passwordEncoder,
            ActivityLogService activityLogService) {

        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
        this.activityLogService = activityLogService;
    }

    @GetMapping("/api/profile")
    @ResponseBody
    public ResponseEntity<?> getProfile(Authentication authentication) {

        AppUser user = repository.findByUsername(authentication.getName())
                .orElseThrow();

        return ResponseEntity.ok(
                Map.of("username", user.getUsername())
        );
    }

    @PostMapping("/update-username")
    public String updateUsername(
            @RequestParam String currentPassword,
            @RequestParam String newUsername,
            Authentication authentication,
            HttpServletRequest request,
            HttpServletResponse response) {

        AppUser user = repository.findByUsername(authentication.getName())
                .orElseThrow();

        if (!passwordEncoder.matches(
                currentPassword, user.getPassword())) {
            return "redirect:/profile.html?error=password";
        }

        String updatedUsername = newUsername.trim();

        if (updatedUsername.length() < 3) {
            return "redirect:/profile.html?error=username";
        }

        if (repository.findByUsername(updatedUsername).isPresent()) {
            return "redirect:/profile.html?error=exists";
        }

        user.setUsername(updatedUsername);
        repository.save(user);

        activityLogService.logActivity(
                updatedUsername, "USERNAME CHANGED");

        new SecurityContextLogoutHandler()
                .logout(request, response, authentication);

        return "redirect:/login.html?usernameChanged=true";
    }
}
