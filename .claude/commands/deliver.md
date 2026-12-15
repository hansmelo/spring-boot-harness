---
description: End-to-end multi-agent Spring Boot delivery loop (Orchestration + Control)
---
Execute this closed-loop Harness workflow for: $ARGUMENTS

1. **Trade-off Calculation & Clean Architecture Design**:
   - Delegate to `tradeoff-architect` to compare 2–3 designs, score trade-offs (latency, consistency, complexity, domain purity), and map exact classes across `domain`, `application`, `infrastructure`, and `presentation`.
   - Pause for user confirmation if there is a major API contract or database schema trade-off.
2. **Clean Implementation**:
   - Implement inside `domain` -> `application` -> `infrastructure` -> `presentation` (Spotless auto-formats via hook).
3. **Test Pyramid & >=80% Coverage**:
   - Delegate to `test-engineer` to write pure domain/use-case unit tests, `@WebMvcTest` security/validation slice tests (including 401/403/400), and `@DataJpaTest` / Testcontainers persistence tests.
4. **Parallel Specialist Review Fan-Out**:
   - Run `java-reviewer`, `security-reviewer`, and `bug-hunter` **in parallel** against the git diff.
5. **Closed-Loop Self-Correction**:
   - Fix every `[CRITICAL]`, `[BLOCKER]`, `[HIGH]`, and `[MAJOR]` finding, then run `./mvnw verify` until compilation, ArchUnit, PMD, SpotBugs/FindSecBugs, OWASP CVSS < 7.0, and JaCoCo >= 80% are 100% green.
6. **Delivery Summary**:
   - Report trade-offs selected, bugs/risks caught by reviewers, and final verification results.
