# Agent instructions

- Read README.md and ROADMAP.md, then only the relevant sections of SPEC.md and docs/ARCHITECTURE.md. Read docs/DESIGN.md only for UI/branding tasks. Do not reread unchanged files unnecessarily.
- Implement one requested phase at a time. Stop at its acceptance gate; do not implement later phases speculatively. For ambiguous consequential decisions, report options and ask; choose simple reversible defaults otherwise.
- Java 21 only for application code. Gradle wrapper, Kotlin DSL, one module initially. No Spring, database, server, Python bridge or new dependencies without a concrete need.
- Keep domain/application independent of provider DTOs, filesystem formats and UI. Use constructor injection, immutable records where suitable, explicit errors and small interfaces. Avoid speculative abstractions.
- Inspect existing code before editing; preserve unrelated changes. Prefer focused searches and diffs over dumping files or logs. Do not generate duplicate documentation or narrate routine operations. Run targeted tests during iteration and the full suite at phase completion. Do not weaken tests to make them pass.
- Keep OAuth tokens in session memory only. Never persist credentials. Never commit credentials, tokens, cookies, personal exports or live API responses. Redact logs. Never request passwords. No live writes to user accounts without explicit approval; use mocks by default. Do not bypass provider restrictions. Check docs/FEASIBILITY.md before provider work. Product decisions do not establish provider approval.
- Update ROADMAP.md with concise evidence, status and unresolved blockers; keep decisions in the relevant existing document. Do not invent test results. Final report: changes, tests, blockers, next phase (brief).
- If a provider API cannot meet a requirement, document the gap; do not silently substitute an unofficial integration or claim success.
