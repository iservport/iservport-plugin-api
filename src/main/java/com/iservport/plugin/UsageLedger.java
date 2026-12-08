package com.iservport.plugin;

import com.iservport.plugin.domain.api.LedgerScope;
import com.iservport.plugin.domain.api.PluginOutcome;
import com.iservport.plugin.domain.api.UsageFreeze;
import com.iservport.plugin.domain.api.UsageFreezeRequest;
import com.iservport.plugin.domain.api.UsageSnapshot;

/** Implementations MUST use MANDATORY mysqlTransactionManager propagation for all three operations,
 * joining Finance's exact MySQL transaction/connection. No remote I/O and no persistence entities escape.
 * Each operation authorizes the caller's exact bilateral relationship from current authentication and
 * the stored subscription relationship (including accrued rights after revocation). No arbitrary tenant switching.
 * Finance validates contract approval before financial closing; access acceptance is not financial approval.
 * snapshot locks/version-checks eligibility+coverage; freeze rechecks blockers, order/revision and the
 * fixed set, exclusively claims entries with durable uniqueness, and rolls back with financial posting.
 * Late evidence creates future adjustments, never rewrites a freeze. */
@org.springframework.transaction.annotation.Transactional(
        transactionManager="mysqlTransactionManager",
        propagation=org.springframework.transaction.annotation.Propagation.MANDATORY)
public interface UsageLedger {
    PluginOutcome<UsageSnapshot> eligibility(LedgerScope scope);
    PluginOutcome<UsageSnapshot> snapshot(LedgerScope scope);
    PluginOutcome<UsageFreeze> freeze(UsageFreezeRequest request);
}
