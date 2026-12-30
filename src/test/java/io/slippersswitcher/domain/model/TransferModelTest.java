package io.slippersswitcher.domain.model;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static io.slippersswitcher.domain.model.MatchDecision.Status.AMBIGUOUS;
import static io.slippersswitcher.domain.model.MatchDecision.Status.MATCHED;
import static io.slippersswitcher.domain.model.MatchDecision.Status.NO_MATCH;
import static io.slippersswitcher.domain.model.MatchDecision.Status.SKIPPED;
import static io.slippersswitcher.domain.model.TransferReport.Status.PENDING;
import static io.slippersswitcher.domain.model.TransferReport.Status.TRANSFERRED;
import static io.slippersswitcher.domain.model.TransferReport.Status.UNCERTAIN;
import static io.slippersswitcher.fixture.SyntheticCollections.withDuplicatesAndMissingEntries;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TransferModelTest {
    private final MusicCollection fixture = withDuplicatesAndMissingEntries();
    private final Playlist mixed = fixture.playlists().getFirst();
    private final Track track = mixed.entries().getFirst().track();
    private final TrackCandidate candidate = new TrackCandidate("destination-track", track);

    @Test
    void preservesReviewCandidateOrder() {
        var alternative = new TrackCandidate("alternate-track", track);
        var candidates = new ArrayList<>(List.of(candidate, alternative));
        var decision = new MatchDecision(AMBIGUOUS, candidates, "Needs review");
        Collections.reverse(candidates);
        assertEquals(List.of(candidate, alternative), decision.candidates());
        assertThrows(UnsupportedOperationException.class, () -> decision.candidates().clear());
    }

    @Test
    void rejectsInconsistentMatchDecisions() {
        assertThrows(IllegalArgumentException.class, () -> new MatchDecision(MATCHED, List.of(), null));
        assertThrows(IllegalArgumentException.class, () -> new MatchDecision(AMBIGUOUS, List.of(), "Needs review"));
        assertThrows(IllegalArgumentException.class,
                () -> new MatchDecision(AMBIGUOUS, List.of(candidate, candidate), "Needs review"));
        assertThrows(IllegalArgumentException.class, () -> new MatchDecision(NO_MATCH, List.of(candidate), "No match"));
        assertThrows(IllegalArgumentException.class, () -> new MatchDecision(SKIPPED, List.of(), null));
    }

    @Test
    void plansRepeatedTracksByOccurrenceAndKeepsEmptyPlaylists() {
        var decisions = new ArrayList<>(decisionsForMixedPlaylist());
        var plan = new TransferPlan("plan", List.of(new TransferPlan.PlaylistPlan(mixed, decisions),
                new TransferPlan.PlaylistPlan(fixture.playlists().getLast(), List.of())));
        decisions.clear();

        var planned = plan.playlists().getFirst().decisions();
        assertEquals(List.of("entry-z", "entry-y", "entry-x", "entry-w", "entry-v"),
                planned.stream().map(TransferPlan.EntryDecision::sourceEntryId).toList());
        assertEquals(List.of(candidate), planned.getFirst().match().candidates());
        assertEquals(List.of(candidate), planned.get(2).match().candidates());
        assertEquals(SKIPPED, planned.get(1).match().status());
        assertTrue(plan.playlists().getLast().decisions().isEmpty());
    }

    @Test
    void rejectsMissingOrMisorderedDecisions() {
        var decisions = new ArrayList<>(decisionsForMixedPlaylist());
        Collections.swap(decisions, 0, 2);
        assertThrows(IllegalArgumentException.class, () -> new TransferPlan.PlaylistPlan(mixed, decisions));
        assertThrows(IllegalArgumentException.class, () -> new TransferPlan.PlaylistPlan(mixed, List.of()));
    }

    @Test
    void reportsOccurrenceCountsAndDistinguishesUncertainWritesFromPending() {
        var written = new TransferReport.EntryResult("entry-z", TRANSFERRED, "remote-item-1", null);
        var repeat = new TransferReport.EntryResult("entry-x", TRANSFERRED, "remote-item-2", null);
        var uncertain = new TransferReport.EntryResult("entry-w", UNCERTAIN, null, "Awaiting read-back");
        var pending = new TransferReport.EntryResult("entry-v", PENDING, null, null);
        var report = new TransferReport("plan", List.of(new TransferReport.PlaylistResult(mixed.id(),
                "destination-playlist", List.of(written, repeat, uncertain, pending))));

        assertEquals(2, report.count(TRANSFERRED));
        assertEquals(1, report.count(UNCERTAIN));
        assertEquals(1, report.count(PENDING));
        assertEquals(List.of(written, repeat, uncertain, pending), report.playlists().getFirst().entries());
    }

    @Test
    void rejectsConfirmedWritesWithoutDestinationIdsAndDuplicateResults() {
        assertThrows(IllegalArgumentException.class,
                () -> new TransferReport.EntryResult("entry-z", TRANSFERRED, null, null));
        var written = new TransferReport.EntryResult("entry-z", TRANSFERRED, "remote-item-1", null);
        assertThrows(IllegalArgumentException.class,
                () -> new TransferReport.PlaylistResult(mixed.id(), null, List.of(written)));
        assertThrows(IllegalArgumentException.class,
                () -> new TransferReport.PlaylistResult(mixed.id(), "destination-playlist", List.of(written, written)));
    }

    private List<TransferPlan.EntryDecision> decisionsForMixedPlaylist() {
        return mixed.entries().stream().map(entry -> {
            var decision = switch (entry.status()) {
                case AVAILABLE -> new MatchDecision(MATCHED, List.of(candidate), null);
                case UNAVAILABLE, LOCAL, NON_MUSIC -> new MatchDecision(SKIPPED, List.of(), entry.reason());
            };
            return new TransferPlan.EntryDecision(entry.id(), decision);
        }).toList();
    }
}
