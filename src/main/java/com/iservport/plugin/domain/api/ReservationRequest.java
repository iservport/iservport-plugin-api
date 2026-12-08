package com.iservport.plugin.domain.api;

import com.iservport.plugin.domain.PluginFailure;
import com.iservport.plugin.domain.PluginValues;
import com.iservport.plugin.domain.enums.PluginStatus;

import java.time.Instant;
import java.util.UUID;
import java.util.Objects;
/** Estimated physical consumption; reserve atomically per subscription/meter/window and invocation identity. */
public record ReservationRequest(UUID invocationId, int subscriptionId, String meter, Quantity estimate, Instant expiresAt) {
    public ReservationRequest {
        Objects.requireNonNull(invocationId); PluginValues.positive(subscriptionId); meter=PluginValues.text(meter,128);
        Objects.requireNonNull(estimate); Objects.requireNonNull(expiresAt);
        if (estimate.value().signum()<0) throw new PluginFailure(PluginStatus.INVALID,"NEGATIVE_RESERVATION");
    }
}
