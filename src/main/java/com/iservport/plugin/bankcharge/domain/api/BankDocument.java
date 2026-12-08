package com.iservport.plugin.bankcharge.domain.api;

/** Transient, bounded binary document. Defensive copies retain record immutability. */
public record BankDocument(String mediaType, byte[] content) {
    public BankDocument {
        mediaType = BankChargeValues.text(mediaType, 128);
        if (!mediaType.matches("[A-Za-z0-9.+_-]+/[A-Za-z0-9.+_-]+") || content == null ||
                content.length == 0 || content.length > BankChargeValues.EVIDENCE_BYTES) throw BankChargeValues.invalid();
        content = content.clone();
    }
    @Override public byte[] content() { return content.clone(); }
    @Override public String toString() { return "BankDocument[REDACTED]"; }
}
