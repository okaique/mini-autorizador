package com.vr.mini_autorizador.infrastructure.security;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;

import java.util.Optional;

@Configuration
public class UserDetailsConfig {
    @Bean
    UserDetailsService userDetailsService(
            @Value("${spring.security.user.name:username}") String name,
            @Value("${spring.security.user.password:{noop}password}") String password
    ) {
        String username = Optional.ofNullable(name)
                .map(String::trim)
                .filter(value -> !value.isEmpty())
                .orElse("username");
        String rawPassword = Optional.ofNullable(password)
                .map(String::trim)
                .filter(value -> !value.isEmpty())
                .orElse("{noop}password");
        UserDetails details = User.builder()
                .username(username)
                .password(rawPassword)
                .roles("USER")
                .build();
        return new InMemoryUserDetailsManager(details);
    }
}