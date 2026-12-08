package com.iservport.plugin.domain.api;

import com.iservport.plugin.domain.PluginValues;

/** Nonsecret deployment binding. An instance ID alone is never workload authorization. */
public record PluginCredentialBinding(int instanceId, String context) {
    public PluginCredentialBinding {
        PluginValues.positive(instanceId);
        context = PluginValues.text(context, 20);
    }
}
