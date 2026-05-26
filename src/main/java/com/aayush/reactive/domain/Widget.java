package com.aayush.reactive.domain;

import java.time.Instant;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

/**
 * A trivial domain object — replace with whatever your real API needs.
 * Kept as a record because it's an immutable data carrier.
 */
@Document(collection = "widgets")
public record Widget(
        @Id String id,
        String name,
        String description,
        int quantity,
        Instant createdAt
) {}
