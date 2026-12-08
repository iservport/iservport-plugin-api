package com.iservport.plugin.domain.api;

import com.iservport.plugin.domain.PluginValues;
import com.iservport.plugin.domain.enums.PluginStatus;

import java.util.Objects;
/** Safe codes only: never put credentials, configuration, provider bodies or SQL in a code. */
public record PluginOutcome<T>(PluginStatus status, T value, String code) {
    public PluginOutcome {
        Objects.requireNonNull(status);
        code = PluginValues.text(code, 128);
        if (status == PluginStatus.OK && value == null) throw new IllegalArgumentException("Missing result");
        if (status != PluginStatus.OK && status != PluginStatus.PENDING && value != null)
            throw new IllegalArgumentException("Failure cannot carry a result");
    }
    public static <T> PluginOutcome<T> ok(T value) { return new PluginOutcome<>(PluginStatus.OK, value, "OK"); }
    public static <T> PluginOutcome<T> failure(PluginStatus status, String code) {
        if (status == PluginStatus.OK) throw new IllegalArgumentException("Failure status required");
        return new PluginOutcome<>(status, null, code);
    }
}
