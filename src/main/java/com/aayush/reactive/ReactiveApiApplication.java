package com.aayush.reactive;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Entry point for the reactive REST API template.
 *
 * <p>End-to-end non-blocking: WebFlux on Netty, reactive Mongo driver, JWT-based
 * stateless authentication.
 */
@SpringBootApplication
public class ReactiveApiApplication {

    public static void main(String[] args) {
        SpringApplication.run(ReactiveApiApplication.class, args);
    }
}
