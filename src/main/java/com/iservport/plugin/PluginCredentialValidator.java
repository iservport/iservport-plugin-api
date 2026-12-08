package com.iservport.plugin;

import com.iservport.plugin.domain.CredentialMaterial;
import com.iservport.plugin.domain.api.CredentialValidation;
import com.iservport.plugin.domain.api.PluginOutcome;
import com.iservport.plugin.domain.enums.CredentialAuthenticationType;
import java.util.Set;
/** Implemented by an installed trusted PluginAdapter. Parse only the explicit payload schema for each
 * declared authentication type. CredentialMaterialParsers provides local schema selection and parsing
 * shared by upload validation and use; scope each registry to this service and authentication type.
 * Never delegate arbitrary file/URL/executable credential configurations
 * to an SDK loader. Validation is local, has no I/O, and must not retain/log material. Platform OAuth
 * application secrets belong to application infrastructure, not OWNER_OAUTH_REFRESH_TOKEN payloads. */
public interface PluginCredentialValidator {
    Set<CredentialAuthenticationType> authenticationTypes();
    PluginOutcome<CredentialValidation> validateCredential(CredentialAuthenticationType type, CredentialMaterial material);
}
