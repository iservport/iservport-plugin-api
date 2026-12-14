package com.iservport.plugin.domain.api;

import java.util.Set;
/** Subscriber-safe connection projection. No configuration, credential ID, supplier account or other grants. */
public record PluginInstanceView(int instanceId, String serviceKey, String label, String lifecycle,
        int subscriptionId, Set<String> operations, Set<String> resources, String imageUrl) {
    public PluginInstanceView { operations=Set.copyOf(operations); resources=Set.copyOf(resources); }
    public PluginInstanceView(int instanceId, String serviceKey, String label, String lifecycle,
            int subscriptionId, Set<String> operations, Set<String> resources) {
        this(instanceId, serviceKey, label, lifecycle, subscriptionId, operations, resources, null);
    }
}
