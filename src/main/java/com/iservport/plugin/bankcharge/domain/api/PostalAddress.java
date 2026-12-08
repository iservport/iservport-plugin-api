package com.iservport.plugin.bankcharge.domain.api;

/** Accepted payer address. Preserve strings and leading zeroes; bank-specific rules stay in providers. */
public record PostalAddress(String line, String city, String region, String postalCode, String countryCode) {
    public PostalAddress {
        line = BankChargeValues.text(line, 200);
        city = BankChargeValues.text(city, 100);
        region = BankChargeValues.text(region, 64);
        postalCode = BankChargeValues.text(postalCode, 32);
        if (countryCode == null || !countryCode.matches("[A-Z]{2}")) throw BankChargeValues.invalid();
    }
    @Override public String toString() { return "PostalAddress[REDACTED]"; }
}
