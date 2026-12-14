package com.iservport.plugin;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.iservport.plugin.domain.api.PluginOperationConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;

public class OperationConfigurationTest {
    private final ObjectMapper json = new ObjectMapper();
    @Test public void configurationRoundTripsAndDefensivelyCopiesOptions() throws Exception {
        var options = json.createObjectNode().put("hybrid", false);
        var value = new PluginOperationConfiguration("fixture.series", 1, options);
        options.put("hybrid", true);
        assertFalse(value.options().path("hybrid").asBoolean());
        ((com.fasterxml.jackson.databind.node.ObjectNode) value.options()).put("hybrid", true);
        assertFalse(value.options().path("hybrid").asBoolean());
        assertEquals(value, json.readValue(json.writeValueAsString(value), PluginOperationConfiguration.class));
        assertFalse(value.toString().contains("hybrid"));
    }
    @Test public void differentPluginsCanUseDifferentOptionsWithoutContractChanges() throws Exception {
        assertEquals(3, new PluginOperationConfiguration("another.series", 2,
                json.readTree("{\"copies\":3,\"caption\":\"example\"}")).options().path("copies").intValue());
        assertThrows(IllegalArgumentException.class, () -> new PluginOperationConfiguration("fixture", 1, json.createArrayNode()));
    }
}
