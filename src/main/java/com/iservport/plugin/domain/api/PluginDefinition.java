package com.iservport.plugin.domain.api;

import com.iservport.plugin.domain.PluginValues;
import java.util.Set;
/** Immutable installed catalog entry supplied by an adapter bean, never a database capability claim. */
public record PluginDefinition(String serviceKey, Set<String> operations, int schemaVersion,
        String adapterIdentity, boolean credentialRequired) {
    public PluginDefinition {
        serviceKey=PluginValues.text(serviceKey,64); operations=PluginValues.keys(operations);
        PluginValues.positive(schemaVersion); adapterIdentity=PluginValues.text(adapterIdentity,128);
    }
}
