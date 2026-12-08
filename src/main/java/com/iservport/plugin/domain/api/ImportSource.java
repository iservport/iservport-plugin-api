package com.iservport.plugin.domain.api;

import com.iservport.plugin.domain.PluginValues;

/** Stable supplier/account/document/record identity and immutable revision; recordId must remain stable across reordered/overlapping exports; documentId is provenance, not a second consumption identity. Hashes alone do not deduplicate exports. */
public record ImportSource(String provider, String account, String documentId, String recordId, String revision) {
    public ImportSource {
        provider=PluginValues.text(provider,128); account=PluginValues.text(account,128);
        documentId=PluginValues.text(documentId,128); recordId=PluginValues.text(recordId,128);
        revision=PluginValues.text(revision,128);
    }
}
