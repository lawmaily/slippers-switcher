package io.slippersswitcher.application.usecase;

import io.slippersswitcher.application.OperationException;
import io.slippersswitcher.domain.model.TransferPlan;
import io.slippersswitcher.domain.model.TransferReport;

public interface ApplyTransfer {
    /** The caller must explicitly request remote writes before invoking this boundary. */
    TransferReport execute(TransferPlan plan) throws OperationException;
}
