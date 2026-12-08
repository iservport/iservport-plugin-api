package com.iservport.plugin;

import com.fasterxml.jackson.core.JsonFactory;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.StreamReadConstraints;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.iservport.plugin.domain.CredentialMaterial;
import com.iservport.plugin.domain.PluginFailure;
import com.iservport.plugin.domain.enums.PluginStatus;
import com.networknt.schema.JsonSchema;
import com.networknt.schema.JsonSchemaFactory;
import com.networknt.schema.SchemaValidatorsConfig;
import com.networknt.schema.SpecVersion;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;

/** Immutable registry scoped to one installed adapter and authentication type.
 * Uploaded schemas, provider identities and executable/remote loaders are never accepted.
 * Material may name a registered schemaId, or must match exactly one registered schema.
 */
public final class CredentialMaterialParsers<T> {
    private static final int MAX_BYTES = 65536;
    private static final String DIALECT = "https://json-schema.org/draft/2020-12/schema";
    private static final ObjectMapper JSON = mapper();
    private final Map<String, Entry<T>> entries;
    private final String schema;

    private record Entry<T>(CredentialMaterialParser<T> parser, JsonSchema validator, ObjectNode descriptor) {}

    public static <T> CredentialMaterialParsers<T> of(String schemaId, String schema, Function<JsonNode, T> parser) {
        return new CredentialMaterialParsers<>(List.of(CredentialMaterialParser.of(schemaId, schema, parser)));
    }

    private static ObjectMapper mapper() {
        JsonFactory factory = new JsonFactory();
        factory.setStreamReadConstraints(StreamReadConstraints.builder()
                .maxNestingDepth(32).maxStringLength(MAX_BYTES).maxNumberLength(128).build());
        factory.enable(JsonParser.Feature.STRICT_DUPLICATE_DETECTION);
        return new ObjectMapper(factory).enable(DeserializationFeature.FAIL_ON_TRAILING_TOKENS);
    }

    public CredentialMaterialParsers(List<? extends CredentialMaterialParser<T>> parsers) {
        if (parsers == null || parsers.isEmpty() || parsers.size() > 32)
            throw new IllegalArgumentException("CREDENTIAL_PARSERS_REQUIRED");
        Map<String, Entry<T>> registered = new LinkedHashMap<>();
        try {
            for (CredentialMaterialParser<T> parser : parsers) {
                String id = Objects.requireNonNull(parser).schemaId();
                if (id == null || !id.matches("[a-z][a-z0-9._-]{0,127}") || registered.containsKey(id))
                    throw new IllegalArgumentException();
                String source = parser.schema();
                if (source == null || source.length() > MAX_BYTES) throw new IllegalArgumentException();
                JsonNode node = JSON.readTree(source);
                if (node == null || !node.isObject() || !"object".equals(node.path("type").asText()) ||
                        !node.path("properties").isObject() || node.path("properties").has("schemaId"))
                    throw new IllegalArgumentException();
                localSchema(node);
                ObjectNode descriptor = (ObjectNode) node;
                descriptor.put("$schema", DIALECT);
                ObjectNode selector = JSON.createObjectNode().put("type", "string").put("const", id);
                ((ObjectNode) descriptor.get("properties")).set("schemaId", selector);
                JsonSchema validator = JsonSchemaFactory.getInstance(SpecVersion.VersionFlag.V202012)
                        .getSchema(descriptor, SchemaValidatorsConfig.builder().formatAssertionsEnabled(true).build());
                validator.initializeValidators();
                registered.put(id, new Entry<>(parser, validator, descriptor));
            }
        } catch (IOException | RuntimeException failure) {
            throw new IllegalArgumentException("CREDENTIAL_PARSER_SCHEMA_INVALID");
        }
        entries = Map.copyOf(registered);
        if (registered.size() == 1) schema = registered.values().iterator().next().descriptor().toString();
        else {
            // Keep the object/properties envelope expected by the existing upload UI.
            ObjectNode combined = JSON.createObjectNode().put("$schema", DIALECT).put("type", "object");
            combined.putObject("properties");
            var alternatives = combined.putArray("oneOf");
            registered.values().forEach(entry -> alternatives.add(entry.descriptor()));
            schema = combined.toString();
        }
    }

    /** Nonsecret descriptor used by the existing management schema/upload flow. */
    public String schema() { return schema; }

    /** Does not close the caller-owned material; copied bytes are cleared on every path.
     * Exceptions are replaced without causes: JSON/schema/provider diagnostics can contain secrets.
     */
    public T parse(CredentialMaterial material) {
        byte[] bytes = null;
        try {
            if (material == null || material.size() == 0 || material.size() > MAX_BYTES) invalid();
            bytes = material.copy();
            JsonNode node = JSON.readTree(bytes);
            if (node == null || !node.isObject()) invalid();
            Entry<T> selected;
            if (node.has("schemaId")) {
                JsonNode selector = node.get("schemaId");
                if (!selector.isTextual()) invalid();
                selected = entries.get(selector.textValue());
                if (selected == null) throw rejected("CREDENTIAL_MATERIAL_SCHEMA_UNSUPPORTED");
                if (!selected.validator().validate(node).isEmpty()) invalid();
            } else {
                List<Entry<T>> matches = new ArrayList<>();
                for (Entry<T> entry : entries.values())
                    if (entry.validator().validate(node).isEmpty()) matches.add(entry);
                if (matches.isEmpty()) invalid();
                if (matches.size() != 1) throw rejected("CREDENTIAL_MATERIAL_SCHEMA_AMBIGUOUS");
                selected = matches.get(0);
            }
            ObjectNode payload = ((ObjectNode) node).deepCopy();
            payload.remove("schemaId");
            try {
                return Objects.requireNonNull(selected.parser().parse(payload));
            } catch (RuntimeException failure) {
                // Even a provider-thrown PluginFailure must not expose its original message/cause.
                throw rejected("CREDENTIAL_MATERIAL_INVALID");
            }
        } catch (PluginFailure failure) {
            throw failure;
        } catch (IOException | RuntimeException failure) {
            throw rejected("CREDENTIAL_MATERIAL_INVALID");
        } finally {
            if (bytes != null) Arrays.fill(bytes, (byte) 0);
        }
    }

    /** Credential descriptors use self-contained schemas; references never trigger network I/O. */
    private static void localSchema(JsonNode node) {
        if (node.isObject()) {
            var fields = node.fields();
            while (fields.hasNext()) {
                var field = fields.next();
                String key = field.getKey();
                if (key.equals("$ref") || key.equals("$dynamicRef") || key.equals("$recursiveRef") ||
                        key.equals("$id") || (key.equals("$schema") && !DIALECT.equals(field.getValue().asText())))
                    throw new IllegalArgumentException();
                localSchema(field.getValue());
            }
        } else if (node.isArray()) node.forEach(CredentialMaterialParsers::localSchema);
    }

    private static void invalid() { throw rejected("CREDENTIAL_MATERIAL_INVALID"); }
    private static PluginFailure rejected(String code) { return new PluginFailure(PluginStatus.INVALID, code); }
}
