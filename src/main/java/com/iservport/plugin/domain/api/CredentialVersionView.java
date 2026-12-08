package com.iservport.plugin.domain.api;

import com.iservport.plugin.domain.enums.*;
import java.time.Instant;
/** Owner-only version metadata; the opaque token is a pinning identity, never a vault location or secret. */
@com.fasterxml.jackson.annotation.JsonInclude(com.fasterxml.jackson.annotation.JsonInclude.Include.ALWAYS)
public record CredentialVersionView(
        String token,
        CredentialVersionState state,
        int ownerId,
        @com.fasterxml.jackson.annotation.JsonFormat(shape = com.fasterxml.jackson.annotation.JsonFormat.Shape.STRING)
        Instant issueDate) {}
