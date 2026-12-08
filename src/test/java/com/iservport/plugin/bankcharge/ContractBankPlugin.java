package com.iservport.plugin.bankcharge;

import com.iservport.plugin.bankcharge.domain.api.BankChargeCapabilities;
import com.iservport.plugin.bankcharge.domain.api.BankChargeHandle;
import com.iservport.plugin.bankcharge.domain.api.BankChargeObservation;
import com.iservport.plugin.bankcharge.domain.api.BankChargeRequest;
import com.iservport.plugin.bankcharge.domain.api.BankConnectionSnapshot;
import com.iservport.plugin.bankcharge.domain.api.BankDocument;
import com.iservport.plugin.bankcharge.domain.api.BankExecutionContext;
import com.iservport.plugin.bankcharge.domain.api.BankPreparationContext;
import com.iservport.plugin.bankcharge.domain.api.BankSubmissionResult;
import com.iservport.plugin.bankcharge.domain.api.PreparedBankCharge;
import com.iservport.plugin.bankcharge.domain.enums.BankChargeCapability;
import com.iservport.plugin.bankcharge.domain.enums.BankChargeMode;
import com.iservport.plugin.bankcharge.domain.enums.BankChargeStatus;
import com.iservport.plugin.bankcharge.domain.enums.DocumentSpecies;
import com.iservport.plugin.bankcharge.domain.enums.SubmissionDisposition;
import com.iservport.plugin.domain.CredentialMaterial;
import com.iservport.plugin.domain.api.ConfigurationValidation;
import com.iservport.plugin.domain.api.PluginDefinition;
import com.iservport.plugin.domain.api.PluginInvocation;
import com.iservport.plugin.domain.api.PluginOutcome;
import com.iservport.plugin.domain.api.PluginResult;
import com.iservport.plugin.domain.enums.PluginStatus;
import java.util.Set;

/** Offline contract fixture for two synthetic providers. It never reports a successful dispatch. */
final class ContractBankPlugin implements BankChargePlugin, BankChargeCancellation, BankChargeRecovery, BankChargeDocuments {
    private final String key;
    ContractBankPlugin(String key) { this.key = key; }
    public PluginDefinition definition() { return new PluginDefinition(key, Set.of("connection.use"), 1, key + ".v1", true); }
    public PluginOutcome<ConfigurationValidation> validateConfiguration(int schema, String configuration) {
        return schema == 1 && "{}".equals(configuration)
                ? PluginOutcome.ok(new ConfigurationValidation(true, "OK"))
                : PluginOutcome.failure(PluginStatus.INVALID, "TEST_CONFIGURATION_INVALID");
    }
    public PluginOutcome<PluginResult> invoke(PluginInvocation input, CredentialMaterial credential) {
        return PluginOutcome.failure(PluginStatus.DENIED, "USE_DURABLE_BANK_SERVICE");
    }
    public PluginOutcome<PluginResult> recover(PluginInvocation input, CredentialMaterial credential) {
        return PluginOutcome.failure(PluginStatus.DENIED, "USE_DURABLE_BANK_SERVICE");
    }
    public BankChargeCapabilities capabilities(BankConnectionSnapshot connection) {
        if (!key.equals(connection.serviceKey())) throw new IllegalArgumentException("BANK_CHARGE_CONTRACT_INVALID");
        return new BankChargeCapabilities(Set.of(BankChargeCapability.CANCELLATION, BankChargeCapability.REFERENCE_RECOVERY,
                BankChargeCapability.PDF), Set.of(BankChargeMode.BANK_SLIP, BankChargeMode.BANK_SLIP_WITH_PIX), Set.of(DocumentSpecies.RECIBO));
    }
    public PreparedBankCharge prepare(BankPreparationContext context, BankChargeRequest request) {
        BankChargeCapabilities support = capabilities(context.connection());
        if (!support.modes().contains(context.preferences().mode()) ||
                !support.documentSpecies().contains(request.documentSpecies())) throw new IllegalArgumentException("BANK_CHARGE_CONTRACT_INVALID");
        return PreparedBankCharge.of(1, context, request, key + ".payload.v1", "{\"synthetic\":true}");
    }
    public BankSubmissionResult issue(BankExecutionContext context, PreparedBankCharge prepared, CredentialMaterial credential) {
        context.requireService(key);
        context.requirePrepared(prepared);
        return new BankSubmissionResult(SubmissionDisposition.NOT_SENT, "TEST_NOT_DISPATCHED", null, null, null);
    }
    public BankChargeObservation query(BankExecutionContext context, BankChargeHandle charge, CredentialMaterial credential) {
        context.requireService(key);
        context.requireHandle(charge);
        return review();
    }
    public BankSubmissionResult cancel(BankExecutionContext context, BankChargeHandle charge, CredentialMaterial credential) {
        context.requireService(key);
        context.requireHandle(charge);
        return new BankSubmissionResult(SubmissionDisposition.NOT_SENT, "TEST_NOT_DISPATCHED", null, null, null);
    }
    public BankChargeObservation recover(BankExecutionContext context, PreparedBankCharge prepared, CredentialMaterial credential) {
        context.requireService(key);
        context.requirePrepared(prepared);
        return review();
    }
    public BankDocument pdf(BankExecutionContext context, BankChargeHandle charge, CredentialMaterial credential) {
        context.requireService(key);
        context.requireHandle(charge);
        return new BankDocument("application/pdf", "%PDF-synthetic".getBytes(java.nio.charset.StandardCharsets.UTF_8));
    }
    private BankChargeObservation review() {
        return new BankChargeObservation(BankChargeStatus.REVIEW, null, null, null, null, null, null, null, null, null, null);
    }
}
