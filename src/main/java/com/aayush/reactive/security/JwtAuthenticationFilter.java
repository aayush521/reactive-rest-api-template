package com.aayush.reactive.security;

import java.util.List;

import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.ReactiveSecurityContextHolder;
import org.springframework.security.core.context.SecurityContextImpl;
import org.springframework.web.server.ServerWebExchange;

import org.springframework.web.server.WebFilterChain;
import org.springframework.web.server.WebFilter;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jws;
import reactor.core.publisher.Mono;

/**
 * Reactive web filter that extracts a Bearer token from the Authorization
 * header, validates it, and injects an {@link
 * org.springframework.security.core.Authentication} into the reactive context
 * so that downstream layers can read the principal.
 */
public class JwtAuthenticationFilter implements WebFilter {

    private static final String BEARER_PREFIX = "Bearer ";

    private final JwtService jwt;

    public JwtAuthenticationFilter(JwtService jwt) {
        this.jwt = jwt;
    }

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, WebFilterChain chain) {
        String header = exchange.getRequest().getHeaders().getFirst(HttpHeaders.AUTHORIZATION);
        if (header == null || !header.startsWith(BEARER_PREFIX)) {
            return chain.filter(exchange);
        }

        String token = header.substring(BEARER_PREFIX.length());

        try {
            Jws<Claims> parsed = jwt.parse(token);
            String subject = parsed.getPayload().getSubject();
            List<String> roles = parsed.getPayload().get("roles", List.class);

            var authorities = roles == null
                    ? List.<org.springframework.security.core.GrantedAuthority>of()
                    : roles.stream()
                            .map(org.springframework.security.core.authority.SimpleGrantedAuthority::new)
                            .map(org.springframework.security.core.GrantedAuthority.class::cast)
                            .toList();

            var auth = new UsernamePasswordAuthenticationToken(subject, null, authorities);
            return chain.filter(exchange)
                    .contextWrite(ReactiveSecurityContextHolder.withSecurityContext(
                            Mono.just(new SecurityContextImpl(auth))));
        } catch (Exception ex) {
            // Invalid / expired token: leave the security context empty; the
            // SecurityWebFilterChain will reject protected endpoints with 401.
            return chain.filter(exchange);
        }
    }
}
