package io.slippersswitcher.domain.model;

import java.util.Objects;

import static io.slippersswitcher.domain.model.ModelValidation.requireText;

/** The id identifies the occurrence within a playlist, not the underlying track. */
public record PlaylistEntry(String id, int position, Track track, Status status, String reason) {
    public enum Status { AVAILABLE, UNAVAILABLE, LOCAL, NON_MUSIC }

    public PlaylistEntry {
        requireText(id, "Entry id");
        if (position < 1) {
            throw new IllegalArgumentException("Entry position must be positive");
        }
        Objects.requireNonNull(status, "status");
        if (status == Status.AVAILABLE) {
            Objects.requireNonNull(track, "Available entry track");
            if (reason != null) {
                throw new IllegalArgumentException("An available entry must not have a reason");
            }
        } else {
            requireText(reason, "Entry status reason");
        }
    }
}
