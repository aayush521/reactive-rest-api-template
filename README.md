# Reactive REST API Template

> Production-ready starter for non-blocking REST APIs on the JVM. Java 21, Spring Boot 3, Spring WebFlux, Spring Security with JWT, MongoDB reactive driver, structured error handling, request validation, and CI out of the box.

[![Java](https://img.shields.io/badge/Java-21-007396?logo=openjdk&logoColor=white)](https://openjdk.org/projects/jdk/21/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.3-6DB33F?logo=springboot&logoColor=white)](https://spring.io/projects/spring-boot)
[![WebFlux](https://img.shields.io/badge/Spring%20WebFlux-reactive-6DB33F?logo=spring&logoColor=white)](https://docs.spring.io/spring-framework/reference/web/webflux.html)
[![MongoDB](https://img.shields.io/badge/MongoDB-reactive-47A248?logo=mongodb&logoColor=white)](https://www.mongodb.com/)
[![License](https://img.shields.io/badge/License-MIT-blue.svg)](LICENSE)

> Built by [Aayush Rathod](https://github.com/aayush521) as a starter scaffold for the kind of reactive backends I build day-to-day. Clone, rename, ship.

---

## What you get

- 🧬 **Reactive end to end** — `Mono` / `Flux` from controller to repository, no blocking calls.
- 🔐 **JWT-based stateless auth** — issue tokens at `/auth/login`, validate them on every request.
- 📦 **MongoDB reactive driver** — non-blocking persistence via Spring Data Reactive.
- ✅ **Bean Validation** on request bodies with structured 400 responses.
- 🧯 **Centralized error handling** via `@RestControllerAdvice` returning RFC-7807 problem-details.
- 📖 **OpenAPI / Swagger UI** at `/swagger-ui.html` — try endpoints directly from the browser.
- 🩺 **Actuator endpoints** — `/actuator/health`, `/actuator/info`, `/actuator/metrics`.
- 🐳 **Docker Compose** for local MongoDB.
- 🤖 **GitHub Actions CI** running build + tests on every push.
- 🧪 **`WebTestClient`** integration tests for the protected and public endpoints.

---

## Quick start

```bash
# 1. MongoDB
docker compose up -d

# 2. Run the app
./mvnw spring-boot:run

# 3. Acquire a token (demo creds: alice / password)
curl -X POST http://localhost:8080/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"alice","password":"password"}'
# → { "token": "eyJhbGciOi..." }

# 4. Hit a protected endpoint
TOKEN=eyJhbGciOi...
curl -H "Authorization: Bearer $TOKEN" http://localhost:8080/api/widgets
```

---

## Architecture

```
┌──────────────────────────────────────────────────────────────┐
│              Spring WebFlux (Netty, non-blocking)            │
│                                                              │
│   /auth/login            ──► JwtAuthenticationManager        │
│   /api/widgets/**        ──► JWT filter ──► WidgetController │
│                                              │               │
│                                              ▼               │
│                                       WidgetService          │
│                                              │               │
│                                              ▼               │
│                            ReactiveMongoRepository<Widget>   │
└──────────────────────────────────────────────────────────────┘
                               │
                               ▼
                       ┌────────────────┐
                       │   MongoDB      │
                       └────────────────┘
```

Cross-cutting concerns:

- `SecurityConfig` — wires `SecurityWebFilterChain` and JWT filter
- `JwtService` — issues and parses tokens
- `GlobalErrorHandler` — converts thrown errors into structured RFC-7807 responses

---

## Why these choices

| Choice | Why |
|---|---|
| **WebFlux over MVC** | Non-blocking I/O, better tail latency under load, and the right model when downstream calls (DB, HTTP) are themselves async |
| **Reactive Mongo driver** | Avoids thread-per-request blocking; `Mono`/`Flux` flow end-to-end |
| **Stateless JWT auth** | Trivially horizontally scalable, no session store, fits microservices |
| **RFC-7807 problem details** | Standard error format that works for browsers, mobile clients, and API consumers |
| **Java 21** | Records, pattern matching, virtual threads available — and modern syntax is half the readability |

---

## Repository layout

```
src/main/java/com/aayush/reactive
├── api/             # Reactive controllers
├── config/          # Security, OpenAPI, beans
├── domain/          # Records — Widget, AppUser
├── error/           # GlobalErrorHandler + ProblemDetail factory
├── repository/      # ReactiveMongoRepository interfaces
├── security/        # JwtService, JWT filter, login DTOs
└── service/         # WidgetService, AppUserService

src/test/java/...    # WebTestClient integration tests
docs/                # Design notes
.github/workflows/   # CI pipeline
```

---

## Endpoints

| Method | Path | Auth | Purpose |
|---|---|---|---|
| `POST` | `/auth/login` | none | Issue JWT for valid demo credentials |
| `GET` | `/api/widgets` | Bearer | List all widgets (reactive `Flux`) |
| `GET` | `/api/widgets/{id}` | Bearer | Fetch one widget |
| `POST` | `/api/widgets` | Bearer | Create a widget (validated body) |
| `DELETE` | `/api/widgets/{id}` | Bearer | Delete a widget |
| `GET` | `/swagger-ui.html` | none | Interactive API docs (OpenAPI 3) |
| `GET` | `/v3/api-docs` | none | Raw OpenAPI JSON spec |
| `GET` | `/actuator/health` | none | Liveness/readiness |

---

## Demo credentials

In-memory user store seeded at boot. Replace with your real user service before going to production.

| Username | Password | Role |
|---|---|---|
| `alice` | `password` | `ROLE_USER` |
| `admin` | `password` | `ROLE_ADMIN` |

---

## Running tests

```bash
./mvnw verify
```

Tests use `WebTestClient` and an embedded reactive Mongo (Flapdoodle).

---

## License

MIT — see [LICENSE](LICENSE).
