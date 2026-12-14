package com.iservport.plugin.domain.api;

import com.fasterxml.jackson.databind.JsonNode;
import com.iservport.plugin.domain.PluginValues;
import java.nio.charset.StandardCharsets;

/** Nonsecret operation preferences. Schema identity is checked against the installed adapter. */
public record PluginOperationConfiguration(String schema, int schemaVersion, JsonNode options) {
    public PluginOperationConfiguration {
        schema = PluginValues.text(schema, 128);
        PluginValues.positive(schemaVersion);
        if (options == null || !options.isObject() ||
                options.toString().getBytes(StandardCharsets.UTF_8).length > 65536)
            throw new IllegalArgumentException("OPERATION_CONFIGURATION_INVALID");
        options = options.deepCopy();
    }
    @Override public JsonNode options() { return options.deepCopy(); }
    @Override public String toString() { return "PluginOperationConfiguration[REDACTED]"; }
}
