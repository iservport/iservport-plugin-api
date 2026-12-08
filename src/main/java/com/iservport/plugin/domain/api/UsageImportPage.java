package com.iservport.plugin.domain.api;

import com.iservport.plugin.domain.PluginFailure;
import com.iservport.plugin.domain.PluginValues;
import com.iservport.plugin.domain.enums.PluginStatus;

import java.util.List;
/** completeThrough is authoritative coverage evidence only when complete=true and sourceRevision is fixed. */
public record UsageImportPage(String batchId, String sourceRevision, List<UsageObservationInput> observations,
        String nextCursor, UsagePeriod completeThrough, boolean complete) {
    public UsageImportPage {
        batchId=PluginValues.text(batchId,128); sourceRevision=PluginValues.text(sourceRevision,128);
        observations=List.copyOf(observations);
        if (complete && (nextCursor!=null || completeThrough==null))
            throw new PluginFailure(PluginStatus.INVALID,"INCOMPLETE_COVERAGE");
    }
}
