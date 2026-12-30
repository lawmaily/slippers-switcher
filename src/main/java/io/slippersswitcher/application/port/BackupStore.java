package io.slippersswitcher.application.port;

import io.slippersswitcher.application.OperationException;
import io.slippersswitcher.domain.model.MusicCollection;

import java.nio.file.Path;

/** User-selected portable backups, independent of provider access. */
public interface BackupStore {
    MusicCollection read(Path input) throws OperationException;

    /** Writes a new backup without replacing an existing file. */
    void write(Path output, MusicCollection collection) throws OperationException;
}
