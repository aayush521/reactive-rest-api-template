package com.aayush.reactive.api;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.aayush.reactive.security.JwtService;
import com.aayush.reactive.security.LoginRequest;
import com.aayush.reactive.security.LoginResponse;
import com.aayush.reactive.service.AppUserService;

import jakarta.validation.Valid;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final AppUserService users;
    private final PasswordEncoder encoder;
    private final JwtService jwt;
    private final long expiryMinutes;

    public AuthController(
            AppUserService users,
            PasswordEncoder encoder,
            JwtService jwt,
            @org.springframework.beans.factory.annotation.Value("${app.jwt.expiry-minutes}") long expiryMinutes) {
        this.users = users;
        this.encoder = encoder;
        this.jwt = jwt;
        this.expiryMinutes = expiryMinutes;
    }

    @PostMapping("/login")
    public Mono<LoginResponse> login(@Valid @RequestBody LoginRequest req) {
        return users.findByUsername(req.username())
                .filter(u -> encoder.matches(req.password(), u.passwordHash()))
                .map(u -> new LoginResponse(jwt.issue(u.username(), u.roles()), expiryMinutes))
                .switchIfEmpty(Mono.error(new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED, "Invalid credentials")));
    }
}
