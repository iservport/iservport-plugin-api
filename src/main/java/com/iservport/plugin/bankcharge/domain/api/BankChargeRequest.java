package com.iservport.plugin.bankcharge.domain.api;

import com.iservport.plugin.bankcharge.domain.enums.DocumentSpecies;
import com.iservport.plugin.domain.api.Money;
import java.time.LocalDate;
import java.util.Objects;

/** Individual issuance request. Species is mandatory here, with no settings/provider default. */
public record BankChargeRequest(String reference, Money amount, LocalDate dueDate,
        PayerSnapshot payer, DocumentSpecies documentSpecies) {
    public BankChargeRequest {
        reference = BankChargeValues.text(reference, 128);
        Objects.requireNonNull(amount); Objects.requireNonNull(dueDate);
        Objects.requireNonNull(payer); Objects.requireNonNull(documentSpecies);
        if (amount.value().signum() <= 0) throw BankChargeValues.invalid();
    }
    /** V1 semantic fingerprint: numeric-equivalent amounts match; no rounding or trimming occurs. */
    public String fingerprint() {
        PostalAddress address = payer.address();
        return BankChargeValues.hash("bankcharge.request.v1", reference,
                amount.value().stripTrailingZeros().toString(), amount.currency().getCurrencyCode(),
                dueDate.toString(), payer.type().name(), payer.document(), payer.name(), address.line(),
                address.city(), address.region(), address.postalCode(), address.countryCode(), documentSpecies.name());
    }
    @Override public String toString() { return "BankChargeRequest[REDACTED]"; }
}
