package com.iservport.plugin;

import com.iservport.plugin.domain.CredentialMaterial;
import com.iservport.plugin.domain.api.*;

/** Trusted provider codec/poll policy. Shared recovery owns authorization, leases and usage delivery.
 * Validate a strict, versioned nonsecret checkpoint locally. Never accept actor/access/credential
 * claims in its payload. Poll is outside DB transactions and must never dispatch/resubmit a job.
 * PluginAdapter.recover(invocation,material) lacks this validated checkpoint/lease context; it is
 * not implicitly a safe replacement for this authorized provider recovery path. */
public interface PluginRecoveryPolicy {
    String serviceKey();
    void validateCheckpoint(PluginRecoveryInvocation invocation, int schema, String providerCheckpoint);
    PluginOutcome<PluginResult> poll(PluginRecoveryInvocation invocation, int schema, String providerCheckpoint, CredentialMaterial material);
}
