# Design direction

Brand: Slippers Switcher; wordmark `slippers switcher.`. Two slippers, one with music note, one with transfer arrows. Provisional SVG in assets/branding/logo.svg. Friendly, minimal, cozy, not a technical dashboard.

Palette (original green direction): Cream #F5F2E9 (background), Sage #A8BFA3 (accent), Forest #30483C (primary buttons/text), Peach #E5B99D (secondary accent), Charcoal #252824 (body). White cards. Provider colors only for provider identification. Use contrast-checked text; do not use sage as small text on cream. Rounded cards, generous spacing, restrained decoration. Prefer system sans or Inter/Manrope if licensed and bundled appropriately.

Desktop flow: Connect (source and destination) -> Select (playlists, counts, select all) -> Review (dry run, ambiguity, destination and output path) -> Transfer (progress, cancel) -> Results (counts, failures, report). Backup-only path offers JSON backup and XLSX export and needs no destination account. Settings/backups may follow. English UI initially (proposed); keep strings externalizable. No fake connected/success states. Keyboard navigation, visible focus, accessible labels; never block JavaFX UI thread with network calls.

Copy: “Make yourself at home.” / “Different platforms. Same soundtrack.” / “Save now. Switch later.”

JavaFX is a later phase; no GUI dependencies needed for CLI MVP.
