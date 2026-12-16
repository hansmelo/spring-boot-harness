# Spring Boot AI Harness (`spring-boot-harness`)

> **Agent = Model + Harness** (*Engenharia de Orquestração e Controle*)

A production-ready, **unhobbled** **Harness Engineering** blueprint for developing **Java 21 + Spring Boot 4.2+** applications with **Clean Architecture**, **Spring Security**, **>= 80% test coverage**, and **zero High/Critical vulnerabilities**—compatible out of the box with **Google Antigravity**, **Claude Code**, **native Git hooks**, and **GitHub Actions CI**.

![Harness Engineering — Orchestration & Control](docs/images/harness-engineering-en.jpg)

---

## Philosophy: An "Unhobbled" Agent Harness

Inspired by Lance Martin's playbook, [**Unhobbling Agent Harnesses**](https://claude.dev/blog/unhobbling-agent-harnesses/), this template avoids the heavy scaffolding, rigid procedural micro-management, and redundant LLM oversight loops originally invented to patch older, weaker models.

Frontier models work best when treated like competent engineers: given **clear invariants, broad autonomy over execution order, and fast, objective deterministic verification at real state-transition boundaries**.

| Legacy "Hobbled" Anti-Pattern | Cost / Latency Penalty | Unhobbled Design in This Repo |
| :--- | :--- | :--- |
| **Per-tool-call LLM reviewers** | ~89% higher token cost, 0% accuracy gain | **Zero per-step LLM reviewers.** Verification uses deterministic compilers, ArchUnit, JaCoCo, SpotBugs, PMD, and Trivy. |
| **Mandatory "org-chart" subagent routing** (e.g., 5 siloed subagents for every task) | ~55% higher cost from duplicated codebase searches | **Zero-handoff `spring-boot-checklist` skill** for routine work + **1 optional `adversarial-reviewer` subagent** invoked dynamically only on complex or security-sensitive diffs. |
| **Mid-loop JVM hooks** (`spotless` on every file edit; 16s Maven suite on every chat `Stop`) | Multi-second drag per tool call; blocks read-only Q&A turns | **End-of-run boundary gates only.** Hooks fire exclusively on `git commit`, `git push`, and CI—leaving intermediate exploration fast and friction-free. |
| **Bloated prompts & all-caps boosters** (`CRITICAL!`, rigid step-by-step coding order) | Context dilution & uncalibrated effort signals | **Compact 25-line `AGENTS.md`** stating *what* invariants hold (not *which file to write first*), backed by code-level ArchUnit tests. |

---

## The Two Pillars in Practice

### 1. Thin, Flexible Orchestration *(Hands, tools, and dynamic capabilities)*
- **Main Agent Autonomy**: The primary model chooses its own path (TDD, domain-first, or vertical slice) using a concise 25-line [`AGENTS.md`](AGENTS.md) contract.
- **Zero-Handoff Domain Skill (`spring-boot-checklist`)**: Progressive-disclosure checklist loaded on demand inside the main agent's context covering architectural trade-off breakpoints, `@Transactional` proxy/connection-holding pitfalls, JPA N+1 & `@Version` optimistic locking, IDOR tenant scoping, and Spring Boot 4.2 slice testing.
- **Optional Fresh-Context `adversarial-reviewer` Subagent**: Read-only reviewer invoked dynamically on large or security-critical diffs to audit semantic risks that compilers and linters cannot see (IDOR/BOLA, transaction boundaries, concurrency, and failure modes)—without re-checking style or formatting.

### 2. Hard Deterministic Control *(End-of-run boundary gates)*
Enforced identically at `git commit` / `git push` across **Antigravity** (`.agents/hooks.json`), **Claude Code** (`.claude/settings.json`), **native Git hooks** (`.githooks/`), and **GitHub Actions** (`.github/workflows/harness-ci.yml`):
- **Blocks bypass flags**: Forbids `--no-verify`, `-DskipTests`, `-Djacoco.skip`, `-Dspotbugs.skip`, `-Dpmd.skip`, `-Ddependency-check.skip`.
- **Clean Architecture Gate**: **ArchUnit** (`CleanArchTest`) fails the build if `domain` imports Spring/JPA/Jackson or if `presentation` accesses `infrastructure` directly.
- **Auto-Formatting**: **Spotless** (`google-java-format` AOSP) enforces uniform Java formatting.
- **>= 80% Test Coverage**: **JaCoCo** enforces **>= 80% Instruction and Branch coverage**.
- **Static Quality & SAST**: **PMD**, **Copy-Paste Detector (CPD)**, and **SpotBugs + FindSecBugs** catch complexity, duplication, and security flaws.
- **Zero High / Critical Vulnerabilities**: **Trivy** (`HIGH,CRITICAL` + secret scanning) and **OWASP Dependency-Check** (`CVSS >= 7.0`) block vulnerable dependencies before code ships.

