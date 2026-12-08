package com.iservport.plugin.service;

import com.iservport.plugin.domain.api.LedgerScope;
import com.iservport.plugin.domain.api.UsageFreezeRequest;

/** Finance integration must verify the stored order/revision belongs to this exact bilateral scope and caller.
 * Runs in the caller MySQL transaction with no network I/O. Absence fails freeze closed.
 * Financial workflow/contract approval and posting remain Finance responsibilities. */
public interface UsageBillingOrderAuthorizer {
    void authorize(UsageFreezeRequest request,LedgerScope scope);
}
