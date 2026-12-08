package com.iservport.plugin.bankcharge.domain.api;

import com.iservport.plugin.bankcharge.domain.enums.PayerType;
import java.util.Objects;

/** Immutable accepted payer data; contains personal information, never log it. */
public record PayerSnapshot(PayerType type, String document, String name, PostalAddress address) {
    public PayerSnapshot {
        Objects.requireNonNull(type); Objects.requireNonNull(address);
        document = BankChargeValues.text(document, 64);
        name = BankChargeValues.text(name, 200);
    }
    @Override public String toString() { return "PayerSnapshot[REDACTED]"; }
}
