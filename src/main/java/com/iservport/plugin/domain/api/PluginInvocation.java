package com.iservport.plugin.domain.api;

import com.iservport.plugin.domain.PluginFailure;
import com.iservport.plugin.domain.PluginValues;
import com.iservport.plugin.domain.enums.PluginStatus;

import java.util.Map;
import java.util.UUID;
import java.util.Objects;
/** Durable invocationId is reused across retries/recovery. attemptId identifies one physical dispatch.
 * Fingerprint covers canonical business input (not secrets); changed input on replay is CONFLICT. */
public record PluginInvocation(UUID invocationId, UUID attemptId, PluginAccessContext access,
        String operation, String resource, String inputFingerprint, Map<String,String> parameters,
        CredentialReference credential) {
    public PluginInvocation {
        Objects.requireNonNull(invocationId); Objects.requireNonNull(attemptId); Objects.requireNonNull(access);
        operation=PluginValues.text(operation,128); resource=PluginValues.text(resource,128);
        inputFingerprint=PluginValues.text(inputFingerprint,128); parameters=Map.copyOf(parameters);
        if (!access.operations().contains(operation) || !access.resources().contains(resource))
            throw new PluginFailure(PluginStatus.DENIED,"INVOCATION_SCOPE");
    }
}
