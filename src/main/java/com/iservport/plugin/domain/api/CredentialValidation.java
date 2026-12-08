package com.iservport.plugin.domain.api;


/** Safe immutable credential metadata; no secret payload or vault material in management results. */
public record CredentialValidation(boolean valid) {}
