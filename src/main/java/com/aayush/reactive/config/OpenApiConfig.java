package com.aayush.reactive.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;

/**
 * OpenAPI / Swagger UI metadata. The UI lives at {@code /swagger-ui.html}
 * and the raw spec at {@code /v3/api-docs}.
 *
 * <p>Both paths are excluded from authentication in {@link SecurityConfig}
 * so an unauthenticated browser can render the docs and try the
 * {@code POST /auth/login} endpoint to acquire a token.
 */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI reactiveApiOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("Reactive REST API Template")
                        .version("0.1.0")
                        .description("Production-ready starter for non-blocking REST APIs on the JVM. "
                                + "Java 21 + Spring WebFlux + reactive Mongo + JWT.")
                        .license(new License().name("MIT").url("https://opensource.org/licenses/MIT")))
                .components(new Components()
                        .addSecuritySchemes("bearerAuth", new SecurityScheme()
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")
                                .description("Obtain a token via POST /auth/login then click 'Authorize'.")))
                .addSecurityItem(new SecurityRequirement().addList("bearerAuth"));
    }
}
