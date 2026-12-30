package io.slippersswitcher.application.usecase;

import io.slippersswitcher.application.OperationException;

import java.nio.file.Path;

public interface ExportCollection {
    /** Reads and validates the backup without contacting the source account. */
    void execute(Path backup, Path output) throws OperationException;
}
