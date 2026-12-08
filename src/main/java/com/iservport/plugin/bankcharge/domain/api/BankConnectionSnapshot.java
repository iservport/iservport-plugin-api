package com.iservport.plugin.bankcharge.domain.api;

/** Provider-owned nonsecret scope codec. Not a credential, authority claim, URL or executable loader.
 * The fingerprint binds exact UTF-8 scope text, format, provider and scope schema version.
 */
public record BankConnectionSnapshot(int schemaVersion, String serviceKey, String format,
        String scope, String fingerprint) {
    public BankConnectionSnapshot {
        BankChargeValues.version(schemaVersion);
        serviceKey = BankChargeValues.text(serviceKey, 64);
        format = BankChargeValues.text(format, 128);
        scope = BankChargeValues.content(scope, BankChargeValues.SCOPE_BYTES);
        BankChargeValues.verify(fingerprint, digest(schemaVersion, serviceKey, format, scope));
    }
    public static BankConnectionSnapshot of(int schemaVersion, String serviceKey, String format, String scope) {
        return new BankConnectionSnapshot(schemaVersion, serviceKey, format, scope,
                digest(schemaVersion, serviceKey, format, scope));
    }
    private static String digest(int version, String key, String format, String scope) {
        return BankChargeValues.hash("bankcharge.connection.v1", Integer.toString(version),
                BankChargeValues.text(key, 64), BankChargeValues.text(format, 128),
                BankChargeValues.content(scope, BankChargeValues.SCOPE_BYTES));
    }
    @Override public String toString() { return "BankConnectionSnapshot[REDACTED]"; }
}
