package com.iservport.plugin.domain.api;

import com.iservport.plugin.domain.PluginValues;

/** Stable order identity is the idempotency scope; retries cannot create a new closing for an existing order. */
public record BillingCloseRequest(int billingOrderId, WorkflowEvidence evidence) {
    public BillingCloseRequest { PluginValues.positive(billingOrderId); java.util.Objects.requireNonNull(evidence); }
}
