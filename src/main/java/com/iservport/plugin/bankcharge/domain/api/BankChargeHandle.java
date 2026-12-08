package com.iservport.plugin.bankcharge.domain.api;

/** Versioned provider identifiers/document retrieval fields, bound to accepted work; no credentials.
 * Providers validate their codec locally. Never interpret handle data as an arbitrary destination/loader.
 */
public record BankChargeHandle(int schemaVersion, String serviceKey, String reference,
        String preparedFingerprint, String providerChargeId, String format, String data, String fingerprint) {
    public BankChargeHandle {
        BankChargeValues.envelope(schemaVersion);
        serviceKey = BankChargeValues.text(serviceKey, 64); reference = BankChargeValues.text(reference, 128);
        BankChargeValues.fingerprint(preparedFingerprint);
        providerChargeId = BankChargeValues.text(providerChargeId, 128);
        format = BankChargeValues.text(format, 128); data = BankChargeValues.content(data, BankChargeValues.SCOPE_BYTES);
        BankChargeValues.verify(fingerprint, digest(schemaVersion, serviceKey, reference, preparedFingerprint,
                providerChargeId, format, data));
    }
    public static BankChargeHandle of(int schemaVersion, PreparedBankCharge prepared,
            String providerChargeId, String format, String data) {
        return new BankChargeHandle(schemaVersion, prepared.serviceKey(), prepared.reference(), prepared.fingerprint(),
                providerChargeId, format, data, digest(schemaVersion, prepared.serviceKey(), prepared.reference(),
                prepared.fingerprint(), providerChargeId, format, data));
    }
    private static String digest(int version, String key, String reference, String prepared,
            String identifier, String format, String data) {
        return BankChargeValues.hash("bankcharge.handle.v1", Integer.toString(version),
                BankChargeValues.text(key, 64), BankChargeValues.text(reference, 128),
                BankChargeValues.fingerprint(prepared), BankChargeValues.text(identifier, 128),
                BankChargeValues.text(format, 128), BankChargeValues.content(data, BankChargeValues.SCOPE_BYTES));
    }
    @Override public String toString() { return "BankChargeHandle[REDACTED]"; }
}
