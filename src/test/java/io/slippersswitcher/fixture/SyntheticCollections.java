package io.slippersswitcher.fixture;

import io.slippersswitcher.domain.model.MusicCollection;
import io.slippersswitcher.domain.model.Playlist;
import io.slippersswitcher.domain.model.PlaylistEntry;
import io.slippersswitcher.domain.model.Track;

import java.time.Instant;
import java.util.List;

import static io.slippersswitcher.domain.model.MusicCollection.CURRENT_SCHEMA_VERSION;
import static io.slippersswitcher.domain.model.PlaylistEntry.Status.AVAILABLE;
import static io.slippersswitcher.domain.model.PlaylistEntry.Status.LOCAL;
import static io.slippersswitcher.domain.model.PlaylistEntry.Status.NON_MUSIC;
import static io.slippersswitcher.domain.model.PlaylistEntry.Status.UNAVAILABLE;

/** Fabricated metadata only; no account or provider responses are required. */
public final class SyntheticCollections {
    private SyntheticCollections() {
    }

    public static MusicCollection withDuplicatesAndMissingEntries() {
        Track repeated = new Track("Вечер & свет", List.of("Тестовый артист", "架空アーティスト"),
                "Example album", 180_500L, "ZZAAA2600001", "track-1", "https://example.invalid/track-1");
        Track local = new Track("Local demo", null, null, null, null, null, null);
        Track spoken = new Track("Example spoken item", List.of(), null, 300_000L, null, "spoken-1", null);
        Playlist mixed = new Playlist("playlist-mixed", "Список / 夜 [?]", "Synthetic test data", List.of(
                new PlaylistEntry("entry-z", 1, repeated, AVAILABLE, null),
                new PlaylistEntry("entry-y", 2, null, UNAVAILABLE, "Item details unavailable"),
                new PlaylistEntry("entry-x", 3, repeated, AVAILABLE, null),
                new PlaylistEntry("entry-w", 4, local, LOCAL, "Local file only"),
                new PlaylistEntry("entry-v", 5, spoken, NON_MUSIC, "Spoken item")));
        Playlist empty = new Playlist("playlist-empty", "Empty playlist", null, List.of());
        return new MusicCollection(CURRENT_SCHEMA_VERSION, "synthetic", Instant.parse("2026-01-02T03:04:05Z"),
                List.of(mixed, empty), List.of(new MusicCollection.SourceWarning("playlist-inaccessible", "Access denied")));
    }
}
