package com.iservport.plugin;

import com.iservport.plugin.domain.api.ConfigurationValidation;
import com.iservport.plugin.domain.api.PluginOperationConfiguration;
import com.iservport.plugin.domain.api.PluginOperationConfigurationDescriptor;
import com.iservport.plugin.domain.api.PluginOutcome;

/** Optional operation-preference capability. Local validation only; metadata grants no authority. */
public interface PluginOperationConfigurationSupport {
    PluginOperationConfigurationDescriptor operationConfigurationDescriptor(String operation);
    PluginOutcome<ConfigurationValidation> validateOperationConfiguration(
            String operation, PluginOperationConfiguration configuration);
}
