package com.iservport.plugin.domain.api;

import com.iservport.plugin.domain.enums.UsageDecisionKind;

/** Owner review; exactly one persisted target and an explicit predecessor are validated by the service. */
public record UsageReviewRequest(int instanceId,UsageDecisionKind kind,Integer invocationId,Integer importBatchId,
        Integer importRecordId,Integer entryId,Integer subscriptionId,Integer supersedesDecisionId,
        UsagePeriod period,String reason,String evidenceReference,String adjustmentPath,java.time.Instant deferredUntil) {}
