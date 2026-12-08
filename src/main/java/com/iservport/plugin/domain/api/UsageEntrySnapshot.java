package com.iservport.plugin.domain.api;

import com.iservport.plugin.domain.PluginValues;
import com.iservport.plugin.domain.enums.Billability;
import com.iservport.plugin.domain.enums.ReconciliationState;
import java.time.Instant;
import java.util.Objects;

/** Rating-safe immutable accepted consumption. Supplier cost is optional and never a subscriber price.
 * adjustmentOf links corrections/reversals; money, units and currencies are never implicitly converted.
 * Contains no supplier account, raw observations, credential material or JPA references. */
public record UsageEntrySnapshot(String entryId, String meter, Quantity quantity, Money supplierCost,
        Instant occurredAt, ReconciliationState reconciliation, Billability billability, String adjustmentOf) {
    public UsageEntrySnapshot {
        entryId=PluginValues.text(entryId,64); meter=PluginValues.text(meter,128);
        Objects.requireNonNull(quantity); Objects.requireNonNull(occurredAt);
        Objects.requireNonNull(reconciliation); Objects.requireNonNull(billability);
        if (adjustmentOf!=null) adjustmentOf=PluginValues.text(adjustmentOf,64);
    }
}
