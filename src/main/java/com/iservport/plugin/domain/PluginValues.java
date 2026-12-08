package com.iservport.plugin.domain;

import com.iservport.plugin.domain.enums.PluginStatus;

import java.util.Set;
/** Shared bounds for persisted contract values. Resource names are exact opaque keys, no wildcard expansion. */
public final class PluginValues {
    private PluginValues() {}
    public static String text(String value, int max) {
        if (value == null || value.isBlank() || value.length() > max || value.indexOf('\n') >= 0 || value.indexOf('\r') >= 0)
            throw new PluginFailure(PluginStatus.INVALID, "INVALID_TEXT");
        return value;
    }
    public static int positive(int value) {
        if (value <= 0) throw new PluginFailure(PluginStatus.INVALID, "INVALID_ID");
        return value;
    }
    public static long positive(long value) {
        if (value <= 0) throw new PluginFailure(PluginStatus.INVALID, "INVALID_ID");
        return value;
    }
    public static Set<String> keys(Set<String> values) {
        if (values == null || values.isEmpty() || values.size() > 128)
            throw new PluginFailure(PluginStatus.INVALID, "INVALID_KEYS");
        values.forEach(v -> text(v, 128));
        if (values.stream().mapToInt(String::length).sum()+values.size()-1>16000)
            throw new PluginFailure(PluginStatus.INVALID, "KEY_SET_TOO_LARGE");
        return Set.copyOf(values);
    }
}
