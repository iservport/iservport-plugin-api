package com.iservport.plugin.bankcharge;

import com.iservport.plugin.bankcharge.domain.api.BankChargeCapabilities;
import com.iservport.plugin.bankcharge.domain.api.BankChargeHandle;
import com.iservport.plugin.bankcharge.domain.api.BankChargeObservation;
import com.iservport.plugin.bankcharge.domain.api.BankChargePreferences;
import com.iservport.plugin.bankcharge.domain.api.BankChargeRequest;
import com.iservport.plugin.bankcharge.domain.api.BankConnectionSnapshot;
import com.iservport.plugin.bankcharge.domain.api.BankDocument;
import com.iservport.plugin.bankcharge.domain.api.BankExecutionContext;
import com.iservport.plugin.bankcharge.domain.api.BankPaymentInstructions;
import com.iservport.plugin.bankcharge.domain.api.BankPreparationContext;
import com.iservport.plugin.bankcharge.domain.api.BankProviderEvidence;
import com.iservport.plugin.bankcharge.domain.api.BankSettlementEvidence;
import com.iservport.plugin.bankcharge.domain.api.BankSubmissionResult;
import com.iservport.plugin.bankcharge.domain.api.PayerSnapshot;
import com.iservport.plugin.bankcharge.domain.api.PostalAddress;
import com.iservport.plugin.bankcharge.domain.api.PreparedBankCharge;
import com.iservport.plugin.bankcharge.domain.enums.BankChargeMode;
import com.iservport.plugin.bankcharge.domain.enums.BankChargeStatus;
import com.iservport.plugin.bankcharge.domain.enums.BankPaymentMethod;
import com.iservport.plugin.bankcharge.domain.enums.DocumentSpecies;
import com.iservport.plugin.bankcharge.domain.enums.PayerType;
import com.iservport.plugin.bankcharge.domain.enums.SubmissionDisposition;
import com.iservport.plugin.PluginAdapter;
import com.iservport.plugin.domain.CredentialMaterial;
import com.iservport.plugin.domain.api.CredentialReference;
import com.iservport.plugin.domain.api.Money;
import com.iservport.plugin.domain.api.PluginAccessContext;
import com.iservport.plugin.domain.api.PluginInvocation;
import com.iservport.plugin.domain.enums.PluginStatus;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.Currency;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import org.junit.Test;
import static org.junit.Assert.*;

public class BankChargeContractTest {
    private BankChargeRequest request(String reference, String amount, DocumentSpecies species) {
        return new BankChargeRequest(reference, new Money(new BigDecimal(amount), Currency.getInstance("BRL")),
                LocalDate.of(2026, 12, 31), new PayerSnapshot(PayerType.LEGAL_ENTITY, "00123456000199", "Private payer",
                new PostalAddress("Private address", "City", "PR", "01234567", "BR")), species);
    }
    private BankPreparationContext preparation(String key, String scope, BankChargeMode mode) {
        return new BankPreparationContext(BankConnectionSnapshot.of(1, key, key + ".scope.v1", scope), new BankChargePreferences(mode));
    }
    private BankPreparationContext preparation() { return preparation("test.alpha", "{\"agreement\":\"00123\"}", BankChargeMode.BANK_SLIP); }
    private BankChargeRequest request() { return request("REF-1", "100.10", DocumentSpecies.RECIBO); }
    private PreparedBankCharge prepared(BankPreparationContext context, BankChargeRequest request) {
        return PreparedBankCharge.of(1, context, request, "test.payload.v1", "{\"private-payload\":true}");
    }
    private PluginInvocation invocation(String fingerprint) {
        var access = new PluginAccessContext(1, "TEST", 2, 3, 4, "r1", 1L, Set.of("connection.use"), Set.of("boleto"));
        return new PluginInvocation(UUID.randomUUID(), UUID.randomUUID(), access, "connection.use", "boleto",
                fingerprint, Map.of(), new CredentialReference(5, "synthetic-v1"));
    }
    private BankExecutionContext execution(BankPreparationContext context, PreparedBankCharge prepared) {
        return new BankExecutionContext(invocation(prepared.requestFingerprint()), context, prepared);
    }
    private BankChargeObservation review() {
        return new BankChargeObservation(BankChargeStatus.REVIEW, null, null, null, null, null, null, null, null, null, null);
    }

