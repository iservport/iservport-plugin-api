package com.iservport.plugin.domain.api;

import com.iservport.plugin.domain.PluginValues;

import java.math.BigDecimal;
import java.util.Objects;
/** Exact physical quantity. Signed values represent linked adjustments; reservations require nonnegative values. */
public record Quantity(BigDecimal value, String unit) {
    public Quantity { Objects.requireNonNull(value); unit=PluginValues.text(unit,64); }
}
