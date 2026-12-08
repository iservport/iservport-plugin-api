package com.iservport.plugin.domain.api;

import com.iservport.plugin.domain.enums.OperationState;

import java.util.List;
/** Provider result evidence; UNKNOWN/SUBMITTED requires recovery, never blind resubmission. No raw result bodies. */
public record PluginResult(OperationState state, String providerOperationId, List<UsageObservationInput> observations) {
    public PluginResult { java.util.Objects.requireNonNull(state); observations=List.copyOf(observations); }
}
