package com.iservport.plugin.bankcharge.domain.api;

import com.iservport.plugin.bankcharge.domain.enums.BankChargeStatus;
import com.iservport.plugin.domain.api.Money;
import java.time.LocalDate;
import java.util.Objects;

/** Provider observations, including incomplete/mismatched facts for host review. This record settles nothing.
 * Host verifies original reference, handle, payer, amount, currency and dates before accepting financial facts.
 * Command acknowledgement belongs in BankSubmissionResult, not a fabricated CANCELLED/PAID observation.
 */
public record BankChargeObservation(BankChargeStatus status, String providerStatus, BankChargeHandle handle,
        String reference, Money nominalAmount, LocalDate dueDate, String payerDocument,
        BankPaymentInstructions paymentInstructions, BankSettlementEvidence settlement,
        LocalDate movementDate, BankProviderEvidence evidence) {
    public BankChargeObservation {
        Objects.requireNonNull(status);
        providerStatus = BankChargeValues.optional(providerStatus, 256);
        reference = BankChargeValues.optional(reference, 128);
        payerDocument = BankChargeValues.optional(payerDocument, 64);
    }
    @Override public String toString() { return "BankChargeObservation[" + status + ", REDACTED]"; }
}
