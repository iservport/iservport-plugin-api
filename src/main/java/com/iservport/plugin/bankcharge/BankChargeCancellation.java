package com.iservport.plugin.bankcharge;

import com.iservport.plugin.bankcharge.domain.api.BankChargeHandle;
import com.iservport.plugin.bankcharge.domain.api.BankExecutionContext;
import com.iservport.plugin.bankcharge.domain.api.BankSubmissionResult;
import com.iservport.plugin.domain.CredentialMaterial;

/** Optional capability of an installed BankChargePlugin. One cancellation attempt after a durable host claim. Acceptance is not cancellation confirmation. */
public interface BankChargeCancellation {
    BankSubmissionResult cancel(BankExecutionContext context, BankChargeHandle charge, CredentialMaterial credential);
}
