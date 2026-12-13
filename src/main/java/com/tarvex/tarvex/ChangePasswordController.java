package com.tarvex.tarvex;

import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class ChangePasswordController {

    private final AppUserRepository repository;
    private final PasswordEncoder passwordEncoder;
    private final ActivityLogService activityLogService;

    public ChangePasswordController(
            AppUserRepository repository,
            PasswordEncoder passwordEncoder,
            ActivityLogService activityLogService) {

        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
        this.activityLogService = activityLogService;
    }

    @PostMapping("/change-password")
    public String changePassword(
            @RequestParam String currentPassword,
            @RequestParam String newPassword,
            @RequestParam String confirmPassword,
            Authentication authentication) {

        AppUser user = repository.findByUsername(authentication.getName())
                .orElseThrow();

        if (!passwordEncoder.matches(
                currentPassword, user.getPassword())) {
            return "redirect:/change-password.html?error=current";
        }

        if (!newPassword.equals(confirmPassword)) {
            return "redirect:/change-password.html?error=match";
        }

        if (newPassword.length() < 8) {
            return "redirect:/change-password.html?error=length";
        }

        user.setPassword(passwordEncoder.encode(newPassword));
        repository.save(user);

        activityLogService.logActivity(
                user.getUsername(), "PASSWORD CHANGED");

        return "redirect:/change-password.html?success=true";
    }
}