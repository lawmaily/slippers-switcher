# Product specification

## Scope
The local CLI backs up user-owned Spotify playlists to versioned JSON, exports XLSX and supports migration from an existing backup. YouTube Music transfer depends on provider clearance and compatibility testing. Desktop GUI follows MVP. CSV, other providers and account deletion are out of scope.

Process only metadata needed for user-requested backup and migration. No backend, database, telemetry, background synchronization, audio downloads, scraping or catalog harvesting. The open questions in docs/FEASIBILITY.md block standalone long-term Web API exports, Liked Songs and cross-service metadata transfer until resolved, including search during dry runs.

## S1 — Spotify source
Spotify Web API is the primary read-only source. Paginate playlists and fetch entries only after verifying that owner.id matches the authenticated user ID from GET /me. Skip mismatches and report unverifiable ownership. Include paginated Liked Songs as a synthetic playlist only when requested and allowed by both granted permissions and provider policy. Spotify Data Archive is a potential fallback outside MVP. Preserve names, descriptions, source IDs, order and intentional duplicates. Preserve empty playlists. Capture title, artists, album, duration in ms, ISRC, source URL/ID when available. Record unavailable/local/non-music items and inaccessible playlists as explicit warnings; never silently drop them. Handle expiry, cancellation, 429/Retry-After and bounded retries for transient errors. Document actual API access limitations.

## S2 — Portable backup
Versioned UTF-8 JSON, independent of source availability after extraction. Collection includes schema version, source, export timestamp, playlists and ordered entries. Nullable unavailable metadata; entry status/reason for unavailable items. Validate input, reject unsupported schema versions clearly, write atomically where possible, avoid silent overwrite. Never include credentials. Allow export and migration from a validated existing JSON backup without Spotify access. Imported data remains subject to the same usage restrictions.

## S3 — Human-readable export
XLSX: one sheet per playlist, one row per track/entry; columns Position, Title, Artists, Album, DurationMs, ISRC, SourceId, SourceUrl, Status, Reason. Sanitize and uniquely resolve sheet names (31-character limit); include a manifest sheet mapping names/IDs/descriptions. Preserve Unicode, order, duplicates and empty playlists. Use literal string cells for untrusted text to prevent spreadsheet formula injection. JSON remains lossless canonical backup. Test special characters, collisions and empty playlists.

## S4 — YouTube Music destination
Prefer the official YouTube Data API. Before P5, validate permitted auth, search, playlist creation, insertion and actual visibility and playback in YouTube Music. Resolve limitations on order and duplicates before proceeding. Create private playlists by default; preserve order and intentional duplicates where supported. Report limitations. Never delete or overwrite existing playlists automatically.

## S5 — Matching and transfer
Normalize Unicode/case/spacing; compare title, artists, album and duration, use ISRC only if available on both sides. Penalize mismatched live/remix/cover/version markers. Rank candidates deterministically. High confidence auto-match; ambiguous candidates require review or skip; no match reported. Calibrate thresholds using fixtures, not arbitrary claims of accuracy. Dry run produces a plan without remote writes. Persist per-entry progress and destination IDs locally; reconcile uncertain writes before retry, stop for review if reconciliation is impossible. Re-running the same transfer must not create accidental duplicates; preserve source duplicates by entry identity. Report matched, skipped, failed, ambiguous and pending counts and reasons. Respect quotas and cancellation. Save backup before direct transfer.

## S6 — CLI and safety
Commands (proposed): backup --source spotify --output PATH; export BACKUP --format xlsx --output PATH; restore BACKUP --to youtube-music --dry-run; restore BACKUP --to youtube-music --apply; transfer --from spotify --to youtube-music --apply. Explicit apply required for remote writes. Provide help, progress, meaningful exit codes, clear auth errors and resumable transfer. Use OS-independent paths, UTF-8, no shell dependency. Use OAuth 2.0 Authorization Code with PKCE and minimum required scopes. Authenticate anew in each session that accesses an account. Keep access and refresh tokens in memory only. Never persist credentials. Document revocation. No secrets in command arguments or logs.

## S7 — Acceptance
Mocked end-to-end backup/export/restore tests; fixtures for pagination, rate limits, auth failure, ambiguous matches, duplicates, interruption and uncertain writes. CI on Windows/macOS/Linux. Manual live smoke test only with consent and test playlist; report unverified behavior. GUI later uses the same use cases, never provider APIs directly.
