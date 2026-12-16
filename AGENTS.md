# Spring Boot Engineering Contract

## Stack
Java 21, Spring Boot 4.2+, Maven Wrapper (`./mvnw`), Clean Architecture.

## Architecture Boundaries (Enforced by `CleanArchTest`)
- `domain.model` / `domain.port`: Pure Java entities, value objects, domain exceptions, and repository ports (no Spring, JPA, or Jackson dependencies).
- `application`: Use cases (`@Service`) and `@Transactional` boundaries.
- `infrastructure`: JPA entities (`*JpaEntity` with `@Version`), Spring Data adapters, `SecurityConfig`, and `@Configuration`.
- `presentation.rest`: `@RestController`, `@Valid` `record` DTOs, authenticated `Principal` scoping, and RFC 7807 `ProblemDetail` error handling.

## Domain & Security Invariants
- Scope resource reads and mutations by the authenticated `Principal` / tenant ID to prevent IDOR.
- Use constructor injection (`private final` fields), `BigDecimal.compareTo()` for money, and `Instant` with an injected `Clock` for time.
- Do not expose `domain` objects or `*JpaEntity` classes directly in REST responses.

## Completion Criteria (Enforced at Commit / Push / CI)
Choose your own implementation order (TDD, domain-first, or vertical slice). Before committing, run:
1. `./mvnw spotless:apply` (formats Java files to Google Java Format AOSP)
2. `./mvnw spotless:check pmd:check pmd:cpd-check test jacoco:report jacoco:check spotbugs:check` (>= 80% instruction & branch coverage, CleanArchTest, PMD/CPD, SpotBugs/FindSecBugs)

For large, multi-file, or security-sensitive changes, optionally invoke the read-only `adversarial-reviewer` subagent on your diff for an independent second pass.
