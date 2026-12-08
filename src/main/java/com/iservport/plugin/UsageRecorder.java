package com.iservport.plugin;

import com.iservport.plugin.domain.api.PluginInvocation;
import com.iservport.plugin.domain.api.PluginOutcome;
import com.iservport.plugin.domain.api.PluginResult;
import com.iservport.plugin.domain.api.UsageObservationInput;
import com.iservport.plugin.domain.api.UsageOperation;
import com.iservport.plugin.domain.api.UsageReceipt;

import java.util.UUID;
/** Each mutation commits a short durable transaction before returning OK. Reauthorize at begin;
 * recovery/completion verifies durable operation ownership without losing evidence after revocation.
 * Unique invocationId+fingerprint survives processes; attempts and observations are independently unique.
 * Persistence failure after provider dispatch is recoverable, never a reason to dispatch again. */
public interface UsageRecorder {
    PluginOutcome<UsageOperation> begin(PluginInvocation invocation);
    PluginOutcome<UsageReceipt> observe(UsageObservationInput observation);
    PluginOutcome<UsageOperation> complete(UUID invocationId, PluginResult result);
    PluginOutcome<UsageOperation> recover(UUID invocationId);
}
