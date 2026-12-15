# Spring Boot Engineering Contract (Claude Code Harness)

Follow all architectural rules, Clean Architecture boundaries, and quality/security gates defined in `@AGENTS.md`.

## Key Commands
- Format code: `./mvnw spotless:apply`
- Run fast unit/slice/ArchUnit + coverage gate (>=80%): `./mvnw spotless:check pmd:check pmd:cpd-check test jacoco:report jacoco:check spotbugs:check`
- Full verification (includes OWASP CVSS >= 7.0 dependency vulnerability gate): `./mvnw verify`
- End-to-end multi-agent delivery loop: `/deliver <feature description>`
