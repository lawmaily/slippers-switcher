package io.slippersswitcher.domain.model;

import java.util.List;
import java.util.Objects;

import static io.slippersswitcher.domain.model.ModelValidation.requireText;
import static io.slippersswitcher.domain.model.ModelValidation.requireUniqueIds;

public record MatchDecision(Status status, List<TrackCandidate> candidates, String reason) {
    public enum Status { MATCHED, AMBIGUOUS, NO_MATCH, SKIPPED }

    public MatchDecision {
        Objects.requireNonNull(status, "status");
        candidates = List.copyOf(candidates);
        requireUniqueIds(candidates, TrackCandidate::destinationTrackId, "Candidate ids within a decision");
        switch (status) {
            case MATCHED -> {
                if (candidates.size() != 1) {
                    throw new IllegalArgumentException("A confirmed match must select exactly one candidate");
                }
            }
            case AMBIGUOUS -> {
                if (candidates.isEmpty()) {
                    throw new IllegalArgumentException("An ambiguous decision must include candidates for review");
                }
            }
            case NO_MATCH, SKIPPED -> {
                if (!candidates.isEmpty()) {
                    throw new IllegalArgumentException("A no-match or skipped decision must not select candidates");
                }
            }
        }
        if (status != Status.MATCHED || reason != null) {
            requireText(reason, "Match decision reason");
        }
    }
}
