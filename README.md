# Spring Boot AI Harness (`spring-boot-harness`)

> **Agent = Model + Harness** (*Engenharia de Orquestração e Controle*)

A production-ready **Harness Engineering** blueprint for developing **Java 21 + Spring Boot 3.4+** applications with **Clean Architecture**, **Clean Code**, **Spring Security**, **>= 80% test coverage**, **zero High/Critical vulnerabilities**, and **multi-agent specialist reviews**—compatible out of the box with **Google Antigravity**, **Claude Code**, and **native Git hooks**.

![Harness Engineering — Orchestration & Control](docs/images/harness-engineering-en.jpg)

---

## What Does This Harness Do?

An LLM alone can write Java that looks plausible while quietly breaking architectural boundaries, skipping edge-case tests, introducing `@Transactional` proxy bugs, or importing vulnerable libraries.

This project wraps AI coding agents (and human contributors) in a **closed-loop operational harness** across two pillars:

### 1. Orchestration / Execution *(Giving the model hands, tools, and loops)*
- **5 Specialized Subagents** (with isolated contexts so the coding agent never grades its own homework):
  - `tradeoff-architect` — Evaluates 2–3 architectural designs, scores trade-offs (latency, consistency, failure modes, complexity, domain purity), and maps classes into Clean Architecture layers *before* coding.
  - `java-reviewer` — Audits Java 21 idioms (`record`, sealed types, pattern matching), SOLID principles, constructor injection, and Clean Code rules.
  - `security-reviewer` — Adversarial Spring Security & OWASP Top 10 auditor checking IDOR/BOLA tenant scoping, `@PreAuthorize`, Bean Validation (`@Valid`), injection risks, and data leaks.
  - `bug-hunter` — Hunts subtle Spring runtime bugs (`@Transactional` self-invocation traps, JPA N+1, `LazyInitializationException`, missing `@Version` optimistic locking, `BigDecimal.equals` vs `compareTo`, missing timeouts).
  - `test-engineer` — Builds fast domain unit tests, `@WebMvcTest` security/validation slice tests, and `@DataJpaTest` / Testcontainers persistence tests to keep coverage >= 80%.
- **End-to-End `/deliver` Workflow** — Runs trade-off design -> implementation -> tests -> parallel review fan-out -> closed-loop self-correction.

### 2. Deterministic Control *(Guardrails, validation, determinism)*
- **Auto-Formatting on Every Edit**: Lifecycle `PostToolUse` hooks automatically run **Spotless** (`google-java-format` AOSP) whenever a `.java` file is written or edited.
- **Physical Clean Architecture Enforcement**: **ArchUnit** (`CleanArchTest`) fails the build if `domain` imports Spring/JPA/Jackson or if `presentation` talks directly to `infrastructure`.
- **Hard Commit & Push Gates** (enforced via Antigravity `.agents/hooks.json`, Claude `.claude/settings.json`, and `.githooks/`):
  - **Blocks bypass flags**: Forbids `--no-verify`, `-DskipTests`, `-Djacoco.skip`, `-Dspotbugs.skip`, `-Dpmd.skip`, `-Ddependency-check.skip`.
  - **Blocks < 80% Test Coverage**: JaCoCo enforces **>= 80% Instruction and Branch coverage**.
  - **Blocks High / Critical Vulnerabilities**: OWASP Dependency-Check fails on **CVSS >= 7.0** (plus optional fast **Trivy** `HIGH,CRITICAL` & secret scanning).
  - **Blocks Low Code Quality**: PMD, Copy-Paste Detector (CPD), and SpotBugs + FindSecBugs enforce complexity, duplication, and SAST security thresholds.
  - **Closed-Loop Self-Correction**: When any gate fails, the hook feeds the exact error back into the AI agent so it writes missing tests, bumps vulnerable dependencies, or refactors complex code automatically before retrying.

---

## Repository Structure

