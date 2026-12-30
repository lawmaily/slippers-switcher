package io.slippersswitcher.application.port;

import io.slippersswitcher.application.OperationException;
import io.slippersswitcher.domain.model.MusicCollection;

public interface MusicSource {
    /** Reads owned playlists only. A request for Liked Songs does not override permissions or policy. */
    MusicCollection fetchCollection(boolean includeLikedSongs) throws OperationException;
}
