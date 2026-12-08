package com.iservport.plugin.domain.api;

import com.iservport.plugin.domain.enums.*;
import java.time.Instant;
/** Owner-only metadata projection. label is a reviewed display value and must never contain secrets. */
@com.fasterxml.jackson.annotation.JsonInclude(com.fasterxml.jackson.annotation.JsonInclude.Include.ALWAYS)
public record PluginCredentialView(
        int entityId,
        int credentialId,
        String label,
        String serviceKey,
        CredentialAuthenticationType authenticationType,
        CredentialLifecycle lifecycle,
        Integer activeVersionId,
        long generation,
        long version,
        int ownerId,
        @com.fasterxml.jackson.annotation.JsonFormat(shape = com.fasterxml.jackson.annotation.JsonFormat.Shape.STRING)
        Instant issueDate,
        @com.fasterxml.jackson.annotation.JsonFormat(shape = com.fasterxml.jackson.annotation.JsonFormat.Shape.STRING)
        Instant updatedAt) {}
