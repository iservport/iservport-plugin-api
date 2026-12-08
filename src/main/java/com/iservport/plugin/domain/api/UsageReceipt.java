package com.iservport.plugin.domain.api;

import java.util.UUID;
/** Durable observation identity and optional accepted entry; matching evidence must not add consumption twice. */
public record UsageReceipt(UUID observationId, String entryId, boolean replay) {}
