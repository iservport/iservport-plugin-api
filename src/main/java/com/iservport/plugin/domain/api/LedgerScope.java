package com.iservport.plugin.domain.api;

import com.iservport.plugin.domain.PluginValues;

import java.util.Currency;
/** Exact relationship, half-open period and currency. Implementations authorize the relationship, never switch tenants. */
public record LedgerScope(int subscriptionId, UsagePeriod period, Currency currency) {
    public LedgerScope { PluginValues.positive(subscriptionId); java.util.Objects.requireNonNull(period); java.util.Objects.requireNonNull(currency); }
}
