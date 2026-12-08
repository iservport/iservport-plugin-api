package com.iservport.plugin.domain.api;

import com.iservport.plugin.domain.PluginValues;

import java.util.List;
/** Stable record set/watermark plus accepted policy/coverage revisions. Pending/disputed/unallocated blockers
 * must prevent closing unless a durable explicit deferral decision is included in the snapshot revision. */
public record UsageSnapshot(String snapshotId, LedgerScope scope, String policyRevision, String coverageRevision,
        String watermark, List<UsageEntrySnapshot> entries, List<String> blockers) {
    public UsageSnapshot {
        snapshotId=PluginValues.text(snapshotId,64); java.util.Objects.requireNonNull(scope);
        policyRevision=PluginValues.text(policyRevision,64); coverageRevision=PluginValues.text(coverageRevision,64);
        watermark=PluginValues.text(watermark,128); entries=List.copyOf(entries); blockers=List.copyOf(blockers);
    }
}
