# Repository Guidelines

## Project Structure & Module Organization
- Source code: `src/main/kotlin/dev/machado001/mimora/**` organized by layer: `controller/`, `service/`, `data/{model,repository}/`, `config/`.
- Application entrypoint: `M1oApplication.kt`.
- Resources: `src/main/resources/` (`application.properties`, `application-*.properties`, `static/`, `templates/`).
- Tests: `src/test/kotlin/` mirroring main package structure (e.g., `controller/BillControllerTest.kt`).
- Build tool: Maven (Kotlin + Spring Boot). Wrapper scripts: `./mvnw`, `mvnw.cmd`.

## Build, Test, and Development Commands
- Run app (default profile): `./mvnw spring-boot:run`
- Run app (dev profile): `./mvnw -Dspring-boot.run.profiles=dev spring-boot:run`
- Test: `./mvnw test` (JUnit 5 + Spring Boot Test)
- Package JAR: `./mvnw clean package`
- Build container image (if needed): `./mvnw spring-boot:build-image`

## Coding Style & Naming Conventions
- Language: Kotlin. Follow the official Kotlin style (4-space indent, max 120 cols where practical).
- Names: `PascalCase` for classes, `camelCase` for functions/vars, `UPPER_SNAKE_CASE` for constants. Package `dev.machado001.mimora`.
- Structure by layer (controller/service/data/config). Keep DTOs in `controller/dto`.
- Null-safety: prefer non-null types; validate inputs at boundaries (controllers/services).
- Formatting: no repo linter configured; use IDE “Reformat” with Kotlin style.

## Testing Guidelines
- Frameworks: JUnit 5, Spring Boot Test, `kotlin-test-junit5`.
- Location: `src/test/kotlin/**` mirroring production packages.
- Naming: `ClassNameTest.kt`; method names can use backticked sentences describing behavior.
- Scope: Focus on controller MVC tests and service logic. Mock repositories via Spring test utilities or Mockito beans.
- Run: `./mvnw test`. Aim to cover happy paths, validation errors, and edge cases.

## Commit & Pull Request Guidelines
- Commits: Prefer Conventional Commits (`feat:`, `fix:`, `test:`, `chore:`). Keep messages imperative and scoped (e.g., `feat(bill): add POST /api/v1/bill/{userId}`).
- PRs: Include concise description, linked issues, and screenshots/curl examples for API changes. Note config/profile impacts (e.g., `application-dev.properties`).
- Checks: Ensure `./mvnw test` passes and the app starts locally with `spring-boot:run`.

## Security & Configuration Tips
- Profiles: store local settings in `application-dev.properties`; avoid secrets in VCS.
- Spring Security is enabled; prefer method/URL-level authorization and validate inputs.
- Databases: H2 and PostgreSQL drivers are present; configure via `spring.datasource.*` when enabling.

## Learning Context & Agent Instructions[config.toml](../../../.codex/config.toml)
- The repo owner is learning backend development broadly (APIs, databases, testing, CI/CD, security, containers/ops), with a current focus on the Spring Boot stack.
- When proposing changes, Codex should always explain the why behind choices (config, annotations, profiles, testing) and cite sources: prioritize official Spring docs, but reputable resources are welcome (Kotlin docs, OWASP, Docker/PostgreSQL docs, well-regarded articles/books).
- Prefer standards-aligned solutions; briefly note trade-offs and provide concise reference links for further reading when relevant.
