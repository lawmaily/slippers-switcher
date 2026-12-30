package io.slippersswitcher.domain.model;

import java.util.List;
import java.util.Objects;

import static io.slippersswitcher.domain.model.ModelValidation.requireText;
import static io.slippersswitcher.domain.model.ModelValidation.requireUniqueIds;

/** Entries are stored in their original order, with contiguous one-based positions. */
public record Playlist(String id, String name, String description, List<PlaylistEntry> entries) {
    public Playlist {
        requireText(id, "Playlist id");
        Objects.requireNonNull(name, "Playlist name");
        entries = List.copyOf(entries);
        requireUniqueIds(entries, PlaylistEntry::id, "Entry ids within a playlist");
        for (int index = 0; index < entries.size(); index++) {
            if (entries.get(index).position() != index + 1) {
                throw new IllegalArgumentException("Entry positions must be contiguous and in playlist order");
            }
        }
    }
}
