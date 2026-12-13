package com.tarvex.tarvex;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class CustomUserDetailsService {

    @Bean
    public UserDetailsService userDetailsService(
            AppUserRepository repository,
            PasswordEncoder passwordEncoder) {

        return username -> {

            AppUser appUser = repository.findByUsername(username)
                    .orElseThrow(() ->
                            new UsernameNotFoundException("User not found"));

          return User.withUsername(appUser.getUsername())
        .password(appUser.getPassword())
        .roles(
            appUser.getRole() == null
                ? "USER"
                : appUser.getRole().toUpperCase()
        )
        .build();
        };
    }
}