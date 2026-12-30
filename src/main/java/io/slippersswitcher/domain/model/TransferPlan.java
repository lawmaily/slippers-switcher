package io.slippersswitcher.domain.model;

import java.util.List;
import java.util.Objects;

import static io.slippersswitcher.domain.model.ModelValidation.requireText;
import static io.slippersswitcher.domain.model.ModelValidation.requireUniqueIds;

/** A read-only plan; empty source playlists remain in the plan. */
public record TransferPlan(String id, List<PlaylistPlan> playlists) {
    public TransferPlan {
        requireText(id, "Transfer plan id");
        playlists = List.copyOf(playlists);
        requireUniqueIds(playlists, playlist -> playlist.source().id(), "Playlist ids within a plan");
    }

    public record PlaylistPlan(Playlist source, List<EntryDecision> decisions) {
        public PlaylistPlan {
            Objects.requireNonNull(source, "Source playlist");
            decisions = List.copyOf(decisions);
            if (decisions.size() != source.entries().size()) {
                throw new IllegalArgumentException("A playlist plan needs one decision per source entry");
            }
            for (int index = 0; index < decisions.size(); index++) {
                if (!source.entries().get(index).id().equals(decisions.get(index).sourceEntryId())) {
                    throw new IllegalArgumentException("Decisions must match the source entry ids in playlist order");
                }
            }
        }
    }

    public record EntryDecision(String sourceEntryId, MatchDecision match) {
        public EntryDecision {
            requireText(sourceEntryId, "Source entry id");
            Objects.requireNonNull(match, "Match decision");
        }
    }
}
