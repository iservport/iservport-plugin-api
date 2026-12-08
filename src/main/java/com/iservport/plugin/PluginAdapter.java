package com.iservport.plugin;

import com.iservport.plugin.domain.CredentialMaterial;
import com.iservport.plugin.domain.api.ConfigurationValidation;
import com.iservport.plugin.domain.api.PluginInvocation;
import com.iservport.plugin.domain.api.PluginOutcome;
import com.iservport.plugin.domain.api.PluginResult;

import com.iservport.plugin.domain.api.PluginDefinition;
/** Installed trusted backend adapter. No remote I/O in definition/validation; invoke/recover outside DB transactions.
 * Missing credential is null only for a definition declaring credentialRequired=false.
 * Recovery must query the original provider operation and must not resend unknown non-idempotent work. */
public interface PluginAdapter {
    PluginDefinition definition();
    PluginOutcome<ConfigurationValidation> validateConfiguration(int schemaVersion, String configuration);
    PluginOutcome<PluginResult> invoke(PluginInvocation invocation, CredentialMaterial credential);
    PluginOutcome<PluginResult> recover(PluginInvocation invocation, CredentialMaterial credential);
}
