package com.iservport.plugin.domain.api;

import com.iservport.plugin.domain.PluginValues;

/** Evidence reference, not trusted authority. Finance verifies authenticated actor, approval record,
 * workflow revision and exact billing-order revision server-side. No arbitrary posting entity parameter. */
public record WorkflowEvidence(String workflowId, String workflowRevision, String approvalId, String orderRevision) {
    public WorkflowEvidence {
        workflowId=PluginValues.text(workflowId,64); workflowRevision=PluginValues.text(workflowRevision,64);
        approvalId=PluginValues.text(approvalId,64); orderRevision=PluginValues.text(orderRevision,64);
    }
}
