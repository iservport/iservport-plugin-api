package com.iservport.plugin.bankcharge.domain.api;

import com.iservport.plugin.bankcharge.domain.enums.BankChargeMode;
import java.util.Objects;

/** Explicit resolved preferences, snapshotted with preparation; not a host settings entity. */
public record BankChargePreferences(BankChargeMode mode) {
    public BankChargePreferences { Objects.requireNonNull(mode); }
}
