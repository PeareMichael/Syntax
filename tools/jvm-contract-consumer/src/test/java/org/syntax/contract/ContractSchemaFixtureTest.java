package org.syntax.contract;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.networknt.schema.JsonSchema;
import com.networknt.schema.JsonSchemaFactory;
import com.networknt.schema.InputFormat;
import com.networknt.schema.SpecVersion;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

class ContractSchemaFixtureTest {
    static JsonSchema protocol, manifest, publisher, catalogueSchema;
    static JsonNode index, descriptor, catalogue, protocolSchema;
    static final JsonSchemaFactory FACTORY = JsonSchemaFactory.getInstance(SpecVersion.VersionFlag.V202012);

    static JsonSchema schema(String path) {
        return FACTORY.getSchema(PinnedContract.json(path));
    }

    @BeforeAll static void load() {
        PinnedContract.verifyPins();
        index = PinnedContract.json("contracts/fixtures/fixture-set.json");
        descriptor = PinnedContract.json("contracts/host-contract.json");
        catalogue = PinnedContract.json("contracts/plugin-capabilities.json");
        protocolSchema = PinnedContract.json("schemas/plugin-protocol.schema.json");
        protocol = schema("schemas/plugin-protocol.schema.json");
        manifest = schema("schemas/plugin-manifest.schema.json");
        publisher = schema("schemas/publisher-statement.schema.json");
        catalogueSchema = schema("schemas/plugin-capability-catalogue.schema.json");
    }

    static void valid(JsonSchema schema, String path) {
        var errors = schema.validate(PinnedContract.json(path));
        assertTrue(errors.isEmpty(), () -> path + " rejected: " + errors);
    }
    static void invalid(JsonSchema schema, String path) {
        var errors = schema.validate(PinnedContract.text(path), InputFormat.JSON);
        assertFalse(errors.isEmpty(), () -> path + " unexpectedly passed");
    }

    @Test void allFiveImmutableBlobPinsMatch() {
        assertEquals(5, PinnedContract.verifyPins().size());
    }

    @Test void descriptorAndFixtureIndexVersionsAgree() {
        assertEquals("syntax.plugin-host", descriptor.path("contractId").asText());
        assertEquals("0.2.0-draft", descriptor.path("contractVersion").asText());
        assertEquals("0.2.0-draft", index.path("version").asText());
        assertEquals("0.2.0-draft", index.path("contractVersion").asText());
        assertEquals("syntax.plugin/1", index.path("protocol").asText());
        assertEquals("1.1.0", descriptor.path("hostApi").path("version").asText());
        assertEquals("1.1.0-draft", descriptor.path("capabilityCatalogue").path("version").asText());
        assertEquals(descriptor.path("capabilityCatalogue").path("version").asText(), catalogue.path("version").asText());
    }

    @Test void catalogueSchemaAndExactMethodParity() {
        var errors = catalogueSchema.validate(catalogue);
        assertTrue(errors.isEmpty(), () -> "catalogue schema rejected: " + errors);
        Set<String> catalogueMethods = new TreeSet<>();
        Set<String> capabilityIds = new TreeSet<>();
        for (JsonNode capability : catalogue.path("capabilities")) {
            String id = capability.path("id").asText();
            assertTrue(capabilityIds.add(id), "duplicate capability ID " + id);
            assertFalse(capability.path("defaultGrant").asBoolean(), "capabilities must default deny");
            for (JsonNode method : capability.path("methods")) {
                assertTrue(catalogueMethods.add(method.asText()), "method owned by multiple capabilities: " + method);
            }
        }
        Set<String> requestMethods = new TreeSet<>();
        protocolSchema.at("/$defs/request/properties/method/enum").forEach(n -> requestMethods.add(n.asText()));
        assertEquals(requestMethods, catalogueMethods, "catalogue method mapping must exactly match request allowlist");

        Set<String> lifecycleIds = new TreeSet<>();
        protocolSchema.at("/$defs/event/oneOf/0/properties/params/properties/grantedCapabilities/items/properties/id/enum")
            .forEach(n -> lifecycleIds.add(n.asText()));
        Set<String> permissionIds = new TreeSet<>();
        protocolSchema.at("/$defs/event/oneOf/2/properties/params/properties/capabilityId/enum")
            .forEach(n -> permissionIds.add(n.asText()));
        assertEquals(capabilityIds, lifecycleIds, "lifecycle.start capability IDs drifted");
        assertEquals(capabilityIds, permissionIds, "permission_changed capability IDs drifted");
        assertTrue(capabilityIds.contains("diagnostics.report.present"));
    }

    @Test void indexedPositiveFixturesPassTheirSchemas() {
        for (JsonNode fixture : index.path("positiveFixtures")) {
            String path = fixture.asText();
            JsonSchema selected = path.contains("manifest.") ? manifest
                : path.contains("publisher-statement.") ? publisher : protocol;
            valid(selected, path);
        }
    }

