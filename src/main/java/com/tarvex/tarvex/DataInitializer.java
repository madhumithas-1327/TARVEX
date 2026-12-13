package com.tarvex.tarvex;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner initializeUser(
            AppUserRepository repository,
            PasswordEncoder encoder) {

        return args -> {

            AppUser user = repository.findByUsername("admin")
                    .orElseGet(() -> {
                        AppUser newUser = new AppUser();
                        newUser.setUsername("admin");
                        newUser.setPassword(
                            encoder.encode("ChangeThisPassword123!")
                        );
                        return newUser;
                    });

            if (user.getRole() == null ||
                    user.getRole().isBlank()) {
                user.setRole("ADMIN");
            }

            repository.save(user);

            System.out.println("TARVEX admin role configured!");
        };
        
    }
    
}