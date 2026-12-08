package com.iservport.plugin.bankcharge;

import com.iservport.plugin.bankcharge.domain.api.BankChargeObservation;
import com.iservport.plugin.bankcharge.domain.api.BankExecutionContext;
import com.iservport.plugin.bankcharge.domain.api.PreparedBankCharge;
import com.iservport.plugin.domain.CredentialMaterial;

/** Optional capability of an installed BankChargePlugin. Read-only lookup of the original accepted request. Never register again or invent a bank identifier. */
public interface BankChargeRecovery {
    BankChargeObservation recover(BankExecutionContext context, PreparedBankCharge prepared, CredentialMaterial credential);
}
