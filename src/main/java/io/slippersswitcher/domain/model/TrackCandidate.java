package io.slippersswitcher.domain.model;

import java.util.Objects;

import static io.slippersswitcher.domain.model.ModelValidation.requireText;

public record TrackCandidate(String destinationTrackId, Track track) {
    public TrackCandidate {
        requireText(destinationTrackId, "Destination track id");
        Objects.requireNonNull(track, "Candidate track");
    }
}
