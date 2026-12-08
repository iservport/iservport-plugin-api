package com.iservport.plugin.domain.api;

import com.iservport.plugin.domain.PluginValues;
/** Backend-only storage receipt. Not a management DTO.
 * wrappingKeyId identifies the exact immutable wrapping-key version, never a mutable alias.
 * No wrapped data key, ciphertext, secret value or user-selected location is carried here.
 */
@com.fasterxml.jackson.annotation.JsonIgnoreType
public record VaultMetadata(String materialReference, String wrappingKeyId, String wrappingAlgorithm) {
    public VaultMetadata {
        materialReference=PluginValues.text(materialReference,512);
        wrappingKeyId=PluginValues.text(wrappingKeyId,255);
        wrappingAlgorithm=PluginValues.text(wrappingAlgorithm,64);
    }
    @Override public String toString(){return "VaultMetadata[REDACTED]";}
}
