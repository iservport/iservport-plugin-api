package com.iservport.plugin.domain.api;

import java.util.List;
import com.iservport.plugin.domain.PluginValues;
/** Immutable exclusive claim. Same order/revision replay returns this same set; another claim is CONFLICT. */
public record UsageFreeze(String freezeId, int billingOrderId, String snapshotId, List<String> entryIds) {
    public UsageFreeze {
        freezeId=PluginValues.text(freezeId,64); PluginValues.positive(billingOrderId);
        snapshotId=PluginValues.text(snapshotId,64); entryIds=List.copyOf(entryIds);
    }
}
