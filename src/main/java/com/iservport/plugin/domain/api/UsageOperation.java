package com.iservport.plugin.domain.api;

import com.iservport.plugin.domain.enums.OperationState;

import java.util.UUID;
/** Durable operation state. UNKNOWN holds reservations until reconciliation proves release is safe. */
public record UsageOperation(UUID invocationId, OperationState state, String providerOperationId) {}
