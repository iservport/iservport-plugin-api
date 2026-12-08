package com.iservport.plugin.domain.api;

import com.iservport.plugin.domain.PluginValues;

/** Exact order/revision claim; implementations verify the snapshot belongs to this authorized order relationship. */
public record UsageFreezeRequest(int billingOrderId, String orderRevision, String snapshotId) {
    public UsageFreezeRequest { PluginValues.positive(billingOrderId); orderRevision=PluginValues.text(orderRevision,64);
        snapshotId=PluginValues.text(snapshotId,64); }
}
