package com.iservport.plugin.domain.api;

import com.iservport.plugin.domain.PluginValues;

import java.util.Set;
/** Immutable authorized snapshot, not a bearer credential. Every port revalidates current/durable authorization.
 * entityId is the owning/publishing entity; subscriberId is the acting consumer.
 * acceptedRevision identifies the subscription grant revision, not a financial contract revision.
 * Credential identifiers and configuration are deliberately absent from subscriber-visible access. */
public record PluginAccessContext(int entityId, String context, int subscriberId, int instanceId,
        int subscriptionId, String acceptedRevision, long configurationVersion,
        Set<String> operations, Set<String> resources) {
    public PluginAccessContext {
        context=PluginValues.text(context,20); PluginValues.positive(entityId); PluginValues.positive(subscriberId);
        PluginValues.positive(instanceId); PluginValues.positive(subscriptionId); PluginValues.positive(configurationVersion);
        acceptedRevision=PluginValues.text(acceptedRevision,64);
        operations=PluginValues.keys(operations); resources=PluginValues.keys(resources);
    }
}
