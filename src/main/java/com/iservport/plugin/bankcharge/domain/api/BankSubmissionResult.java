package com.iservport.plugin.bankcharge.domain.api;

import com.iservport.plugin.bankcharge.domain.enums.SubmissionDisposition;
import java.util.Objects;

/** Command knowledge, separate from observed charge status and financial state. Codes use a fixed provider vocabulary.
 * A thrown exception is not proof of NOT_SENT: absent explicit proof, the host must treat dispatch as UNKNOWN.
 */
public record BankSubmissionResult(SubmissionDisposition disposition, String code, String providerCommandId,
        BankChargeObservation observation, BankProviderEvidence evidence) {
    public BankSubmissionResult {
        Objects.requireNonNull(disposition);
        if (code == null || !code.matches("[A-Z][A-Z0-9_]{0,127}")) throw BankChargeValues.invalid();
        providerCommandId = BankChargeValues.optional(providerCommandId, 128);
        if (disposition == SubmissionDisposition.NOT_SENT &&
                (providerCommandId != null || observation != null || evidence != null)) throw BankChargeValues.invalid();
    }
    @Override public String toString() { return "BankSubmissionResult[" + disposition + ", REDACTED]"; }
}
