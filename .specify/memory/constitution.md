<!--
Sync Impact Report
Version change: 0.0.0 -> 1.0.0
Modified principles:
- Template Principle 1 -> I. Security and Privacy by Default
- Template Principle 2 -> II. Hexagonal Clean Architecture
- Template Principle 3 -> III. Test-First Delivery (Non-Negotiable)
- Template Principle 4 -> IV. Approved Technology Stack Only
- Template Principle 5 -> V. Branch and Delivery Hygiene
Added sections:
- Product Constraints
- Delivery Workflow
Removed sections:
- None
Templates requiring updates:
- ✅ d:\Proyectos\CyberBlink\cyberblink\.specify\templates\plan-template.md
- ✅ d:\Proyectos\CyberBlink\cyberblink\.specify\templates\spec-template.md
- ✅ d:\Proyectos\CyberBlink\cyberblink\.specify\templates\tasks-template.md
- ✅ d:\Proyectos\CyberBlink\cyberblink\.github\agents\speckit.tasks.agent.md
- ⚠ pending d:\Proyectos\CyberBlink\cyberblink\.specify\templates\commands\*.md (directory not present)
Follow-up TODOs:
- None
-->

# CyberBlink Constitution

## Core Principles

### I. Security and Privacy by Default
CyberBlink MUST treat every payload as sensitive from creation through destruction.
Content MUST be encrypted while stored or processed by the service, decryption MUST only be
possible for the intended addressee through the authorized access link, and every feature that
touches content lifecycle MUST define how one-time access and post-access destruction are
enforced. Rationale: the product promise is confidential, self-destructing sharing, so security
failures are product failures.

### II. Hexagonal Clean Architecture
All medium and major changes MUST preserve hexagonal clean architecture boundaries.
Domain rules and use cases MUST remain framework-independent, adapters MUST isolate HTTP,
persistence, cryptography, and UI concerns, and dependencies MUST point inward toward the
domain. Features that bypass ports and adapters or mix business rules into controllers,
entities, repositories, or frontend components MUST be rejected unless the constitution is
amended first. Rationale: CyberBlink needs replaceable infrastructure and testable domain
behavior around encryption and destruction policies.

### III. Test-First Delivery (Non-Negotiable)
TDD is mandatory for every bugfix and every medium or major change. Work MUST begin with a
test that reproduces the defect or captures the desired behavior, that test MUST fail before
implementation, and only then may production code be added to make the test pass. Small,
purely mechanical edits MAY skip new tests only when they do not change behavior; that
exception MUST be justified in the plan or task notes. Rationale: the application combines
security-sensitive logic with destructive behavior, so regression risk must be surfaced before
implementation.

### IV. Approved Technology Stack Only
CyberBlink frontend work MUST use Vue.js with Vite and Tailwind CSS. Backend work MUST use
Java 25, Spring Boot 4.x, JPA for database access, and BouncyCastle for cryptographic
operations. Equivalent replacements, parallel frameworks, or architecture drift MUST not be
introduced without an explicit constitution amendment. Rationale: stack standardization reduces
integration risk and keeps planning, onboarding, and maintenance coherent.

### V. Branch and Delivery Hygiene
No new feature may start until the current branch state is pushed, and every new feature MUST
be developed on its own feature branch. Plans, tasks, and reviews MUST verify branch isolation
before implementation begins. Work started directly on shared branches or on top of unpushed
local-only state is non-compliant. Rationale: feature isolation is required to keep the
specification workflow auditable and to prevent hidden divergence during rapid iteration.

## Product Constraints

- CyberBlink exists to share content that self-destructs after the recipient accesses it.
- Specifications and plans MUST explicitly identify the content lifecycle, one-time access
	behavior, destruction trigger, and failure handling for replay attempts, expired links,
	invalid recipients, and cryptographic errors.
- Backend planning MUST treat encryption, key handling, and destruction semantics as first-class
	requirements rather than incidental implementation details.
- When a feature spans UI and API, the preferred project structure is `frontend/` for the
	Vue/Vite/Tailwind application and `backend/` for the Java/Spring Boot application, with ports
	and adapters kept explicit in the backend.

## Delivery Workflow

- Every plan MUST include a Constitution Check that verifies stack compliance, hexagonal
	boundaries, TDD scope, and branch hygiene before research or design proceed.
- Every specification MUST capture security-sensitive edge cases around unauthorized access,
	replay, expiration, destruction timing, and decryptability.
- Every task list for applicable work MUST include test tasks that are executed before
	implementation tasks and MUST make architecture work visible when new adapters, ports, or
	use cases are introduced.
- Reviews and implementation checkpoints MUST reject work that adds behavior before failing tests
	exist or that introduces framework coupling inside the domain.

## Governance

This constitution supersedes conflicting local conventions for CyberBlink. Amendments require a
documented update to `.specify/memory/constitution.md`, an explanation of the impact on existing
templates or workflows, and a semantic version update using these rules: MAJOR for incompatible
principle changes or removals, MINOR for new principles or materially expanded governance,
PATCH for wording-only clarifications. Compliance reviews MUST happen during planning, task
generation, implementation, and review. Any deviation from a MUST statement is a blocking issue
until corrected or the constitution is explicitly amended.

**Version**: 1.0.0 | **Ratified**: 2026-03-31 | **Last Amended**: 2026-03-31
