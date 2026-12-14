package com.iservport.plugin.domain.api;

import com.fasterxml.jackson.databind.JsonNode;
import com.iservport.plugin.domain.PluginValues;
import java.util.Map;
import java.util.stream.Collectors;

/** Local JSON Schema plus declarative UI hints. Never contains executable renderer configuration. */
public record PluginOperationConfigurationDescriptor(String operation, String schema, int schemaVersion,
        JsonNode jsonSchema, JsonNode uiSchema, Map<String, Map<String, String>> translations) {
    public PluginOperationConfigurationDescriptor {
        operation = PluginValues.text(operation, 128);
        schema = PluginValues.text(schema, 128);
        PluginValues.positive(schemaVersion);
        if (jsonSchema == null || !jsonSchema.isObject() || uiSchema == null || !uiSchema.isObject())
            throw new IllegalArgumentException("OPERATION_DESCRIPTOR_INVALID");
        jsonSchema = jsonSchema.deepCopy();
        uiSchema = uiSchema.deepCopy();
        translations = translations.entrySet().stream().collect(Collectors.toUnmodifiableMap(
                Map.Entry::getKey, entry -> Map.copyOf(entry.getValue())));
    }
    @Override public JsonNode jsonSchema() { return jsonSchema.deepCopy(); }
    @Override public JsonNode uiSchema() { return uiSchema.deepCopy(); }
}
