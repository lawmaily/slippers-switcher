# Architecture

Lightweight ports and adapters; one Gradle module initially, package root `io.slippersswitcher` (provisional). Dependency direction: CLI/JavaFX and infrastructure -> application/domain; domain has no provider or UI dependencies. Composition root wires adapters explicitly.

Packages: domain/model, domain/service, application/port, application/usecase, infrastructure/spotify, infrastructure/youtube, infrastructure/storage, infrastructure/export, infrastructure/auth, cli. Add gui only in desktop phase.

Models: MusicCollection, Playlist, PlaylistEntry, Track, TrackCandidate, MatchDecision, TransferPlan, TransferReport. PlaylistEntry carries stable identity/position separate from track identity so duplicates survive. Provider-specific DTOs stay inside adapters. Use nullable/optional fields deliberately and validate boundaries. JSON serialization DTOs may be separate from domain records.

Ports (conceptual, refine signatures during implementation): MusicSource.fetchCollection; MusicDestination.search/createPlaylist/addEntries/readPlaylist (capability limitations explicit); BackupStore.read/write; CollectionExporter.export; TransferStateStore.load/save. Application use cases orchestrate backup, export, plan and apply; matching is pure domain logic. Inject progress/cancellation and clock where needed; avoid a framework.

The Spotify adapter verifies ownership before loading entries. Auth adapters own session-only tokens and expose no credentials to domain or storage. A loopback OAuth callback exists only during login. User-selected JSON and XLSX files are separate from application-managed transfer state. Keep only the progress and identifiers needed for resume, subject to provider retention rules. Re-authenticate on resume in a new session.

Stack: Java 21, Gradle Kotlin DSL/wrapper, Java HttpClient, Jackson, Apache POI, Picocli, Apache Commons Text if needed, SLF4J/Logback, JUnit 5, Mockito/WireMock as needed. Pin compatible dependency versions when introduced. JavaFX/FXML/CSS, optionally AtlantaFX/Ikonli, only for GUI phase.

Distribution: runnable JAR with dependencies or Gradle application distribution; Java 21 runtime required initially. Later jpackage bundles runtime, built separately per target OS/architecture. GitHub Actions OS matrix. No platform-specific shell calls in application.
