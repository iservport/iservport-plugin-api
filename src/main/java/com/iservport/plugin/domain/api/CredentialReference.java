package com.iservport.plugin.domain.api;

import com.iservport.plugin.domain.PluginValues;

/** Pin a concrete immutable material version before dispatch. No location and no entity-zero fallback. */
public record CredentialReference(int credentialId, String version) {
    public CredentialReference { credentialId=PluginValues.positive(credentialId); version=PluginValues.text(version,64); }
}
