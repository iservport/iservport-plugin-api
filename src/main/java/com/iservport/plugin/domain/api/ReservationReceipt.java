package com.iservport.plugin.domain.api;

import java.util.UUID;
/** A reservation does not establish final physical usage or customer billability. */
public record ReservationReceipt(UUID reservationId, UUID invocationId, Quantity reserved, String state) {}
