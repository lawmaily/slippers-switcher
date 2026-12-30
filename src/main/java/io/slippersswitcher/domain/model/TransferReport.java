package io.slippersswitcher.domain.model;

import java.util.List;
import java.util.Objects;

import static io.slippersswitcher.domain.model.ModelValidation.requireText;
import static io.slippersswitcher.domain.model.ModelValidation.requireUniqueIds;

/** Results and resumable progress, keyed by source playlist and entry occurrence ids. */
public record TransferReport(String planId, List<PlaylistResult> playlists) {
    public enum Status { TRANSFERRED, SKIPPED, FAILED, AMBIGUOUS, PENDING, UNCERTAIN }

    public TransferReport {
        requireText(planId, "Transfer plan id");
        playlists = List.copyOf(playlists);
        requireUniqueIds(playlists, PlaylistResult::sourcePlaylistId, "Playlist ids within a report");
    }

    public long count(Status status) {
        Objects.requireNonNull(status, "status");
        return playlists.stream()
                .flatMap(playlist -> playlist.entries().stream())
                .filter(entry -> entry.status() == status)
                .count();
    }

    public record PlaylistResult(String sourcePlaylistId, String destinationPlaylistId, List<EntryResult> entries) {
        public PlaylistResult {
            requireText(sourcePlaylistId, "Source playlist id");
            if (destinationPlaylistId != null) {
                requireText(destinationPlaylistId, "Destination playlist id");
            }
            entries = List.copyOf(entries);
            requireUniqueIds(entries, EntryResult::sourceEntryId, "Entry ids within a playlist result");
            if (destinationPlaylistId == null && entries.stream().anyMatch(entry -> entry.status() == Status.TRANSFERRED)) {
                throw new IllegalArgumentException("Transferred entries need a destination playlist id");
            }
        }
    }

    public record EntryResult(String sourceEntryId, Status status, String destinationEntryId, String reason) {
        public EntryResult {
            requireText(sourceEntryId, "Source entry id");
            Objects.requireNonNull(status, "Transfer status");
            if (status == Status.TRANSFERRED || destinationEntryId != null) {
                requireText(destinationEntryId, "Destination entry id");
            }
            if (reason != null || (status != Status.TRANSFERRED && status != Status.PENDING)) {
                requireText(reason, "Transfer status reason");
            }
        }
    }
}
