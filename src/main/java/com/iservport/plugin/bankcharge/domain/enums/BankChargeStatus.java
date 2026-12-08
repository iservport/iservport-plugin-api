package com.iservport.plugin.bankcharge.domain.enums;

/** Provider observation, not a posted receipt or host settlement decision. */
public enum BankChargeStatus {
    REGISTERED, PAID, CANCELLED, REJECTED, REVIEW
}
