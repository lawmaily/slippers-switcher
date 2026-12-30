package io.slippersswitcher.domain.model;

import java.time.Instant;
import java.util.List;
import java.util.Objects;

import static io.slippersswitcher.domain.model.ModelValidation.requireText;
import static io.slippersswitcher.domain.model.ModelValidation.requireUniqueIds;

public record MusicCollection(int schemaVersion, String source, Instant exportedAt,
                              List<Playlist> playlists, List<SourceWarning> warnings) {
    public static final int CURRENT_SCHEMA_VERSION = 1;

    public MusicCollection {
        if (schemaVersion != CURRENT_SCHEMA_VERSION) {
            throw new IllegalArgumentException("Unsupported collection schema version: " + schemaVersion);
        }
        requireText(source, "Collection source");
        Objects.requireNonNull(exportedAt, "Export timestamp");
        playlists = List.copyOf(playlists);
        requireUniqueIds(playlists, Playlist::id, "Playlist ids within a collection");
        warnings = List.copyOf(warnings);
    }

    /** A collection-level issue, optionally tied to a playlist that may be absent from the result. */
    public record SourceWarning(String playlistId, String reason) {
        public SourceWarning {
            if (playlistId != null) {
                requireText(playlistId, "Warning playlist id");
            }
            requireText(reason, "Warning reason");
        }
    }
}
