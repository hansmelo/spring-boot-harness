# Spring Boot Engineering Contract (Harness Rules)

## Stack
- **Runtime**: Java 21, Spring Boot 3.4+, Maven Wrapper (`./mvnw`)
- **Architecture**: Strict Clean Architecture enforced by ArchUnit (`CleanArchTest`)
- **Quality & Security Gates**:
  - Auto-formatting: **Spotless** (`google-java-format` AOSP 4-space)
  - Coverage: **JaCoCo** >= **80%** Instruction & Branch coverage
  - Static Quality & Duplication: **PMD** + **CPD**
  - SAST & Bug Analysis: **SpotBugs** + **FindSecBugs**
  - Dependency Vulnerability Gate: **OWASP Dependency-Check** (`failBuildOnCVSS = 7.0`, zero HIGH/CRITICAL CVEs) + optional **Trivy** CLI scan

## Clean Architecture Layer Boundaries
- `com.example.harness.domain.model` / `domain.port`
  - Pure Java 21 entities, value objects, domain exceptions, and repository port interfaces.
  - **ZERO** Spring, Jakarta Persistence (JPA), or Jackson imports allowed.
- `com.example.harness.application`
  - Use cases (`@Service`), transaction boundaries (`@Transactional`), tenant-scoped queries.
- `com.example.harness.infrastructure`
  - JPA entities (`*JpaEntity` with `@Version` optimistic locking), Spring Data repositories, adapters implementing `domain.port.*`, `SecurityConfig`, and Spring `@Configuration`.
- `com.example.harness.presentation.rest`
  - `@RestController`, immutable Java `record` DTOs with `@Valid` constraints, `Principal` tenant scoping, and RFC 7807 `ProblemDetail` responses via `@RestControllerAdvice`.

## Non-Negotiable Guardrails
1. Constructor injection only; all dependencies `private final`.
2. Never expose `domain` models or `*JpaEntity` classes directly in REST controllers.
3. Scope every resource lookup/mutation by authenticated `Principal` / tenant ID to prevent IDOR/BOLA.
4. Use `BigDecimal.compareTo()` for monetary amounts and `Instant` / `Clock` for timestamps.
5. Never bypass gates (`--no-verify`, `-DskipTests`, `-Djacoco.skip`, `-Dspotbugs.skip`, `-Dpmd.skip`, `-Ddependency-check.skip`).
6. For non-trivial features, run the multi-agent delivery workflow (`deliver`) so specialized review subagents (`tradeoff-architect`, `java-reviewer`, `security-reviewer`, `bug-hunter`, `test-engineer`) audit the work before commit.
