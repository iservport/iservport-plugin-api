package com.iservport.plugin.domain;

import java.util.Arrays;
/** Backend-only material. Defensive copies; never serialize or log. Holder must destroy after use. */
@com.fasterxml.jackson.annotation.JsonIgnoreType
@com.fasterxml.jackson.annotation.JsonAutoDetect(fieldVisibility=com.fasterxml.jackson.annotation.JsonAutoDetect.Visibility.NONE,
        getterVisibility=com.fasterxml.jackson.annotation.JsonAutoDetect.Visibility.NONE,
        isGetterVisibility=com.fasterxml.jackson.annotation.JsonAutoDetect.Visibility.NONE)
public final class CredentialMaterial implements AutoCloseable {
    private final byte[] bytes;
    public CredentialMaterial(byte[] bytes) { this.bytes=java.util.Objects.requireNonNull(bytes).clone(); }
    public int size() { return bytes.length; }
    public synchronized byte[] copy() { return bytes.clone(); }
    @Override public synchronized void close() { Arrays.fill(bytes,(byte)0); }
    @Override public String toString() { return "CredentialMaterial[REDACTED]"; }
}
