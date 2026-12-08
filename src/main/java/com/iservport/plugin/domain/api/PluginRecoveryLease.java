package com.iservport.plugin.domain.api;

import java.util.UUID;
/** Repeatable worker lease, never a provider dispatch authority. Revalidated in storage on each write. */
@com.fasterxml.jackson.annotation.JsonIgnoreType
public record PluginRecoveryLease(UUID invocationToken, UUID token, long version) {}
