package com.iservport.plugin.domain.api;

import com.iservport.plugin.domain.PluginFailure;
import com.iservport.plugin.domain.PluginValues;
import com.iservport.plugin.domain.enums.ObservationKind;
import com.iservport.plugin.domain.enums.ObservationOrigin;
import com.iservport.plugin.domain.enums.PluginStatus;

import java.time.Instant;
import java.util.UUID;
import java.util.Objects;
/** Immutable evidence. Attribution is resolved server-side: no caller-supplied subscriber ID.
 * invocationId may be null for external activity. Unmapped imports remain owner-only.
 * supplierCost may be absent; it never implies a sale price. supersedes identifies correction evidence. */
public record UsageObservationInput(UUID observationId, UUID invocationId, int instanceId,
        ObservationOrigin origin, ObservationKind kind, ImportSource source, String providerOperationId,
        String externalSubscriberKey, String meter, Quantity quantity, Money supplierCost,
        Instant occurredAt, Instant observedAt, UsagePeriod coverage, UUID supersedes) {
    public UsageObservationInput {
        Objects.requireNonNull(observationId); PluginValues.positive(instanceId); Objects.requireNonNull(origin);
        Objects.requireNonNull(kind); Objects.requireNonNull(source); meter=PluginValues.text(meter,128);
        Objects.requireNonNull(quantity); Objects.requireNonNull(occurredAt); Objects.requireNonNull(observedAt);
        if (origin==ObservationOrigin.INTERNAL && invocationId==null)
            throw new PluginFailure(PluginStatus.INVALID,"INTERNAL_INVOCATION_REQUIRED");
    }
}
