package io.slippersswitcher.domain.model;

import java.util.List;

/** Unreported metadata is null; an empty artist list is distinct from an unreported list. */
public record Track(String title, List<String> artists, String album, Long durationMs,
                    String isrc, String sourceId, String sourceUrl) {
    public Track {
        if (artists != null) {
            artists = List.copyOf(artists);
        }
        if (durationMs != null && durationMs < 0) {
            throw new IllegalArgumentException("Track duration must not be negative");
        }
    }
}
