package com.iservport.plugin.domain.enums;

/** Safe owner projection of upload lifecycle; ACTIVE corresponds to the parent's active receipt. */
public enum CredentialVersionState { PENDING, STORED, ACTIVE, RETIRED, REVOKED, ABANDONED, DELETE_PENDING, DELETED }
