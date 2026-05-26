package com.aayush.reactive.api;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Map;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.reactive.AutoConfigureWebTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.reactive.server.WebTestClient;

import com.aayush.reactive.security.LoginResponse;

@SpringBootTest
@AutoConfigureWebTestClient
@ActiveProfiles("test")
class AuthControllerTest {

    @Autowired
    WebTestClient client;

    @Test
    void valid_credentials_return_jwt() {
        LoginResponse body = client.post().uri("/auth/login")
                .bodyValue(Map.of("username", "alice", "password", "password"))
                .exchange()
                .expectStatus().isOk()
                .expectBody(LoginResponse.class)
                .returnResult()
                .getResponseBody();

        assertThat(body).isNotNull();
        assertThat(body.token()).isNotBlank();
        assertThat(body.expiresInMinutes()).isPositive();
    }

    @Test
    void invalid_credentials_return_401() {
        client.post().uri("/auth/login")
                .bodyValue(Map.of("username", "alice", "password", "wrong"))
                .exchange()
                .expectStatus().isUnauthorized();
    }

    @Test
    void missing_fields_return_400_problem_details() {
        client.post().uri("/auth/login")
                .bodyValue(Map.of("username", ""))
                .exchange()
                .expectStatus().isBadRequest();
    }
}
