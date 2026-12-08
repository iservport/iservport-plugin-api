package com.iservport.plugin;

import com.iservport.plugin.domain.api.PluginOutcome;
import com.iservport.plugin.domain.api.UsageImportPage;
import com.iservport.plugin.domain.api.UsageImportRequest;

/** Trusted owner-only import adapter. The document orchestrator fixes bytes/parser/revision and collects all pages before committing.
 * No invented subscriber attribution or local business operation for external-only evidence. */
public interface UsageImportAdapter {
    String serviceKey();
    PluginOutcome<UsageImportPage> read(UsageImportRequest request);
    default String documentParserVersion() { return null; }
    /** Trusted parsing of a pinned ordinary document; unsupported legacy adapters fail closed. */
    default PluginOutcome<UsageImportPage> readDocument(UsageImportRequest request,
            com.iservport.plugin.domain.api.UsageDocumentInput document) {
        return PluginOutcome.failure(com.iservport.plugin.domain.enums.PluginStatus.UNAVAILABLE,"DOCUMENT_IMPORT_UNSUPPORTED");
    }
}