    @Test public void requestFingerprintUsesExactBusinessValuesWithoutRounding() {
        assertEquals(request("REF-1", "100.10", DocumentSpecies.RECIBO).fingerprint(),
                request("REF-1", "100.100", DocumentSpecies.RECIBO).fingerprint());
        assertNotEquals(request().fingerprint(), request("REF-2", "100.10", DocumentSpecies.RECIBO).fingerprint());
        assertNotEquals(request().fingerprint(), request("REF-1", "100.11", DocumentSpecies.RECIBO).fingerprint());
        assertNotEquals(request().fingerprint(), request("REF-1", "100.10", DocumentSpecies.OUTROS).fingerprint());
        assertEquals(new BigDecimal("100.10"), request().amount().value());
        assertEquals("00123456000199", request().payer().document());
        assertEquals("01234567", request().payer().address().postalCode());
    }

    @Test public void fingerprintDoesNotExpandUnboundedDecimalExponents() {
        assertEquals(64, request("REF", "1E+100000", DocumentSpecies.RECIBO).fingerprint().length());
    }

    @Test public void speciesModeAndPositiveAmountAreExplicit() {
        assertThrows(NullPointerException.class, () -> request("REF", "100", null));
        assertThrows(NullPointerException.class, () -> new BankChargePreferences(null));
        assertThrows(IllegalArgumentException.class, () -> request("REF", "0", DocumentSpecies.RECIBO));
        assertThrows(IllegalArgumentException.class, () -> request("REF", "-1", DocumentSpecies.RECIBO));
    }

    @Test public void connectionFingerprintBindsExactScopeVersionAndProvider() {
        var original = preparation().connection();
        assertNotEquals(original.fingerprint(), BankConnectionSnapshot.of(2, original.serviceKey(), original.format(), original.scope()).fingerprint());
        assertNotEquals(original.fingerprint(), BankConnectionSnapshot.of(1, "test.beta", original.format(), original.scope()).fingerprint());
        assertNotEquals(original.fingerprint(), BankConnectionSnapshot.of(1, original.serviceKey(), original.format(), original.scope() + " ").fingerprint());
        assertThrows(IllegalArgumentException.class, () -> new BankConnectionSnapshot(1, original.serviceKey(), original.format(), "changed", original.fingerprint()));
        assertNotEquals(BankConnectionSnapshot.of(1, "test", "ab", "c").fingerprint(),
                BankConnectionSnapshot.of(1, "test", "a", "bc").fingerprint());
    }

    @Test public void resolvedPreferencesParticipateInAcceptedPreparation() {
        var normal = preparation();
        var hybrid = new BankPreparationContext(normal.connection(), new BankChargePreferences(BankChargeMode.BANK_SLIP_WITH_PIX));
        assertNotEquals(normal.fingerprint(), hybrid.fingerprint());
        assertNotEquals(prepared(normal, request()).fingerprint(), prepared(hybrid, request()).fingerprint());
    }

    @Test public void preparedPayloadCannotChangeWhileRetainingItsFingerprint() {
        var original = prepared(preparation(), request());
        assertThrows(IllegalArgumentException.class, () -> new PreparedBankCharge(1, original.serviceKey(),
                original.preparationFingerprint(), original.requestFingerprint(), original.reference(), original.payloadFormat(),
                "changed-private-body", original.fingerprint()));
        assertThrows(IllegalArgumentException.class, () -> PreparedBankCharge.of(2, preparation(), request(), "test.v2", "{}"));
        assertEquals("{\"private-payload\":true}", original.payload());
    }

    @Test public void executionRejectsRetargetedProviderConnectionModeOrRequest() {
        var context = preparation();
        var prepared = prepared(context, request());
        var invocation = invocation(prepared.requestFingerprint());
        assertThrows(IllegalArgumentException.class, () -> new BankExecutionContext(invocation,
                preparation("test.beta", context.connection().scope(), BankChargeMode.BANK_SLIP), prepared));
        assertThrows(IllegalArgumentException.class, () -> new BankExecutionContext(invocation,
                preparation("test.alpha", "{\"agreement\":\"other\"}", BankChargeMode.BANK_SLIP), prepared));
        assertThrows(IllegalArgumentException.class, () -> new BankExecutionContext(invocation,
                new BankPreparationContext(context.connection(), new BankChargePreferences(BankChargeMode.BANK_SLIP_WITH_PIX)), prepared));
        assertThrows(IllegalArgumentException.class, () -> new BankExecutionContext(invocation(request("OTHER", "100.10", DocumentSpecies.RECIBO).fingerprint()), context, prepared));
    }

