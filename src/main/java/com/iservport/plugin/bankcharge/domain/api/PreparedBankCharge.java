package com.iservport.plugin.bankcharge.domain.api;

/** Accepted, versioned exact payload. Persist with request/context before dispatch. Contains payer data.
 * Hashes detect changed inputs; they are not signatures or authorization tokens.
 */
public record PreparedBankCharge(int schemaVersion, String serviceKey, String preparationFingerprint,
        String requestFingerprint, String reference, String payloadFormat, String payload, String fingerprint) {
    public PreparedBankCharge {
        BankChargeValues.envelope(schemaVersion);
        serviceKey = BankChargeValues.text(serviceKey, 64);
        BankChargeValues.fingerprint(preparationFingerprint); BankChargeValues.fingerprint(requestFingerprint);
        reference = BankChargeValues.text(reference, 128);
        payloadFormat = BankChargeValues.text(payloadFormat, 128);
        payload = BankChargeValues.content(payload, BankChargeValues.PAYLOAD_BYTES);
        BankChargeValues.verify(fingerprint, digest(schemaVersion, serviceKey, preparationFingerprint,
                requestFingerprint, reference, payloadFormat, payload));
    }
    public static PreparedBankCharge of(int schemaVersion, BankPreparationContext context,
            BankChargeRequest request, String payloadFormat, String payload) {
        String key = context.connection().serviceKey();
        String preparation = context.fingerprint();
        String input = request.fingerprint();
        return new PreparedBankCharge(schemaVersion, key, preparation, input, request.reference(), payloadFormat,
                payload, digest(schemaVersion, key, preparation, input, request.reference(), payloadFormat, payload));
    }
    private static String digest(int version, String key, String preparation, String request,
            String reference, String format, String payload) {
        return BankChargeValues.hash("bankcharge.prepared.v1", Integer.toString(version),
                BankChargeValues.text(key, 64), BankChargeValues.fingerprint(preparation),
                BankChargeValues.fingerprint(request), BankChargeValues.text(reference, 128),
                BankChargeValues.text(format, 128), BankChargeValues.content(payload, BankChargeValues.PAYLOAD_BYTES));
    }
    @Override public String toString() { return "PreparedBankCharge[REDACTED]"; }
}
