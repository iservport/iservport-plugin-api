package com.iservport.plugin;

import com.iservport.plugin.domain.enums.CredentialAuthenticationType;
import java.util.Map;

/** Optional installed-adapter capability. Local, nonsecret JSON schemas only; no I/O.
 * Configuration must reject secret fields and arbitrary file/URL/executable credential loaders.
 * Credential schemas must agree with PluginCredentialValidator's authentication type allowlist.
 * A CredentialMaterialParsers registry supplies the same descriptor used for parsing, including
 * optional schemaId selection and oneOf alternatives for multiple registered material formats.
 * This descriptor supplies no OAuth transport or provider connection guarantee. */
public interface PluginManagementSchema {
    String configurationSchema();
    Map<CredentialAuthenticationType, String> credentialSchemas();
}
