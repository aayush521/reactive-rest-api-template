package com.aayush.reactive.service;

import java.util.List;
import java.util.Map;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.aayush.reactive.domain.AppUser;

import jakarta.annotation.PostConstruct;
import reactor.core.publisher.Mono;

/**
 * In-memory user store seeded with two demo users. Drop in a Mongo-backed
 * implementation by replacing the {@code users} map with a repository call.
 */
@Service
public class AppUserService {

    private final PasswordEncoder encoder;
    private Map<String, AppUser> users;

    public AppUserService(PasswordEncoder encoder) {
        this.encoder = encoder;
    }

    @PostConstruct
    void seed() {
        users = Map.of(
                "alice", new AppUser("alice", encoder.encode("password"), List.of("ROLE_USER")),
                "admin", new AppUser("admin", encoder.encode("password"), List.of("ROLE_USER", "ROLE_ADMIN"))
        );
    }

    public Mono<AppUser> findByUsername(String username) {
        return Mono.justOrEmpty(users.get(username));
    }
}
