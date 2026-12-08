package com.iservport.plugin.bankcharge.domain.api;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

/** Internal bounds and versioned, length-framed SHA-256 fingerprints. Never echo input on failure. */
final class BankChargeValues {
    static final int SCOPE_BYTES = 65536;
    static final int PAYLOAD_BYTES = 1048576;
    static final int EVIDENCE_BYTES = 8388608;
    private BankChargeValues() {}
    static String text(String value, int maximum) {
        if (value == null || value.isBlank() || value.length() > maximum ||
                value.codePoints().anyMatch(Character::isISOControl)) throw invalid();
        return value;
    }
    static String optional(String value, int maximum) { return value == null ? null : text(value, maximum); }
    static String content(String value, int maximumBytes) {
        if (value == null || value.isBlank() || value.length() > maximumBytes ||
                value.getBytes(StandardCharsets.UTF_8).length > maximumBytes) throw invalid();
        return value;
    }
    static int version(int value) { if (value <= 0) throw invalid(); return value; }
    static int envelope(int value) { if (value != 1) throw invalid(); return value; }
    static String fingerprint(String value) {
        if (value == null || !value.matches("[0-9a-f]{64}")) throw invalid();
        return value;
    }
    static String hash(String... values) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            for (String value : values) {
                byte[] bytes = value.getBytes(StandardCharsets.UTF_8);
                digest.update(ByteBuffer.allocate(4).putInt(bytes.length).array());
                digest.update(bytes);
            }
            return HexFormat.of().formatHex(digest.digest());
        } catch (NoSuchAlgorithmException error) { throw new IllegalStateException("SHA256_UNAVAILABLE"); }
    }
    static void verify(String actual, String expected) {
        fingerprint(actual);
        if (!MessageDigest.isEqual(actual.getBytes(StandardCharsets.US_ASCII), expected.getBytes(StandardCharsets.US_ASCII)))
            throw invalid();
    }
    static IllegalArgumentException invalid() { return new IllegalArgumentException("BANK_CHARGE_CONTRACT_INVALID"); }
}
