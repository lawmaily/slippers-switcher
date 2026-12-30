package io.slippersswitcher.application.port;

import io.slippersswitcher.application.OperationException;
import io.slippersswitcher.domain.model.TransferReport;

import java.util.Optional;

/** Application-managed progress; distinct from user-selected backups and exports. */
public interface TransferStateStore {
    Optional<TransferReport> load(String planId) throws OperationException;

    void save(TransferReport progress) throws OperationException;
}
