# Design notes

## Why JWT and not opaque tokens

For a stateless microservice template, JWT keeps the auth path simple — the
service can validate the token locally without a round-trip to an introspection
endpoint. The tradeoff is revocation: revoked JWTs remain valid until expiry.
If you need real-time revocation, swap to opaque tokens with an introspection
filter, or keep JWTs but add a small allowlist/denylist cache.

## Why a `WebFilter` instead of `AuthenticationWebFilter`

Spring Security's reactive `AuthenticationWebFilter` is great for username/
password login, but for "decode a token from a header and inject the
authentication" the bespoke `WebFilter` is shorter and easier to reason about.
The trade-off is that you must remember to register the filter at the right
order in `SecurityWebFilterChain`.

## Why RFC-7807 problem details

It gives clients (browsers, mobile apps, partner systems) a single, predictable
error contract. Spring's `ProblemDetail` plays well with content negotiation,
emits the right `Content-Type: application/problem+json`, and serializes
extension properties (like the `errors` array on validation failures).

## Production checklist before you ship from this template

- [ ] Move `app.jwt.secret` to a secret manager (AWS Secrets Manager / Vault).
- [ ] Replace the in-memory user store with a real persistence layer or an
      external IdP (Keycloak, Cognito, Okta).
- [ ] Add a refresh-token endpoint and rotation policy.
- [ ] Add structured logging with request IDs (e.g. `MDC` + `traceId`).
- [ ] Add rate limiting (e.g. Bucket4j / API gateway) on the login endpoint.
- [ ] Add CORS configuration if a browser client will hit the API directly.
- [ ] Replace embedded mongo in tests with Testcontainers for parity with prod.
- [ ] Pin all dependency versions and enable Renovate / Dependabot.
- [ ] Decide on observability stack (Micrometer + OTLP exporter is a good default).