    @Test void indexedNegativeSchemaFixturesAreRejected() {
        for (JsonNode fixture : index.path("negativeSchemaFixtures")) {
            String path = fixture.asText();
            JsonSchema selected = path.contains("manifest.") ? manifest
                : path.contains("publisher-statement.") ? publisher : protocol;
            invalid(selected, path);
        }
    }

    @Test void indexedNegativeSemanticManifestFixturesRemainSchemaValidButFailSemantics() {
        for (JsonNode fixture : index.path("negativeSemanticFixtures")) {
            String path = fixture.asText();
            JsonNode value = PinnedContract.json(path);
            assertTrue(manifest.validate(value).isEmpty(), path + " should be schema-valid");
            List<String> semanticErrors = new ArrayList<>();
            Set<String> requested = new HashSet<>();
            for (JsonNode cap : value.path("requestedCapabilities")) {
                if (!requested.add(cap.path("id").asText())) semanticErrors.add("duplicate capability ID");
            }
            Set<String> filePaths = new HashSet<>();
            for (JsonNode file : value.path("files")) filePaths.add(file.path("path").asText());
            if (!filePaths.contains(value.path("entry").asText())) semanticErrors.add("entrypoint not in inventory");
            String minimum = value.at("/hostApi/minimum").asText();
            String maximum = value.at("/hostApi/maximumExclusive").asText();
            if (compareSemver(minimum, maximum) >= 0) semanticErrors.add("invalid host API range");
            String expectedReason = path.contains("duplicate-capability-id") ? "duplicate capability ID"
                : path.contains("invalid-api-range") ? "invalid host API range"
                : path.contains("entry-not-in-inventory") ? "entrypoint not in inventory" : null;
            assertNotNull(expectedReason, "unrecognised semantic fixture " + path);
            assertTrue(semanticErrors.contains(expectedReason),
                path + " did not fail for its intended semantic reason; observed " + semanticErrors);
        }
    }

    static int compareSemver(String left, String right) {
        String[] a = left.split("[.]", -1), b = right.split("[.]", -1);
        if (a.length != 3 || b.length != 3) return 0;
        for (int i = 0; i < 3; i++) {
            try {
                int cmp = Long.compare(Long.parseLong(a[i]), Long.parseLong(b[i]));
                if (cmp != 0) return cmp;
            } catch (NumberFormatException e) { return 0; }
        }
        return 0;
    }

    @Test void everyIndexedFixturePathExistsInPinnedSnapshot() {
        List<String> paths = new ArrayList<>();
        for (String key : List.of("schemas", "positiveFixtures", "negativeSchemaFixtures", "negativeSemanticFixtures")) {
            index.path(key).forEach(n -> paths.add(n.asText()));
        }
        for (String key : List.of("catalogue", "hostileArchiveCaseIndex", "jcsCanonicalizationVector",
                "jcsReferenceVectors", "jcsNumberSerializationVectors")) {
            if (index.hasNonNull(key)) paths.add(index.path(key).asText());
        }
        for (String path : paths) {
            assertDoesNotThrow(() -> PinnedContract.git("cat-file", "-e", PinnedContract.PIN + ":" + path),
                "missing pinned fixture/schema " + path);
        }
        assertEquals(44, index.path("hostileArchiveCaseCount").asInt());
        assertEquals(6, index.path("jcsReferenceVectorCount").asInt());
        assertEquals(26, index.path("jcsNumberSerializationVectorCount").asInt());
    }

    @Test void diagnosticsRequestAndResponseFixturesAreMinimal() {
        JsonNode request = PinnedContract.json("contracts/fixtures/protocol.request-diagnostics-report.json");
        JsonNode response = PinnedContract.json("contracts/fixtures/protocol.response-diagnostics-report.json");
        assertTrue(protocol.validate(request).isEmpty(), "pinned diagnostics request must satisfy protocol schema");
        ObjectNode extraParameter = (ObjectNode) request.deepCopy();
        extraParameter.with("params").put("unexpected", true);
        assertFalse(protocol.validate(extraParameter).isEmpty(), "diagnostics request must reject unknown parameters");
        ObjectNode unsupportedLevel = (ObjectNode) request.deepCopy();
        unsupportedLevel.with("params").put("detailLevel", "full");
        assertFalse(protocol.validate(unsupportedLevel).isEmpty(), "diagnostics detail level must be constrained");
        assertEquals("diagnostics.report.present", request.path("method").asText());
        assertTrue(Set.of("overview", "detailed").contains(request.at("/params/detailLevel").asText()));
        assertEquals(Set.of("protocol", "type", "id", "ok", "result"),
            iterableFields(response.fieldNames()));
        assertEquals(Set.of("reportId", "presentation"), iterableFields(response.path("result").fieldNames()));
        assertEquals("accepted", response.at("/result/presentation").asText());
        assertFalse(response.toString().toLowerCase(Locale.ROOT).contains("reportdata"));
    }

    static Set<String> iterableFields(Iterator<String> fields) {
        Set<String> result = new HashSet<>(); fields.forEachRemaining(result::add); return result;
    }
}
