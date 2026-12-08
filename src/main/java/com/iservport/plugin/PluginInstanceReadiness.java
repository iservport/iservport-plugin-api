package com.iservport.plugin;

import java.util.Set;

/** Optional trusted adapter check of owner-local resource bindings. Local DB reads only, no I/O.
 * Core invokes it on activation and when configuring an already active instance. */
public interface PluginInstanceReadiness {
    void requireReady(int entityId, String context, String configuration, Set<String> resources);
}
