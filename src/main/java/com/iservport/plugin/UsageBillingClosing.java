package com.iservport.plugin;

import com.iservport.plugin.domain.api.BillingCloseRequest;
import com.iservport.plugin.domain.api.BillingClosingStatus;
import com.iservport.plugin.domain.api.PluginOutcome;

/** Finance implementation; Bureau depends only on this port. close authenticates workflow evidence
 * and the exact bilateral relationship under Finance-approved contracts, then atomically freezes usage and posts both obligations in
 * mysqlTransactionManager. No settlement or remote I/O. Unique order closing makes retries idempotent.
 * Missing implementation is UNAVAILABLE, never a successful empty closing. */
public interface UsageBillingClosing {
    PluginOutcome<BillingClosingStatus> close(BillingCloseRequest request);
    PluginOutcome<BillingClosingStatus> status(int billingOrderId);
}
