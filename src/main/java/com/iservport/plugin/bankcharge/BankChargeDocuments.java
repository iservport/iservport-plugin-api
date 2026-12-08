package com.iservport.plugin.bankcharge;

import com.iservport.plugin.bankcharge.domain.api.BankChargeHandle;
import com.iservport.plugin.bankcharge.domain.api.BankDocument;
import com.iservport.plugin.bankcharge.domain.api.BankExecutionContext;
import com.iservport.plugin.domain.CredentialMaterial;

/** Optional capability of an installed BankChargePlugin. Retrieve a bounded document for the original charge, without initiating another bank mutation. */
public interface BankChargeDocuments {
    BankDocument pdf(BankExecutionContext context, BankChargeHandle charge, CredentialMaterial credential);
}