    @Test public void executionRetainsOriginalPayloadAcrossAttempts() {
        var context = preparation();
        var prepared = prepared(context, request());
        var first = execution(context, prepared);
        var next = execution(context, prepared);
        assertNotEquals(first.invocation().attemptId(), next.invocation().attemptId());
        next.requirePrepared(first.prepared());
        assertThrows(IllegalArgumentException.class, () -> first.requirePrepared(
                PreparedBankCharge.of(1, context, request(), "test.payload.v1", "{\"changed\":true}")));
    }

    @Test public void handlesAreBoundToExactAcceptedWorkAndPreserveBankIdentifier() {
        var context = preparation();
        var prepared = prepared(context, request());
        var handle = BankChargeHandle.of(1, prepared, "001000011", "test.handle.v1", "{\"digitLine\":\"00001\"}");
        execution(context, prepared).requireHandle(handle);
        assertEquals("001000011", handle.providerChargeId());
        var other = prepared(context, request("OTHER", "100.10", DocumentSpecies.RECIBO));
        assertThrows(IllegalArgumentException.class, () -> execution(context, other).requireHandle(handle));
        assertThrows(IllegalArgumentException.class, () -> new BankChargeHandle(1, handle.serviceKey(), handle.reference(),
                handle.preparedFingerprint(), "999000011", handle.format(), handle.data(), handle.fingerprint()));
    }

    @Test public void capabilitiesAreImmutableAndHaveNoImplicitModeOrSpecies() {
        var modes = new java.util.HashSet<>(Set.of(BankChargeMode.BANK_SLIP));
        var caps = new BankChargeCapabilities(Set.of(), modes, Set.of(DocumentSpecies.RECIBO));
        modes.add(BankChargeMode.BANK_SLIP_WITH_PIX);
        assertEquals(Set.of(BankChargeMode.BANK_SLIP), caps.modes());
        assertThrows(UnsupportedOperationException.class, () -> caps.modes().clear());
        assertThrows(IllegalArgumentException.class, () -> new BankChargeCapabilities(Set.of(), Set.of(), Set.of(DocumentSpecies.RECIBO)));
        assertThrows(IllegalArgumentException.class, () -> new BankChargeCapabilities(Set.of(), Set.of(BankChargeMode.BANK_SLIP), Set.of()));
    }

    @Test public void documentsHaveBoundedDefensivelyCopiedBytes() {
        byte[] input = "%PDF-private".getBytes(StandardCharsets.UTF_8);
        var document = new BankDocument("application/pdf", input);
        input[0] = 0;
        byte[] output = document.content(); output[0] = 0;
        assertEquals('%', document.content()[0]);
        assertThrows(IllegalArgumentException.class, () -> new BankDocument("application/pdf\r\nsecret", input));
        assertThrows(IllegalArgumentException.class, () -> new BankDocument("application/pdf", new byte[8388609]));
    }

    @Test public void contentLimitsCountUtf8BytesAndRejectUnknownEnvelopeVersions() {
        assertThrows(IllegalArgumentException.class, () -> BankConnectionSnapshot.of(1, "test", "test.v1", "\u20ac".repeat(32768)));
        assertThrows(IllegalArgumentException.class, () -> PreparedBankCharge.of(1, preparation(), request(), "test.v1", "x".repeat(1048577)));
        assertThrows(IllegalArgumentException.class, () -> new BankProviderEvidence(1, "test.v1", "x".repeat(8388609)));
    }

    @Test public void unknownPaymentAdjustmentsCannotBecomeNominalOnlyReceiptEvidence() {
        Money amount = request().amount();
        var zero = BigDecimal.ZERO;
        var unknown = new BankSettlementEvidence(amount, null, zero, zero, zero, BankPaymentMethod.UNKNOWN, null);
        assertFalse(unknown.nominalOnly());
        assertTrue(new BankSettlementEvidence(amount, zero, zero, zero, zero, BankPaymentMethod.PIX, Boolean.FALSE).nominalOnly());
        assertFalse(new BankSettlementEvidence(null, zero, zero, zero, zero, BankPaymentMethod.UNKNOWN, null).nominalOnly());
    }

    @Test public void commandAcceptanceIsSeparateFromFinancialConfirmation() {
        var accepted = new BankSubmissionResult(SubmissionDisposition.ACCEPTED, "CANCEL_ACKNOWLEDGED", "cmd-1", null, null);
        assertNull(accepted.observation());
        var uncertain = new BankSubmissionResult(SubmissionDisposition.UNKNOWN, "TRANSPORT_UNCERTAIN", null, review(), null);
        assertEquals(BankChargeStatus.REVIEW, uncertain.observation().status());
        assertThrows(IllegalArgumentException.class, () -> new BankSubmissionResult(SubmissionDisposition.NOT_SENT, "AUTH_FAILED", "cmd-1", null, null));
        assertThrows(IllegalArgumentException.class, () -> new BankSubmissionResult(SubmissionDisposition.NOT_SENT, "AUTH_FAILED", null, review(), null));
        assertThrows(IllegalArgumentException.class, () -> new BankSubmissionResult(SubmissionDisposition.UNKNOWN, "private response body", null, null, null));
    }

