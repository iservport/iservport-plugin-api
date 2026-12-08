package com.iservport.plugin.domain.api;

import com.iservport.plugin.domain.enums.*;
import java.util.UUID;
/** Safe immutable credential metadata; no secret payload or vault material in management results. */
public record CredentialRotationResult(int credentialId, UUID requestId, CredentialReference reference, CredentialUploadState state, long generation) {}
