package com.iservport.plugin.bankcharge;

import com.iservport.plugin.bankcharge.domain.api.BankChargeCapabilities;
import com.iservport.plugin.bankcharge.domain.api.BankChargeHandle;
import com.iservport.plugin.bankcharge.domain.api.BankChargeObservation;
import com.iservport.plugin.bankcharge.domain.api.BankChargeRequest;
import com.iservport.plugin.bankcharge.domain.api.BankConnectionSnapshot;
import com.iservport.plugin.bankcharge.domain.api.BankExecutionContext;
import com.iservport.plugin.bankcharge.domain.api.BankPreparationContext;
import com.iservport.plugin.bankcharge.domain.api.BankSubmissionResult;
import com.iservport.plugin.bankcharge.domain.api.PreparedBankCharge;
import com.iservport.plugin.PluginAdapter;
import com.iservport.plugin.domain.CredentialMaterial;

/** Typed, installed bank-charge capability. The host revalidates authority, supplies callback-local
 * material and commits durable claims before mutations. This interface grants no authority itself.
 * Existing generic invoke/recover guards and accepted subscription scopes remain unchanged.
 */
public interface BankChargePlugin extends PluginAdapter {
    /** Local implementation support for this snapshot; not permission or a bank acceptance guarantee. */
    BankChargeCapabilities capabilities(BankConnectionSnapshot connection);
    /** Pure validation/encoding. No bank, vault or other remote I/O. Persist request, context and result together. */
    PreparedBankCharge prepare(BankPreparationContext context, BankChargeRequest request);
    /** One submission attempt using the exact prepared payload; never retry or fall back after uncertainty. */
    BankSubmissionResult issue(BankExecutionContext context, PreparedBankCharge prepared, CredentialMaterial credential);
    /** Read only. Normalize observations; the host verifies identity/amount and decides financial state. */
    BankChargeObservation query(BankExecutionContext context, BankChargeHandle charge, CredentialMaterial credential);
}
