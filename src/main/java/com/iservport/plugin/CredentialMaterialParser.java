package com.iservport.plugin;

import com.fasterxml.jackson.databind.JsonNode;
import java.util.Objects;
import java.util.function.Function;

/** Installed, local JSON format. Parsed nodes and values must remain inside the credential callback.
 * The registry validates the schema before invoking the provider's business validation/parser.
 * Never retain/log material or delegate uploaded loader instructions to an SDK.
 */
public interface CredentialMaterialParser<T> {
    String schemaId();
    String schema();
    T parse(JsonNode material);

    static <T> CredentialMaterialParser<T> of(String schemaId, String schema, Function<JsonNode, T> parser) {
        Objects.requireNonNull(parser);
        return new CredentialMaterialParser<>() {
            public String schemaId() { return schemaId; }
            public String schema() { return schema; }
            public T parse(JsonNode material) { return parser.apply(material); }
        };
    }
}
