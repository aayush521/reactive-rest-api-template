package com.aayush.reactive.security;

public record LoginResponse(String token, long expiresInMinutes) {}
