package io.slippersswitcher.application.usecase;

import io.slippersswitcher.application.OperationException;
import io.slippersswitcher.domain.model.MusicCollection;
import io.slippersswitcher.domain.model.TransferPlan;

public interface PlanTransfer {
    /** Produces a dry-run plan from a validated collection without destination writes. */
    TransferPlan execute(MusicCollection collection) throws OperationException;
}
