package com.iservport.plugin.domain.api;

import java.math.BigDecimal;
import java.util.Currency;
import java.util.Objects;
/** Exact supplier money, never implicitly a subscriber price. No implicit rounding or conversion. */
public record Money(BigDecimal value, Currency currency) {
    public Money { Objects.requireNonNull(value); Objects.requireNonNull(currency); }
}
