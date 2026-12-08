package com.iservport.plugin.domain.api;

import com.iservport.plugin.domain.PluginValues;
import java.util.Objects;

/** One ordinary immutable document revision; no URL or caller-selected subscriber identity. */
public record UsageDocumentImport(int instanceId,String storageId,String sha256,String parserVersion,
        String provider,String account,String sourceRevision,UsagePeriod period) {
    public UsageDocumentImport {
        PluginValues.positive(instanceId); storageId=PluginValues.text(storageId,32);
        if (sha256==null || !sha256.matches("[0-9a-fA-F]{64}")) throw new IllegalArgumentException("INVALID_SHA256");
        sha256=sha256.toLowerCase(java.util.Locale.ROOT); parserVersion=PluginValues.text(parserVersion,128);
        provider=PluginValues.text(provider,128); account=PluginValues.text(account,128);
        sourceRevision=PluginValues.text(sourceRevision,128); Objects.requireNonNull(period);
    }
}