    @Test public void incompleteAndMismatchedObservationsRemainAvailableForHostReview() {
        assertNull(review().handle());
        assertNull(review().nominalAmount());
        var mismatch = new BankChargeObservation(BankChargeStatus.REVIEW, "UNRECOGNIZED", null, "DIFFERENT-REFERENCE",
                null, null, null, null, null, null, new BankProviderEvidence(1, "test.json.v1", "{\"private-evidence\":true}"));
        assertEquals("DIFFERENT-REFERENCE", mismatch.reference());
        assertNull(mismatch.handle());
    }

    @Test public void sensitiveContractValuesHaveRedactedDiagnostics() {
        var context = preparation(); var request = request(); var prepared = prepared(context, request);
        var handle = BankChargeHandle.of(1, prepared, "private-id", "test.v1", "{\"private-handle\":true}");
        for (Object value : new Object[]{context, context.connection(), request, request.payer(), request.payer().address(), prepared,
                execution(context, prepared), handle, new BankProviderEvidence(1, "test.v1", "private-evidence"),
                new BankPaymentInstructions("private-line", null, null, null), new BankDocument("application/pdf", "private-document".getBytes(StandardCharsets.UTF_8))}) {
            assertTrue(value.toString().contains("REDACTED"));
            assertFalse(value.toString().toLowerCase().contains("private"));
        }
    }

    @Test public void twoSyntheticProvidersUseTheSameTypedSpiWithoutBankSpecificModels() {
        for (String key : new String[]{"test.alpha", "test.beta"}) {
            var plugin = new ContractBankPlugin(key);
            assertTrue(plugin instanceof PluginAdapter);
            assertTrue(plugin instanceof BankChargeCancellation);
            assertTrue(plugin instanceof BankChargeRecovery);
            assertTrue(plugin instanceof BankChargeDocuments);
            var context = preparation(key, "{\"local-scope\":true}", BankChargeMode.BANK_SLIP);
            var prepared = plugin.prepare(context, request());
            var execution = execution(context, prepared);
            var handle = BankChargeHandle.of(1, prepared, "000001", key + ".handle.v1", "{}");
            try (var credential = new CredentialMaterial("synthetic-test-only".getBytes(StandardCharsets.UTF_8))) {
                assertEquals(SubmissionDisposition.NOT_SENT, plugin.issue(execution, prepared, credential).disposition());
                assertEquals(SubmissionDisposition.NOT_SENT, plugin.cancel(execution, handle, credential).disposition());
                assertEquals(BankChargeStatus.REVIEW, plugin.query(execution, handle, credential).status());
                assertEquals(BankChargeStatus.REVIEW, plugin.recover(execution, prepared, credential).status());
                assertEquals("application/pdf", plugin.pdf(execution, handle, credential).mediaType());
                assertEquals(PluginStatus.DENIED, plugin.invoke(execution.invocation(), credential).status());
            }
        }
    }

    @Test public void providerIdentityIsCheckedAgainstTheInstalledImplementation() {
        var alpha = new ContractBankPlugin("test.alpha");
        var beta = new ContractBankPlugin("test.beta");
        var context = preparation("test.beta", "{}", BankChargeMode.BANK_SLIP);
        var prepared = beta.prepare(context, request());
        var execution = execution(context, prepared);
        var handle = BankChargeHandle.of(1, prepared, "000001", "test.beta.handle.v1", "{}");
        execution.requireService("test.beta");
        assertThrows(IllegalArgumentException.class, () -> execution.requireService("test.alpha"));
        assertThrows(IllegalArgumentException.class, () -> alpha.issue(execution, prepared, null));
        assertThrows(IllegalArgumentException.class, () -> alpha.query(execution, handle, null));
        assertThrows(IllegalArgumentException.class, () -> alpha.cancel(execution, handle, null));
        assertThrows(IllegalArgumentException.class, () -> alpha.recover(execution, prepared, null));
        assertThrows(IllegalArgumentException.class, () -> alpha.pdf(execution, handle, null));
    }
}
