package com.iservport.plugin.domain.api;

import com.iservport.plugin.domain.enums.*;
/** Subscriber-safe projection: no credential/version IDs, vault locations or owner account evidence.
 * CONFIGURED describes local metadata, not a successful provider connectivity check.
 */
public record PluginConnectionStatus(int instanceId, CredentialConnectionState state) {}
