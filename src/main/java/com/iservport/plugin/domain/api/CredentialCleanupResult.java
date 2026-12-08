package com.iservport.plugin.domain.api;

import com.iservport.plugin.domain.enums.*;
/** Safe immutable credential metadata; no secret payload or vault material in management results. */
public record CredentialCleanupResult(int credentialId, int processed, CredentialLifecycle lifecycle) {}