```text
spring-boot-harness/
├── AGENTS.md                                  # Shared Clean Architecture & Harness contract (Antigravity / Codex)
├── CLAUDE.md                                  # Claude Code entrypoint referencing AGENTS.md
├── pom.xml                                    # Spring Boot 3.4, Java 21, Spotless, JaCoCo >=80%, PMD, SpotBugs, OWASP
├── .agents/                                   # GOOGLE ANTIGRAVITY HARNESS
│   ├── hooks.json                             # Lifecycle hooks (PostToolUse Spotless, PreToolUse Git gate, Stop gate)
│   ├── hooks/                                 # JSON stdin/stdout hook handlers
│   ├── skills/deliver/SKILL.md                # Multi-agent delivery skill
│   └── plugins/spring-boot-harness/           # Workspace plugin bundling the 5 specialist subagents
│       ├── plugin.json
│       └── agents/*.md
├── .claude/                                   # CLAUDE CODE HARNESS
│   ├── settings.json                          # Lifecycle hooks (PostToolUse, PreToolUse, Stop)
│   ├── hooks/git-gate.sh                      # Exit-code-2 self-correction gate
│   ├── commands/deliver.md                    # /deliver slash command
│   └── agents/*.md                            # 5 specialist subagents
├── .githooks/                                 # NATIVE GIT HOOKS (protects human CLI commits/pushes too)
│   ├── pre-commit                             # Format + PMD/CPD + SpotBugs/FindSecBugs + ArchUnit + >=80% JaCoCo
│   └── pre-push                               # Full './mvnw verify' (includes OWASP CVSS >= 7.0 CVE gate)
├── scripts/install-git-hooks.sh               # Activates versioned .githooks
└── src/
    ├── main/java/com/example/harness/
    │   ├── domain/                            # Pure Java 21 entities & ports (ZERO framework imports)
    │   ├── application/                       # Use cases & transaction boundaries
    │   ├── infrastructure/                    # JPA adapters (@Version locking), Spring Security, Clock config
    │   └── presentation/rest/                 # REST controllers, @Valid record DTOs, RFC 7807 ProblemDetail
    └── test/java/com/example/harness/
        ├── CleanArchTest.java                 # ArchUnit Clean Architecture gate
        ├── domain/model/OrderDomainUnitTest.java
        ├── application/OrderUseCaseUnitTest.java
        ├── infrastructure/persistence/JpaOrderRepositoryAdapterDataJpaTest.java
        └── presentation/rest/OrderControllerSliceTest.java
```

---

## Prerequisites

- **JDK 21+** (e.g., `brew install openjdk@21` or via SDKMAN `sdk install java 21.0.5-tem`)
- **Git 2.30+**
- **Python 3** (used by JSON hook parsers; pre-installed on macOS/Linux)
- *(Optional)* **Docker** (when adding Testcontainers PostgreSQL integration tests)
- *(Optional)* **Trivy CLI** (`brew install trivy`) for instant pre-commit vulnerability and secret scanning alongside OWASP Dependency-Check

*(No global Maven installation is required—`./mvnw` downloads Apache Maven 3.9.9 automatically on first run.)*

---

## Quick Start & How to Use

### 1. Activate Native Git Hooks
Run once after cloning:

```bash
./scripts/install-git-hooks.sh
```

### 2. Run the Quality, Architecture, Coverage & Security Gates Manually

```bash
# Auto-format all Java files (Google Java Format AOSP)
./mvnw spotless:apply

# Fast Pre-Commit Gate (Format + PMD/CPD + Unit/Slice/ArchUnit Tests + >=80% JaCoCo + SpotBugs/FindSecBugs)
./mvnw spotless:check pmd:check pmd:cpd-check test jacoco:report jacoco:check spotbugs:check

# Full Pre-Push Verification (adds OWASP Dependency-Check failing on CVSS >= 7.0)
./mvnw verify
```

### 3. Using with Google Antigravity
1. Set this folder (`spring-boot-harness`) as your **active workspace** in Antigravity.
2. Antigravity automatically discovers:
   - `AGENTS.md` rules
   - `.agents/hooks.json` lifecycle hooks
   - `.agents/skills/deliver/SKILL.md` workflow skill
   - `.agents/plugins/spring-boot-harness/agents/*.md` subagents
3. Ask Antigravity to build a feature using the delivery harness, for example:
   > *"Use the `deliver` skill to add idempotent order refund processing with partial refund rules."*

### 4. Using with Claude Code
1. Open Claude Code in the repository root (`claude`).
2. Run the multi-agent pipeline via slash command:
   ```text
   /deliver Add idempotent order refund processing with partial refund rules
   ```
3. You can also invoke individual specialists directly (e.g., *"Ask `tradeoff-architect` to compare outbox pattern vs synchronous REST here"*, or *"Run `security-reviewer` and `bug-hunter` on my uncommitted changes"*).

---

## Em Português: Engenharia de Orquestração e Controle

Em português, **Harness Engineering** traduz-se funcionalmente como **Engenharia de Orquestração e Controle** *(ou Engenharia de Execução e Controle)* — a camada operacional ao redor do modelo de IA (`Agente = Modelo + Arcabouço`) que combina:

1. **Orquestração / Execução**: Dá mãos, ferramentas, subagentes especializados e ciclos iterativos ao modelo.
2. **Controle**: Impõe limites de segurança, formatação determinística (Spotless), validação arquitetural (ArchUnit), cobertura mínima de 80% (JaCoCo), qualidade estática (PMD/SpotBugs) e bloqueio de vulnerabilidades altas/críticas (OWASP `CVSS >= 7.0` / Trivy).

![Engenharia de Orquestração e Controle](docs/images/engenharia-orquestracao-controle-pt.jpg)
