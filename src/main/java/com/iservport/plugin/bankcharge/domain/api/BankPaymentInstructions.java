package com.iservport.plugin.bankcharge.domain.api;

/** Observed payment instructions; absent values stay null and provider format rules stay provider-owned. */
public record BankPaymentInstructions(String digitLine, String barcode, String pixTransactionId, String pixCopyPaste) {
    public BankPaymentInstructions {
        digitLine = BankChargeValues.optional(digitLine, 256); barcode = BankChargeValues.optional(barcode, 256);
        pixTransactionId = BankChargeValues.optional(pixTransactionId, 256);
        pixCopyPaste = BankChargeValues.optional(pixCopyPaste, 8192);
    }
    @Override public String toString() { return "BankPaymentInstructions[REDACTED]"; }
}
