package com.iservport.plugin.domain.api;

import com.iservport.plugin.domain.PluginFailure;
import com.iservport.plugin.domain.enums.PluginStatus;

import java.time.Duration;
import java.util.Objects;
/** Physical limit per fixed window anchored at subscription effectiveFrom. Not a monetary price. */
public record AllowancePolicy(Quantity limit, Duration window) {
    public AllowancePolicy { Objects.requireNonNull(limit); Objects.requireNonNull(window);
        if (limit.value().signum()<0 || window.isNegative() || window.isZero())
            throw new PluginFailure(PluginStatus.INVALID,"INVALID_ALLOWANCE"); }
}
