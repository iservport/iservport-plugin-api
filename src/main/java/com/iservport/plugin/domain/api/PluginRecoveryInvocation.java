package com.iservport.plugin.domain.api;

import java.time.Instant;

/** Backend-only freshly derived stored invocation; never deserialize it as authority. */
@com.fasterxml.jackson.annotation.JsonIgnoreType
public record PluginRecoveryInvocation(int invocationId, PluginInvocation invocation, String serviceKey,
        String configuration, Instant occurredAt, Instant reservationExpiresAt, boolean dispatched) {
    @Override public String toString() { return "PluginRecoveryInvocation[REDACTED]"; }
}
