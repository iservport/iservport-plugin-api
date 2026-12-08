package com.iservport.plugin.domain.enums;

/** ACTIVATED is the current material; RETIRED preserves pinned recovery, REVOKED denies local use. */
public enum CredentialUploadState { PENDING, STORED, ACTIVATED, RETIRED, REVOKED, ABANDONED, DELETE_PENDING, DELETED }
