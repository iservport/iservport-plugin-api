package com.iservport.plugin.bankcharge.domain.api;

import com.iservport.plugin.bankcharge.domain.enums.BankPaymentMethod;
import com.iservport.plugin.domain.api.Money;
import java.math.BigDecimal;
import java.util.Objects;

/** Bank payment evidence only. Unknown amounts/adjustments remain null, never silently become zero.
 * sameDayReversalPossible is an informational provider hint, not reversal authorization.
 */
public record BankSettlementEvidence(Money amount, BigDecimal interest, BigDecimal penalty,
        BigDecimal discount, BigDecimal abatement, BankPaymentMethod paymentMethod, Boolean sameDayReversalPossible) {
    public BankSettlementEvidence { Objects.requireNonNull(paymentMethod); }
    public boolean nominalOnly() {
        return amount != null && amount.value().signum() > 0 && zero(interest) && zero(penalty) &&
                zero(discount) && zero(abatement);
    }
    private static boolean zero(BigDecimal value) { return value != null && value.signum() == 0; }
    @Override public String toString() { return "BankSettlementEvidence[REDACTED]"; }
}
