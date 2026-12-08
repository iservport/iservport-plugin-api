package com.iservport.plugin.domain.api;

/** Internal comparison snapshot across vault I/O. Never a bearer authorization or HTTP projection. */
@com.fasterxml.jackson.annotation.JsonIgnoreType
public record PluginSubscriptionCredentialPin(
    int instanceId,
    int subscriptionId,
    int ownerId,
    int subscriberId,
    String context,
    String configuration,
    long configurationVersion,
    String acceptedRevision,
    long subscriptionVersion,
    CredentialReference reference,
    long credentialGeneration
) {
    @Override public String toString() { return "PluginSubscriptionCredentialPin[REDACTED]"; }
}
