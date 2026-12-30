package io.slippersswitcher.application.port;

import io.slippersswitcher.application.OperationException;
import io.slippersswitcher.domain.model.Track;
import io.slippersswitcher.domain.model.TrackCandidate;

import java.util.List;

public interface MusicDestination {
    Capabilities capabilities();

    List<TrackCandidate> search(Track track) throws OperationException;

    String createPrivatePlaylist(String name, String description) throws OperationException;

    /** Appends one occurrence and returns its destination entry id, not its track id. */
    String addEntry(String playlistId, String trackId) throws OperationException;

    /** Returns occurrences in destination order if playlist read-back is supported. */
    List<PlaylistItem> readPlaylist(String playlistId) throws OperationException;

    record Capabilities(boolean preservesOrder, boolean preservesDuplicates, boolean canReadPlaylist) {
    }

    record PlaylistItem(String entryId, String trackId) {
    }
}
