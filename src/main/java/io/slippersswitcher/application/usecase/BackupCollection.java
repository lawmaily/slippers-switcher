package io.slippersswitcher.application.usecase;

import io.slippersswitcher.application.OperationException;
import io.slippersswitcher.domain.model.MusicCollection;

import java.nio.file.Path;

public interface BackupCollection {
    MusicCollection execute(Path output, boolean includeLikedSongs) throws OperationException;
}
