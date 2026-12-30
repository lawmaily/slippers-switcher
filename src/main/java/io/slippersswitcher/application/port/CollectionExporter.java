package io.slippersswitcher.application.port;

import io.slippersswitcher.application.OperationException;
import io.slippersswitcher.domain.model.MusicCollection;

import java.nio.file.Path;

public interface CollectionExporter {
    /** Exports to a new file without replacing an existing file. */
    void export(MusicCollection collection, Path output) throws OperationException;
}
