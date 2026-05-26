package com.aayush.reactive.domain;

import java.util.List;

/**
 * Authenticated principal. In a real system this would likely be backed by a
 * user table or an external identity provider; the template keeps it simple.
 */
public record AppUser(String username, String passwordHash, List<String> roles) {}
