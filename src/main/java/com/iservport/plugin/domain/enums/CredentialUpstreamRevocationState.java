package com.iservport.plugin.domain.enums;

/** Provider-side outcome is independent of the immediate local REVOKED state. */
public enum CredentialUpstreamRevocationState { NOT_REQUESTED, PENDING, CONFIRMED, FAILED, UNSUPPORTED }
