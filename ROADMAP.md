# Roadmap

P0 review complete with blockers. P1 complete. P2–P10 pending. Complete one phase per task. Requirements refer to SPEC.md.

- [x] P0 — Feasibility review, 2026-12-30. [Official sources, limits and manual checks](docs/FEASIBILITY.md). Spotify reads and YouTube playlist operations documented. No live OAuth, account reads or writes. Resolve permission for standalone long-term JSON/XLSX exports, Liked Songs and cross-service metadata transfer (including search) before enabling those operations. Synthetic backup fixtures can proceed independently. P5 blocked pending consented YouTube Music visibility/playback tests and a decision on order, duplicates and provider restrictions.
- [x] P1 — Setup, 2026-12-30. Single module, Java 21 toolchain, Gradle 8.14.3 wrapper and Kotlin DSL, package skeleton, JUnit 5 and .gitignore. On macOS arm64 with temporary Temurin 21, targeted JavaToolchainTest and `./gradlew clean build` passed (1 test, 0 failures, 0 skipped). GitHub Actions matrix configured for Linux, macOS and Windows. Hosted runs unverified.
- [ ] P2 — Core. Models, ports, use case boundaries and fixtures. Gate: validation/order/duplicate tests.
- [ ] P3 — Spotify (S1). Gate: mocked OAuth/session, ownership filtering, pagination and error tests; optional consented live read.
- [ ] P4 — Backup/export (S2–S3). Gate: round-trip JSON and XLSX fixture tests; usable local backup workflow.
- [ ] P5 — YouTube adapter (S4). Requires P0 decision. Gate: mocked contract tests and separately documented consented live validation status.
- [ ] P6 — Matching (S5). Gate: deterministic fixture tests including versions and ambiguity.
- [ ] P7 — Transfer engine (S5). Gate: dry run, resume, uncertain writes, duplicate preservation and reports tested.
- [ ] P8 — CLI (S6). Gate: documented commands and end-to-end mocked scenarios; minimal CLI may be introduced earlier for backup testing.
- [ ] P9 — Release (S7). Gate: runnable distribution, cross-platform CI evidence, known limitations and user guide.
- [ ] P10 — Desktop UI. JavaFX wizard, design tokens, accessible keyboard navigation, background tasks/cancellation, same use cases. Gate: UI smoke tests and packaging plan; no new provider logic in controllers.
