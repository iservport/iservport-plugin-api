package com.iservport.plugin.domain.api;

import com.iservport.plugin.domain.PluginValues;

/** Owner-authorized source page request. Cursor is opaque; coverage completeness must be evidenced separately. */
public record UsageImportRequest(int instanceId, UsagePeriod period, String cursor) {
    public UsageImportRequest { PluginValues.positive(instanceId); java.util.Objects.requireNonNull(period); }
}
