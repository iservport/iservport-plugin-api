package com.iservport.plugin.domain.api;

import com.iservport.plugin.domain.enums.BillingState;

import java.util.List;
import com.iservport.plugin.domain.PluginValues;
/** Bureau-safe status: no vault location, supplier evidence or other subscriber data. */
public record BillingClosingStatus(int billingOrderId, String orderRevision, String closingId,
        BillingState state, List<String> blockers) {
    public BillingClosingStatus {
        PluginValues.positive(billingOrderId); orderRevision=PluginValues.text(orderRevision,64);
        if (closingId!=null) closingId=PluginValues.text(closingId,64);
        java.util.Objects.requireNonNull(state); blockers=List.copyOf(blockers);
    }
}
