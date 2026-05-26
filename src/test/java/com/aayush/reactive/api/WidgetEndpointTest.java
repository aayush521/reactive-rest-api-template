package com.aayush.reactive.api;

import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.reactive.AutoConfigureWebTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.reactive.server.WebTestClient;

import com.aayush.reactive.repository.WidgetRepository;
import com.aayush.reactive.security.LoginResponse;

@SpringBootTest
@AutoConfigureWebTestClient
@ActiveProfiles("test")
class WidgetEndpointTest {

    @Autowired WebTestClient client;
    @Autowired WidgetRepository widgets;

    @BeforeEach
    void clean() {
        widgets.deleteAll().block();
    }

    private String token() {
        return client.post().uri("/auth/login")
                .bodyValue(Map.of("username", "admin", "password", "password"))
                .exchange()
                .expectStatus().isOk()
                .expectBody(LoginResponse.class)
                .returnResult().getResponseBody().token();
    }

    @Test
    void list_requires_auth() {
        client.get().uri("/api/widgets")
                .exchange()
                .expectStatus().isUnauthorized();
    }

    @Test
    void create_then_list() {
        String tk = token();

        client.post().uri("/api/widgets")
                .header("Authorization", "Bearer " + tk)
                .bodyValue(Map.of("name", "Sprocket", "description", "Demo widget", "quantity", 7))
                .exchange()
                .expectStatus().isCreated()
                .expectBody()
                .jsonPath("$.id").isNotEmpty()
                .jsonPath("$.name").isEqualTo("Sprocket")
                .jsonPath("$.quantity").isEqualTo(7);

        client.get().uri("/api/widgets")
                .header("Authorization", "Bearer " + tk)
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.length()").isEqualTo(1)
                .jsonPath("$[0].name").isEqualTo("Sprocket");
    }

    @Test
    void invalid_body_returns_400_problem_details() {
        String tk = token();

        client.post().uri("/api/widgets")
                .header("Authorization", "Bearer " + tk)
                .bodyValue(Map.of("name", "", "quantity", -3))
                .exchange()
                .expectStatus().isBadRequest()
                .expectBody()
                .jsonPath("$.title").isEqualTo("Validation failed")
                .jsonPath("$.errors.length()").isNumber();
    }
}
