package com.iservport.plugin.domain.api;

/** Verified bytes of one stored document. Trusted adapters must parse these bytes, never reread a mutable source. */
public record UsageDocumentInput(String storageId,String parserVersion,byte[] bytes) {
    public UsageDocumentInput { java.util.Objects.requireNonNull(storageId); java.util.Objects.requireNonNull(parserVersion); bytes=bytes.clone(); }
    @Override public byte[] bytes() { return bytes.clone(); }
    @Override public String toString() { return "UsageDocumentInput[REDACTED]"; }
}
