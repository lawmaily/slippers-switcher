package io.slippersswitcher.domain.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static io.slippersswitcher.domain.model.PlaylistEntry.Status.AVAILABLE;
import static io.slippersswitcher.domain.model.PlaylistEntry.Status.LOCAL;
import static io.slippersswitcher.domain.model.PlaylistEntry.Status.NON_MUSIC;
import static io.slippersswitcher.domain.model.PlaylistEntry.Status.UNAVAILABLE;
import static io.slippersswitcher.fixture.SyntheticCollections.withDuplicatesAndMissingEntries;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CollectionModelTest {
    private final MusicCollection fixture = withDuplicatesAndMissingEntries();
    private final Playlist mixed = fixture.playlists().getFirst();
    private final PlaylistEntry first = mixed.entries().getFirst();

    @Test
    void preservesOrderRepeatedTracksAndEmptyPlaylists() {
        assertEquals(List.of("playlist-mixed", "playlist-empty"), fixture.playlists().stream().map(Playlist::id).toList());
        assertEquals(List.of("entry-z", "entry-y", "entry-x", "entry-w", "entry-v"),
                mixed.entries().stream().map(PlaylistEntry::id).toList());
        assertEquals(List.of(1, 2, 3, 4, 5), mixed.entries().stream().map(PlaylistEntry::position).toList());
        PlaylistEntry repeat = mixed.entries().get(2);
        assertEquals(first.track(), repeat.track());
        assertNotEquals(first.id(), repeat.id());
        assertTrue(fixture.playlists().getLast().entries().isEmpty());
    }

    @Test
    void preservesUnavailableOccurrencesPartialMetadataAndPlaylistWarnings() {
        assertEquals(List.of(AVAILABLE, UNAVAILABLE, AVAILABLE, LOCAL, NON_MUSIC),
                mixed.entries().stream().map(PlaylistEntry::status).toList());
        assertNull(mixed.entries().get(1).track());
        assertEquals("Item details unavailable", mixed.entries().get(1).reason());
        assertEquals("Local demo", mixed.entries().get(3).track().title());
        assertNull(mixed.entries().get(3).track().artists());
        assertEquals(List.of(), mixed.entries().get(4).track().artists());
        assertEquals("playlist-inaccessible", fixture.warnings().getFirst().playlistId());
    }

    @Test
    void copiesListsAndExposesImmutableViews() {
        var artists = new ArrayList<>(List.of("Élan"));
        var track = new Track("Demo", artists, null, null, null, null, null);
        var entries = new ArrayList<>(List.of(new PlaylistEntry("entry", 1, track, AVAILABLE, null)));
        var playlist = new Playlist("playlist", "Test", null, entries);
        var playlists = new ArrayList<>(List.of(playlist));
        var warnings = new ArrayList<>(fixture.warnings());
        var collection = new MusicCollection(fixture.schemaVersion(), fixture.source(), fixture.exportedAt(), playlists, warnings);
        artists.clear();
        entries.clear();
        playlists.clear();
        warnings.clear();

        assertEquals(List.of("Élan"), track.artists());
        assertEquals(1, playlist.entries().size());
        assertEquals(List.of(playlist), collection.playlists());
        assertEquals(fixture.warnings(), collection.warnings());
        assertThrows(UnsupportedOperationException.class, () -> track.artists().clear());
        assertThrows(UnsupportedOperationException.class, () -> playlist.entries().clear());
        assertThrows(UnsupportedOperationException.class, () -> collection.playlists().clear());
        assertThrows(UnsupportedOperationException.class, () -> collection.warnings().clear());
    }

    @Test
    void rejectsUnsupportedSchemaAndInvalidCollectionMetadata() {
        var error = assertThrows(IllegalArgumentException.class,
                () -> new MusicCollection(99, fixture.source(), fixture.exportedAt(), List.of(), List.of()));
        assertEquals("Unsupported collection schema version: 99", error.getMessage());
        assertThrows(IllegalArgumentException.class,
                () -> new MusicCollection(fixture.schemaVersion(), " ", fixture.exportedAt(), List.of(), List.of()));
        assertThrows(NullPointerException.class,
                () -> new MusicCollection(fixture.schemaVersion(), fixture.source(), null, List.of(), List.of()));
        assertThrows(IllegalArgumentException.class, () -> new MusicCollection.SourceWarning(null, " "));
    }

    @Test
    void rejectsDuplicatePlaylistIdsAndNullMembers() {
        assertThrows(IllegalArgumentException.class, () -> new MusicCollection(fixture.schemaVersion(),
                fixture.source(), fixture.exportedAt(), List.of(mixed, mixed), List.of()));
        assertThrows(NullPointerException.class,
                () -> new Playlist("playlist", "Test", null, Arrays.asList(first, null)));
    }

    @Test
    void rejectsInvalidOrderAndDuplicateOccurrenceIdsButAllowsReuseAcrossPlaylists() {
        PlaylistEntry second = mixed.entries().get(1);
        PlaylistEntry third = mixed.entries().get(2);
        assertThrows(IllegalArgumentException.class,
                () -> new Playlist("playlist", "Test", null, List.of(second, first)));
        assertThrows(IllegalArgumentException.class,
                () -> new Playlist("playlist", "Test", null, List.of(first, third)));
        var sameId = new PlaylistEntry(first.id(), 2, first.track(), AVAILABLE, null);
        assertThrows(IllegalArgumentException.class,
                () -> new Playlist("playlist", "Test", null, List.of(first, sameId)));
        var other = new Playlist("other", mixed.name(), null, List.of(first));
        var collection = new MusicCollection(fixture.schemaVersion(), fixture.source(), fixture.exportedAt(),
                List.of(mixed, other), List.of());
        assertEquals(List.of(mixed, other), collection.playlists());
    }

    @Test
    void rejectsInvalidTrackAndAvailableEntry() {
        assertThrows(IllegalArgumentException.class, () -> new Track(null, null, null, -1L, null, null, null));
        assertThrows(IllegalArgumentException.class, () -> new PlaylistEntry(" ", 1, first.track(), AVAILABLE, null));
        assertThrows(IllegalArgumentException.class, () -> new PlaylistEntry("entry", 0, first.track(), AVAILABLE, null));
        assertThrows(NullPointerException.class, () -> new PlaylistEntry("entry", 1, null, AVAILABLE, null));
        assertThrows(IllegalArgumentException.class, () -> new PlaylistEntry("entry", 1, first.track(), AVAILABLE, "error"));
    }

    @ParameterizedTest
    @EnumSource(value = PlaylistEntry.Status.class, names = "AVAILABLE", mode = EnumSource.Mode.EXCLUDE)
    void requiresAnExplanationForEveryNonAvailableEntry(PlaylistEntry.Status status) {
        assertThrows(IllegalArgumentException.class, () -> new PlaylistEntry("entry", 1, null, status, " "));
    }
}
