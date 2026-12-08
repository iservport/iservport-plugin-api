package com.iservport.plugin;

import com.iservport.plugin.domain.api.PluginOutcome;
import com.iservport.plugin.domain.api.Quantity;
import com.iservport.plugin.domain.api.ReservationReceipt;
import com.iservport.plugin.domain.api.ReservationRequest;

import java.util.UUID;
/** Durable quota coordination; enforce subscription/meter/window under database lock.
 * Finalize once against accepted consumption; matching evidence never consumes twice.
 * Expiry cannot release unknown/dispatched operations. External activity cannot be prevented by local quotas. */
public interface UsageReservation {
    PluginOutcome<ReservationReceipt> reserve(ReservationRequest request);
    PluginOutcome<ReservationReceipt> complete(UUID invocationId, Quantity actual);
    PluginOutcome<ReservationReceipt> recover(UUID invocationId);
}
