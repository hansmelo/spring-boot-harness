---
name: deliver
description: End-to-end multi-agent Spring Boot delivery loop enforcing Clean Architecture, >=80% test coverage, security review, bug hunting, and trade-off analysis.
---

# Spring Boot Multi-Agent Delivery Harness

Apply this closed-loop workflow to the feature or bugfix the user requested:

1. **Trade-off Calculation & Clean Architecture Design**:
   - Invoke the `tradeoff-architect` subagent to evaluate 2–3 viable designs, score trade-offs (latency, consistency, complexity, domain purity), and map exact classes across `domain`, `application`, `infrastructure`, and `presentation`.
   - Ask the user for confirmation if there is a major API contract or database schema trade-off.
2. **Clean Implementation**:
   - Implement inside `domain` -> `application` -> `infrastructure` -> `presentation` (Spotless auto-formats via `.agents/hooks.json`).
3. **Test Pyramid & >=80% Coverage**:
   - Invoke `test-engineer` to write pure domain/use-case unit tests, `@WebMvcTest` security/validation slice tests (including 401/403/400), and `@DataJpaTest` / Testcontainers persistence tests.
4. **Parallel Specialist Review Fan-Out**:
   - Invoke `java-reviewer`, `security-reviewer`, and `bug-hunter` **in parallel** on the changed files.
5. **Closed-Loop Self-Correction**:
   - Resolve every `[CRITICAL]`, `[BLOCKER]`, `[HIGH]`, and `[MAJOR]` finding, then run `./mvnw verify` until compilation, `CleanArchTest`, PMD, SpotBugs/FindSecBugs, OWASP CVSS < 7.0, and JaCoCo >= 80% pass 100%.
6. **Delivery Summary**:
   - Report the chosen trade-offs, issues caught by the specialist subagents, and test/coverage verification results.
