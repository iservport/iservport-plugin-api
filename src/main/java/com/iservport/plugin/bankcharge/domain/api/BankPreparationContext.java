package com.iservport.plugin.bankcharge.domain.api;

import java.util.Objects;

/** Accepted connection and resolved preferences. Pure preparation performs no bank/vault I/O. */
public record BankPreparationContext(BankConnectionSnapshot connection, BankChargePreferences preferences) {
    public BankPreparationContext { Objects.requireNonNull(connection); Objects.requireNonNull(preferences); }
    public String fingerprint() {
        return BankChargeValues.hash("bankcharge.preparation.v1", connection.fingerprint(), preferences.mode().name());
    }
    @Override public String toString() { return "BankPreparationContext[REDACTED]"; }
}