---

## Repository Structure

```text
spring-boot-harness/
├── AGENTS.md                                  # Compact 25-line architecture & completion contract
├── CLAUDE.md                                  # Claude Code entrypoint referencing AGENTS.md
├── pom.xml                                    # Spring Boot 4.2, Java 21, Spotless, JaCoCo >=80%, PMD, SpotBugs, OWASP
├── .github/workflows/harness-ci.yml           # CI gate: Maven Verify + Trivy HIGH/CRITICAL CVE & secret scan
├── .agents/                                   # GOOGLE ANTIGRAVITY HARNESS
│   ├── hooks.json                             # PreToolUse boundary gate on git commit / git push
│   ├── hooks/pre-command-gate.sh              # Blocks bypass flags & feeds gate failures back as JSON
│   ├── skills/spring-boot-checklist/SKILL.md  # On-demand, zero-handoff Spring Boot 4.2 checklist
│   └── plugins/spring-boot-harness/           # Workspace plugin exposing optional adversarial-reviewer
│       ├── plugin.json
│       └── agents/adversarial-reviewer.md
├── .claude/                                   # CLAUDE CODE HARNESS
│   ├── settings.json                          # PreToolUse boundary gate on Bash (git commit / git push)
│   ├── hooks/git-gate.sh                      # Exit-code-2 self-correction gate
│   ├── skills/spring-boot-checklist/SKILL.md  # On-demand, zero-handoff Spring Boot 4.2 checklist
│   └── agents/adversarial-reviewer.md         # Optional fresh-context semantic & security reviewer
├── .githooks/                                 # NATIVE GIT HOOKS (protects human CLI commits/pushes too)
│   ├── pre-commit                             # Spotless + PMD/CPD + SpotBugs/FindSecBugs + ArchUnit + >=80% JaCoCo
│   └── pre-push                               # Full './mvnw verify'
├── scripts/install-git-hooks.sh               # Activates versioned .githooks
└── src/
    ├── main/java/com/example/harness/
    │   ├── domain/                            # Pure Java 21 entities & ports (zero framework imports)
    │   ├── application/                       # Use cases & @Transactional boundaries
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

- **JDK 21+** (e.g., `brew install openjdk@21` or SDKMAN `sdk install java 21.0.5-tem`)
- **Git 2.30+** and **Python 3** (used by JSON hook parsers; pre-installed on macOS/Linux)
- *(Optional)* **Docker** (for Testcontainers PostgreSQL integration tests)
- *(Optional)* **Trivy CLI** (`brew install trivy`) for local pre-commit CVE & secret scanning matching GitHub Actions CI

*(No global Maven installation is required—`./mvnw` downloads Apache Maven 3.9.9 automatically on first run.)*

---

## Quick Start & How to Use

### 1. Activate Native Git Hooks
Run once after cloning:

```bash
./scripts/install-git-hooks.sh
```

### 2. Run Deterministic Verification Manually

```bash
# Auto-format Java sources (Google Java Format AOSP)
./mvnw spotless:apply

# Full verification (Spotless, PMD/CPD, Unit/Slice/ArchUnit tests, >=80% JaCoCo, SpotBugs/FindSecBugs)
./mvnw verify
```

### 3. Using with Google Antigravity or Claude Code
Open the repository as your active workspace in **Antigravity** or run `claude` in the repository root:
- **Routine features & bugfixes**: Ask directly (e.g., *"Add partial order refund support with idempotency keys"*). The agent works without mid-loop hook drag, consults `spring-boot-checklist` on demand, and automatically self-corrects against the deterministic gate when committing.
- **High-stakes or security-sensitive diffs**: Ask for an independent second pass (e.g., *"Run `adversarial-reviewer` on the uncommitted diff before committing"*).

---

## Em Português: Engenharia de Orquestração e Controle

Em português, **Harness Engineering** traduz-se funcionalmente como **Engenharia de Orquestração e Controle** *(ou Engenharia de Execução e Controle)* — a camada operacional ao redor do modelo de IA (`Agente = Modelo + Arcabouço`) que combina:

1. **Orquestração Enxuta (*Unhobbled*)**: Dá autonomia, ferramentas e *checklists* sob demanda ao modelo sem microgerenciar cada passo nem multiplicar custos com subagentes redundantes.
2. **Controle Determinístico nas Fronteiras**: Impõe validação física de Clean Architecture (ArchUnit), formatação (Spotless), cobertura mínima de 80% (JaCoCo), qualidade estática/SAST (PMD + SpotBugs/FindSecBugs) e bloqueio de vulnerabilidades altas/críticas (Trivy / OWASP `CVSS >= 7.0`) no momento do `commit`, `push` e CI.

![Engenharia de Orquestração e Controle](docs/images/engenharia-orquestracao-controle-pt.jpg)
