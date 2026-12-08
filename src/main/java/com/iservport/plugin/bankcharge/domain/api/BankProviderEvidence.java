package com.iservport.plugin.bankcharge.domain.api;

import com.fasterxml.jackson.annotation.JsonIgnoreType;

/** Protected backend audit content, never a public response/log field. Authentication bodies/secrets are forbidden. */
@JsonIgnoreType
public record BankProviderEvidence(int schemaVersion, String format, String content) {
    public BankProviderEvidence {
        BankChargeValues.version(schemaVersion); format = BankChargeValues.text(format, 128);
        content = BankChargeValues.content(content, BankChargeValues.EVIDENCE_BYTES);
    }
    @Override public String toString() { return "BankProviderEvidence[REDACTED]"; }
}
