package com.iservport.plugin.domain.api;

/** Correlation only, never authority. Built from a persisted job, not HTTP-selected credentials. */
public record PluginWorkloadTrace(int entityId, String reference) {
    public PluginWorkloadTrace {
        if (entityId <= 0 || reference == null || !reference.matches("[a-z][a-z0-9._:-]{0,127}"))
            throw new IllegalArgumentException("PLUGIN_WORKLOAD_TRACE_INVALID");
    }
    @Override public String toString() { return "PluginWorkloadTrace[REDACTED]"; }
}
