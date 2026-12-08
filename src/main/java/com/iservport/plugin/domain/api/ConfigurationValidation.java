package com.iservport.plugin.domain.api;

import com.iservport.plugin.domain.PluginValues;

/** Adapter validates a supported schema and nonsecret settings without network I/O. */
public record ConfigurationValidation(boolean valid, String code) {
    public ConfigurationValidation { code=PluginValues.text(code,128); }
}
