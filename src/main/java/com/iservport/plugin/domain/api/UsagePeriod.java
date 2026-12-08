package com.iservport.plugin.domain.api;

import com.iservport.plugin.domain.PluginFailure;
import com.iservport.plugin.domain.enums.PluginStatus;

import java.time.Instant;
import java.time.ZoneId;
import java.util.Objects;
/** Half-open [from, until), with the contractual timezone retained. */
public record UsagePeriod(Instant from, Instant until, ZoneId zone) {
    public UsagePeriod { Objects.requireNonNull(from); Objects.requireNonNull(until); Objects.requireNonNull(zone);
        if (!from.isBefore(until)) throw new PluginFailure(PluginStatus.INVALID,"INVALID_PERIOD"); }
}
