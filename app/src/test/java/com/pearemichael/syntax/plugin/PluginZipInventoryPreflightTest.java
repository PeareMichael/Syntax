package com.pearemichael.syntax.plugin;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.io.File;
import java.io.FileOutputStream;
import java.io.RandomAccessFile;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.Signature;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

/** JVM-only package structure and non-admission boundary tests. */
public class PluginZipInventoryPreflightTest {
    @Rule public TemporaryFolder temporary = new TemporaryFolder();

    @Test public void acceptsOnlyMatchingBoundedPayloadInventoryAsPreflight() throws Exception {
        byte[] payload = "export default 1;".getBytes(StandardCharsets.UTF_8);
        File archive = packageFile("plugin/main.js", payload);
        Map<String, PluginZipInventoryPreflight.ExpectedFile> expected = new HashMap<>();
        expected.put("plugin/main.js", new PluginZipInventoryPreflight.ExpectedFile(
                payload.length, sha256(payload)));

        PluginZipInventoryPreflight.Result result =
                PluginZipInventoryPreflight.inspect(archive, expected);

        assertTrue(result.valid);
        assertEquals("inventory-preflight-only-not-admitted", result.reason);
        assertEquals(1, result.payloadFiles);
        assertEquals(payload.length, result.payloadBytes);
    }

    @Test public void rejectsPayloadDigestMismatch() throws Exception {
        byte[] payload = "actual".getBytes(StandardCharsets.UTF_8);
        File archive = packageFile("plugin/main.js", payload);
        Map<String, PluginZipInventoryPreflight.ExpectedFile> expected = Collections.singletonMap(
                "plugin/main.js", new PluginZipInventoryPreflight.ExpectedFile(
                        payload.length, sha256("different".getBytes(StandardCharsets.UTF_8))));

        PluginZipInventoryPreflight.Result result =
                PluginZipInventoryPreflight.inspect(archive, expected);

        assertFalse(result.valid);
        assertEquals("payload-digest-mismatch", result.reason);
    }

    @Test public void rejectsUndeclaredPayload() throws Exception {
        File archive = packageFile("plugin/extra.js", new byte[] {1, 2, 3});
        PluginZipInventoryPreflight.Result result =
                PluginZipInventoryPreflight.inspect(archive, Collections.emptyMap());

        assertFalse(result.valid);
        assertEquals("undeclared-payload-file", result.reason);
    }

    @Test public void rejectsMissingPayload() throws Exception {
        File archive = packageFile(null, null);
        Map<String, PluginZipInventoryPreflight.ExpectedFile> expected = Collections.singletonMap(
                "plugin/missing.js", new PluginZipInventoryPreflight.ExpectedFile(1,
                        sha256(new byte[] {1})));

        PluginZipInventoryPreflight.Result result =
                PluginZipInventoryPreflight.inspect(archive, expected);

        assertFalse(result.valid);
        assertEquals("missing-payload-file", result.reason);
    }

    @Test public void rejectsUnsafeArchivePath() throws Exception {
        File archive = packageFile("../escape.js", new byte[] {1});
        PluginZipInventoryPreflight.Result result =
                PluginZipInventoryPreflight.inspect(archive, Collections.emptyMap());

        assertFalse(result.valid);
        assertEquals("unsafe-entry-path", result.reason);
    }


    @Test public void strictInspectorAcceptsMatchingArchiveStructureAndInventory() throws Exception {
        byte[] payload = "strict-payload".getBytes(StandardCharsets.UTF_8);
        File archive = packageFile("plugin/main.js", payload);
        Map<String, PluginStrictZipArchiveInspector.ExpectedFile> expected = Collections.singletonMap(
                "plugin/main.js", new PluginStrictZipArchiveInspector.ExpectedFile(
                        payload.length, sha256(payload)));

        PluginStrictZipArchiveInspector.Result result =
                PluginStrictZipArchiveInspector.inspect(archive, expected);

        assertTrue(result.valid);
        assertEquals("strict-zip-structure-and-inventory-valid-not-admitted", result.reason);
        assertEquals(1, result.payloadFiles);
    }

    @Test public void strictInspectorRejectsPayloadDigestMismatch() throws Exception {
        byte[] payload = "actual".getBytes(StandardCharsets.UTF_8);
        File archive = packageFile("plugin/main.js", payload);
        Map<String, PluginStrictZipArchiveInspector.ExpectedFile> expected = Collections.singletonMap(
                "plugin/main.js", new PluginStrictZipArchiveInspector.ExpectedFile(
                        payload.length, sha256("different".getBytes(StandardCharsets.UTF_8))));

        PluginStrictZipArchiveInspector.Result result =
                PluginStrictZipArchiveInspector.inspect(archive, expected);

        assertFalse(result.valid);
        assertEquals("payload-digest-mismatch", result.reason);
    }

    @Test public void strictInspectorRejectsPrependedData() throws Exception {
        File archive = packageFile("plugin/main.js", new byte[] {1});
        byte[] original = java.nio.file.Files.readAllBytes(archive.toPath());
        try (FileOutputStream out = new FileOutputStream(archive)) {
            out.write(new byte[] {9, 8, 7});
            out.write(original);
        }
        Map<String, PluginStrictZipArchiveInspector.ExpectedFile> expected = Collections.singletonMap(
                "plugin/main.js", new PluginStrictZipArchiveInspector.ExpectedFile(
                        1, sha256(new byte[] {1})));

        PluginStrictZipArchiveInspector.Result result =
                PluginStrictZipArchiveInspector.inspect(archive, expected);

        assertFalse(result.valid);
        assertEquals("central-directory-bounds", result.reason);
    }

    @Test public void strictInspectorRejectsCorruptCentralDirectory() throws Exception {
        File archive = packageFile("plugin/main.js", new byte[] {1});
        try (RandomAccessFile file = new RandomAccessFile(archive, "rw")) {
            long central = -1;
            for (long i = 0; i < file.length() - 4; i++) {
                file.seek(i);
                if (file.readInt() == 0x504b0102) { central = i; break; }
            }
            if (central < 0) throw new AssertionError("central directory not found");
            file.seek(central);
            file.write(new byte[] {0, 0, 0, 0});
        }
        PluginStrictZipArchiveInspector.Result result =
                PluginStrictZipArchiveInspector.inspect(archive, Collections.emptyMap());

        assertFalse(result.valid);
    }


    @Test public void strictInspectorRejectsEncryptedEntriesAndZip64Archives() throws Exception {
        byte[] payload = "encrypted-payload".getBytes(StandardCharsets.UTF_8);
        File encrypted = packageFile("plugin/main.js", payload);
        try (RandomAccessFile file = new RandomAccessFile(encrypted, "rw")) {
            long central = findCentralEntry(file, "plugin/main.js");
            assertTrue(central >= 0);
            long local = readU32LE(file, central + 42);
            writeU16LE(file, central + 8, readU16LE(file, central + 8) | 1);
            writeU16LE(file, local + 6, readU16LE(file, local + 6) | 1);
        }
        Map<String, PluginStrictZipArchiveInspector.ExpectedFile> expected = Collections.singletonMap(
                "plugin/main.js", new PluginStrictZipArchiveInspector.ExpectedFile(
                        payload.length, sha256(payload)));
        PluginStrictZipArchiveInspector.Result encryptedResult =
                PluginStrictZipArchiveInspector.inspect(encrypted, expected);
        assertFalse(encryptedResult.valid);
        assertEquals("central-directory-invalid", encryptedResult.reason);

        File zip64 = packageFile("plugin/main.js", payload);
        try (RandomAccessFile file = new RandomAccessFile(zip64, "rw")) {
            long eocd = findZipSignature(file, 0x504b0506);
            assertTrue(eocd >= 0);
            writeU32LE(file, eocd + 16, 0xffffffffL);
        }
        PluginStrictZipArchiveInspector.Result zip64Result =
                PluginStrictZipArchiveInspector.inspect(zip64, expected);
        assertFalse(zip64Result.valid);
        assertEquals("zip64-not-supported", zip64Result.reason);
    }

    @Test public void strictInspectorRejectsMultiDiskAndUnixSpecialFileEntries() throws Exception {
        byte[] payload = "multi-disk-and-special-file".getBytes(StandardCharsets.UTF_8);
        Map<String, PluginStrictZipArchiveInspector.ExpectedFile> expected = Collections.singletonMap(
                "plugin/main.js", new PluginStrictZipArchiveInspector.ExpectedFile(
                        payload.length, sha256(payload)));
        File multiDisk = packageFile("plugin/main.js", payload);
        try (RandomAccessFile file = new RandomAccessFile(multiDisk, "rw")) {
            long eocd = findZipSignature(file, 0x504b0506);
            assertTrue(eocd >= 0);
            writeU16LE(file, eocd + 4, 1);
        }
        PluginStrictZipArchiveInspector.Result diskResult =
                PluginStrictZipArchiveInspector.inspect(multiDisk, expected);
        assertFalse(diskResult.valid);
        assertEquals("multi-disk-or-entry-limit", diskResult.reason);

        File special = packageFile("plugin/main.js", payload);
        try (RandomAccessFile file = new RandomAccessFile(special, "rw")) {
            long central = findCentralEntry(file, "plugin/main.js");
            assertTrue(central >= 0);
            writeU16LE(file, central + 4, 0x0314);
            writeU32LE(file, central + 38, ((long) 0120777) << 16);
        }
        PluginStrictZipArchiveInspector.Result specialResult =
                PluginStrictZipArchiveInspector.inspect(special, expected);
        assertFalse(specialResult.valid);
        assertEquals("central-directory-invalid", specialResult.reason);
    }

    @Test public void strictInspectorRejectsCaseFoldedDuplicateAndOverlappingLocalRecords()
            throws Exception {
        byte[] first = "first".getBytes(StandardCharsets.UTF_8);
        byte[] second = "second".getBytes(StandardCharsets.UTF_8);
        File duplicate = packageFileWithPayloads(
                new String[] {"plugin/main.js", "PLUGIN/MAIN.JS"},
                new byte[][] {first, second});
        Map<String, PluginStrictZipArchiveInspector.ExpectedFile> expected = new HashMap<>();
        expected.put("plugin/main.js", new PluginStrictZipArchiveInspector.ExpectedFile(
                first.length, sha256(first)));
        expected.put("PLUGIN/MAIN.JS", new PluginStrictZipArchiveInspector.ExpectedFile(
                second.length, sha256(second)));
        PluginStrictZipArchiveInspector.Result duplicateResult =
                PluginStrictZipArchiveInspector.inspect(duplicate, expected);
        assertFalse(duplicateResult.valid);
        assertEquals("unsafe-or-duplicate-path", duplicateResult.reason);

        File overlap = packageFile("plugin/main.js", first);
        try (RandomAccessFile file = new RandomAccessFile(overlap, "rw")) {
            long manifest = findCentralEntry(file, "manifest.json");
            long payload = findCentralEntry(file, "plugin/main.js");
            assertTrue(manifest >= 0 && payload >= 0);
            writeU32LE(file, payload + 42, readU32LE(file, manifest + 42));
        }
        PluginStrictZipArchiveInspector.Result overlapResult =
                PluginStrictZipArchiveInspector.inspect(overlap,
                        Collections.singletonMap("plugin/main.js",
                                new PluginStrictZipArchiveInspector.ExpectedFile(
                                        first.length, sha256(first))));
        assertFalse(overlapResult.valid);
        assertEquals("overlapping-or-unreferenced-local-data", overlapResult.reason);
    }

    @Test public void strictInspectorRejectsCorruptDataDescriptorAndExcessiveExpansionRatio()
            throws Exception {
        byte[] payload = "descriptor-payload".getBytes(StandardCharsets.UTF_8);
        File descriptor = packageFile("plugin/main.js", payload);
        try (RandomAccessFile file = new RandomAccessFile(descriptor, "rw")) {
            long central = findCentralEntry(file, "plugin/main.js");
            assertTrue(central >= 0);
            int flags = readU16LE(file, central + 8);
            assertTrue("Deflated ZIP fixture should use a data descriptor", (flags & 8) != 0);
            long local = readU32LE(file, central + 42);
            int nameLength = readU16LE(file, local + 26);
            int extraLength = readU16LE(file, local + 28);
            long dataEnd = local + 30L + nameLength + extraLength
                    + readU32LE(file, central + 20);
            long descriptorCrc = readU32LE(file, dataEnd) == 0x08074b50L
                    ? dataEnd + 4 : dataEnd;
            writeU32LE(file, descriptorCrc, readU32LE(file, descriptorCrc) ^ 1L);
        }
        PluginStrictZipArchiveInspector.Result descriptorResult =
                PluginStrictZipArchiveInspector.inspect(descriptor,
                        Collections.singletonMap("plugin/main.js",
                                new PluginStrictZipArchiveInspector.ExpectedFile(
                                        payload.length, sha256(payload))));
        assertFalse(descriptorResult.valid);
        assertEquals("data-descriptor-mismatch", descriptorResult.reason);

        byte[] expanded = new byte[100_000];
        java.util.Arrays.fill(expanded, (byte) 'A');
        File bomb = packageFile("plugin/main.js", expanded);
        PluginStrictZipArchiveInspector.Result expansionResult =
                PluginStrictZipArchiveInspector.inspect(bomb,
                        Collections.singletonMap("plugin/main.js",
                                new PluginStrictZipArchiveInspector.ExpectedFile(
                                        expanded.length, sha256(expanded))));
        assertFalse(expansionResult.valid);
        assertEquals("central-directory-invalid", expansionResult.reason);
    }


    @Test public void strictInspectorRejectsUnsafePathVariants() throws Exception {
        // Exercise the strict inspector's path policy directly. The older inventory
        // preflight test above covers only a basic traversal case.
        String[] unsafeNames = {
                "../escape.js",
                "/plugin/escape.js",
                "plugin\\\\escape.js",
                "plugin/C:/escape.js",
                "plugin//nested.js",
                "plugin/./nested.js",
                "plugin/../escape.js",
                "plugin/trailing-dot.",
                "plugin/trailing-space ",
                "plugin/CON.txt",
                "plugin/LPT1.log"
        };
        for (String name : unsafeNames) {
            File archive = packageFile(name, new byte[] {1});
            PluginStrictZipArchiveInspector.Result result =
                    PluginStrictZipArchiveInspector.inspect(archive, Collections.emptyMap());
            assertFalse("Strict inspector accepted unsafe ZIP path: " + name, result.valid);
            assertEquals("Strict inspector returned an unexpected rejection for: " + name,
                    "unsafe-or-duplicate-path", result.reason);
        }
    }

    @Test public void strictInspectorRejectsUnsupportedCompressionAndUnexpectedCentralExtras()
            throws Exception {
        File unsupported = packageFile("plugin/main.js", new byte[] {1});
        try (RandomAccessFile file = new RandomAccessFile(unsupported, "rw")) {
            long central = findCentralEntry(file, "plugin/main.js");
            assertTrue(central >= 0);
            long local = readU32LE(file, central + 42);
            writeU16LE(file, central + 10, 99);
            writeU16LE(file, local + 8, 99);
        }
        PluginStrictZipArchiveInspector.Result unsupportedResult =
                PluginStrictZipArchiveInspector.inspect(unsupported, Collections.emptyMap());
        assertFalse(unsupportedResult.valid);
        assertEquals("central-directory-invalid", unsupportedResult.reason);

        File extra = packageFile("plugin/main.js", new byte[] {1});
        try (RandomAccessFile file = new RandomAccessFile(extra, "rw")) {
            long central = findCentralEntry(file, "plugin/main.js");
            assertTrue(central >= 0);
            writeU16LE(file, central + 30, 1);
        }
        PluginStrictZipArchiveInspector.Result extraResult =
                PluginStrictZipArchiveInspector.inspect(extra, Collections.emptyMap());
        assertFalse(extraResult.valid);
        assertEquals("central-directory-invalid", extraResult.reason);
    }

    @Test public void strictInspectorRejectsLocalNameMismatchAndFileDirectoryCollision()
            throws Exception {
        File mismatched = packageFile("plugin/main.js", new byte[] {1});
        try (RandomAccessFile file = new RandomAccessFile(mismatched, "rw")) {
            long central = findCentralEntry(file, "plugin/main.js");
            assertTrue(central >= 0);
            long local = readU32LE(file, central + 42);
            file.seek(local + 30);
            file.write('X');
        }
        PluginStrictZipArchiveInspector.Result mismatchResult =
                PluginStrictZipArchiveInspector.inspect(mismatched, Collections.emptyMap());
        assertFalse(mismatchResult.valid);
        assertEquals("local-name-mismatch", mismatchResult.reason);

        // Both entries are valid payload paths individually; together they collide
        // because one file would also need to be a parent directory.
        File collision = packageFileWithPayloads(
                new String[] {"plugin/node", "plugin/node/child.js"},
                new byte[][] {{1}, {2}});
        PluginStrictZipArchiveInspector.Result collisionResult =
                PluginStrictZipArchiveInspector.inspect(collision, Collections.emptyMap());
        assertFalse(collisionResult.valid);
        assertEquals("file-directory-collision", collisionResult.reason);
    }

    @Test public void manifestBackedPreflightDerivesInventoryAndNeverAdmits() throws Exception {
        byte[] payload = "manifest-bound".getBytes(StandardCharsets.UTF_8);
        String manifest = manifestJson(payload);
        String publisher = publisherJson(manifest, payload);
        File archive = packageFileWithMetadata(manifest, publisher, "plugin/main.js", payload);
        PluginRecord record = new PluginRecord("com.example.plugin", "org.example.plugin",
                "Example plugin", "1.0.0", "", "1.x", Collections.emptyList(),
                PluginRecord.State.AVAILABLE);
        PluginPackageDescriptor descriptor = new PluginPackageDescriptor("com.example.plugin",
                "org.example.plugin", "1.0.0", sha256(java.nio.file.Files.readAllBytes(archive.toPath())),
                archive.length());

        PluginPackagePreflightService.Result result = preflightWithPrivateStaging(archive, descriptor, record);

        assertTrue(result.reason, result.structurallyValid);
        assertFalse(result.admitted);
        assertEquals("manifest-and-publisher-statement-bound-pending-signature-verification-and-trust", result.reason);
    }

    @Test public void packagePreflightAcceptsHostSupportedCapability() throws Exception {
        byte[] payload = "supported-package-capability".getBytes(StandardCharsets.UTF_8);
        String manifest = manifestJsonWithCapability(payload, "ui.panel.present", 1);
        String publisher = publisherJson(manifest, payload);
        File archive = packageFileWithMetadata(manifest, publisher, "plugin/main.js", payload);
        PluginRecord record = new PluginRecord("com.example.plugin", "org.example.plugin",
                "Example plugin", "1.0.0", "", "1.x",
                Collections.singletonList("ui.panel.present"), PluginRecord.State.AVAILABLE);
        PluginPackageDescriptor descriptor = new PluginPackageDescriptor("com.example.plugin",
                "org.example.plugin", "1.0.0",
                sha256(java.nio.file.Files.readAllBytes(archive.toPath())), archive.length());

        PluginPackagePreflightService.Result result = preflightWithPrivateStaging(archive,
                descriptor, record, PluginCapabilityCatalog.supportedVersions());

        assertTrue(result.reason, result.structurallyValid);
        assertFalse(result.admitted);
    }

    @Test public void packagePreflightRejectsCapabilityMissingFromHostCatalogue() throws Exception {
        byte[] payload = "unsupported-package-capability".getBytes(StandardCharsets.UTF_8);
        String manifest = manifestJsonWithCapability(payload, "network.access", 1);
        String publisher = publisherJson(manifest, payload);
        File archive = packageFileWithMetadata(manifest, publisher, "plugin/main.js", payload);
        PluginRecord record = new PluginRecord("com.example.plugin", "org.example.plugin",
                "Example plugin", "1.0.0", "", "1.x",
                Collections.singletonList("network.access"), PluginRecord.State.AVAILABLE);
        PluginPackageDescriptor descriptor = new PluginPackageDescriptor("com.example.plugin",
                "org.example.plugin", "1.0.0",
                sha256(java.nio.file.Files.readAllBytes(archive.toPath())), archive.length());

        PluginPackagePreflightService.Result result = preflightWithPrivateStaging(archive,
                descriptor, record, PluginCapabilityCatalog.supportedVersions());

        assertFalse(result.structurallyValid);
        assertEquals("capability-unsupported", result.reason);
    }

    @Test public void manifestValidatorAcceptsCapabilityFromAuthoritativeHostCatalogue() throws Exception {
        byte[] payload = "supported-capability".getBytes(StandardCharsets.UTF_8);
        String manifest = manifestJsonWithCapability(payload, "ui.panel.present", 1);
        PluginRecord record = new PluginRecord("com.example.plugin", "org.example.plugin",
                "Example plugin", "1.0.0", "", "1.x",
                Collections.singletonList("ui.panel.present"), PluginRecord.State.AVAILABLE);

        PluginPackageManifestValidator.Result result = PluginPackageManifestValidator.validate(
                manifest.getBytes(StandardCharsets.UTF_8), record,
                PluginCapabilityCatalog.supportedVersions(), "1.0.0");

        assertTrue(result.reason, result.valid);
        assertEquals(3, PluginCapabilityCatalog.supportedVersions().size());
        assertFalse(PluginCapabilityCatalog.isSupported("network", 1));
    }

    @Test public void manifestValidatorRejectsUnknownCapabilityFromHostCatalogue() throws Exception {
        byte[] payload = "unknown-capability".getBytes(StandardCharsets.UTF_8);
        String manifest = manifestJsonWithCapability(payload, "network.access", 1);
        PluginRecord record = new PluginRecord("com.example.plugin", "org.example.plugin",
                "Example plugin", "1.0.0", "", "1.x",
                Collections.singletonList("network.access"), PluginRecord.State.AVAILABLE);

        PluginPackageManifestValidator.Result result = PluginPackageManifestValidator.validate(
                manifest.getBytes(StandardCharsets.UTF_8), record,
                PluginCapabilityCatalog.supportedVersions(), "1.0.0");

        assertFalse(result.valid);
        assertEquals("capability-unsupported", result.reason);
    }

    @Test public void manifestValidatorRejectsUnsupportedCapabilityVersion() throws Exception {
        byte[] payload = "unsupported-version".getBytes(StandardCharsets.UTF_8);
        String manifest = manifestJsonWithCapability(payload, "storage.private", 2);
        PluginRecord record = new PluginRecord("com.example.plugin", "org.example.plugin",
                "Example plugin", "1.0.0", "", "1.x",
                Collections.singletonList("storage.private"), PluginRecord.State.AVAILABLE);

        PluginPackageManifestValidator.Result result = PluginPackageManifestValidator.validate(
                manifest.getBytes(StandardCharsets.UTF_8), record,
                PluginCapabilityCatalog.supportedVersions(), "1.0.0");

        assertFalse(result.valid);
        assertEquals("capability-unsupported", result.reason);
    }

    @Test public void manifestValidatorRejectsCapabilitySetDifferentFromHostRecord() throws Exception {
        byte[] payload = "capability-binding".getBytes(StandardCharsets.UTF_8);
        String manifest = manifestJsonWithCapability(payload, "health.summary.read", 1);
        PluginRecord record = new PluginRecord("com.example.plugin", "org.example.plugin",
                "Example plugin", "1.0.0", "", "1.x", Collections.emptyList(),
                PluginRecord.State.AVAILABLE);

        PluginPackageManifestValidator.Result result = PluginPackageManifestValidator.validate(
                manifest.getBytes(StandardCharsets.UTF_8), record,
                PluginCapabilityCatalog.supportedVersions(), "1.0.0");

        assertFalse(result.valid);
        assertEquals("capability-record-binding-mismatch", result.reason);
    }

    @Test public void manifestValidatorRejectsDuplicateJsonKeys() throws Exception {
        byte[] payload = "duplicate".getBytes(StandardCharsets.UTF_8);
        String manifest = manifestJson(payload).replace("\"manifestVersion\":1,",
                "\"manifestVersion\":1,\"manifestVersion\":1,");
        PluginRecord record = new PluginRecord("com.example.plugin", "org.example.plugin",
                "Example plugin", "1.0.0", "", "1.x", Collections.emptyList(),
                PluginRecord.State.AVAILABLE);

        PluginPackageManifestValidator.Result result = PluginPackageManifestValidator.validate(
                manifest.getBytes(StandardCharsets.UTF_8), record, Collections.emptyMap(), "1.0.0");

        assertFalse(result.valid);
    }

    @Test public void manifestValidatorRejectsHostApiOutsideCurrentContract() throws Exception {
        byte[] payload = "compatibility".getBytes(StandardCharsets.UTF_8);
        String manifest = manifestJson(payload).replace("\"minimum\":\"1.0.0\"",
                "\"minimum\":\"1.1.0\"");
        PluginRecord record = new PluginRecord("com.example.plugin", "org.example.plugin",
                "Example plugin", "1.0.0", "", "1.x", Collections.emptyList(),
                PluginRecord.State.AVAILABLE);

        PluginPackageManifestValidator.Result result = PluginPackageManifestValidator.validate(
                manifest.getBytes(StandardCharsets.UTF_8), record, Collections.emptyMap(), "1.0.0");

        assertFalse(result.valid);
        assertEquals("host-api-incompatible", result.reason);
    }


    @Test public void publisherStatementBindsManifestAndInventoryButDoesNotClaimTrust() throws Exception {
        byte[] payload = "publisher-bound".getBytes(StandardCharsets.UTF_8);
        String manifest = manifestJson(payload);
        String publisher = publisherJson(manifest, payload);
        File archive = packageFileWithMetadata(manifest, publisher, "plugin/main.js", payload);
        PluginRecord record = new PluginRecord("com.example.plugin", "org.example.plugin",
                "Example plugin", "1.0.0", "", "1.x", Collections.emptyList(),
                PluginRecord.State.AVAILABLE);
        PluginPackageDescriptor descriptor = new PluginPackageDescriptor("com.example.plugin",
                "org.example.plugin", "1.0.0", sha256(java.nio.file.Files.readAllBytes(archive.toPath())),
                archive.length());

        PluginPackagePreflightService.Result result = preflightWithPrivateStaging(archive, descriptor, record);

        assertTrue(result.structurallyValid);
        assertFalse(result.admitted);
        assertEquals("manifest-and-publisher-statement-bound-pending-signature-verification-and-trust",
                result.reason);
    }

    @Test public void publisherStatementRejectsIdentityBindingMismatch() throws Exception {
        byte[] payload = "publisher-mismatch".getBytes(StandardCharsets.UTF_8);
        String manifest = manifestJson(payload);
        String publisher = publisherJson(manifest, payload)
                .replace("\"pluginId\":\"com.example.plugin\"",
                        "\"pluginId\":\"com.example.other\"");
        File archive = packageFileWithMetadata(manifest, publisher, "plugin/main.js", payload);
        PluginRecord record = new PluginRecord("com.example.plugin", "org.example.plugin",
                "Example plugin", "1.0.0", "", "1.x", Collections.emptyList(),
                PluginRecord.State.AVAILABLE);
        PluginPackageDescriptor descriptor = new PluginPackageDescriptor("com.example.plugin",
                "org.example.plugin", "1.0.0", sha256(java.nio.file.Files.readAllBytes(archive.toPath())),
                archive.length());

        PluginPackagePreflightService.Result result = preflightWithPrivateStaging(archive, descriptor, record);

        assertFalse(result.structurallyValid);
        assertEquals("publisher-manifest-identity-mismatch", result.reason);
    }


    @Test public void privateStagingPreflightUsesAndCleansOneHostCopy() throws Exception {
        byte[] payload = "staged-package".getBytes(StandardCharsets.UTF_8);
        String manifest = manifestJson(payload);
        String publisher = publisherJson(manifest, payload);
        File source = packageFileWithMetadata(manifest, publisher, "plugin/main.js", payload);
        File staging = temporary.newFolder("private-staging");
        PluginRecord record = new PluginRecord("com.example.plugin", "org.example.plugin",
                "Example plugin", "1.0.0", "", "1.x", Collections.emptyList(),
                PluginRecord.State.AVAILABLE);
        PluginPackageDescriptor descriptor = new PluginPackageDescriptor("com.example.plugin",
                "org.example.plugin", "1.0.0",
                sha256(java.nio.file.Files.readAllBytes(source.toPath())), source.length());

        PluginPackagePreflightService.Result result = new PluginPackagePreflightService()
                .inspectManifestBackedFromPrivateStaging(source, staging, descriptor, record,
                        Collections.emptyMap(), "1.0.0");

        assertTrue(result.reason, result.structurallyValid);
        assertFalse(result.admitted);
        assertEquals(0, staging.list().length);
    }



    @Test public void publisherSignatureVerifierChecksEd25519AndHostKeyBinding() throws Exception {
        byte[] payload = "signed-plugin".getBytes(StandardCharsets.UTF_8);
        String manifest = manifestJson(payload);
        byte[] statement = publisherJson(manifest, payload).getBytes(StandardCharsets.UTF_8);
        KeyPair pair = KeyPairGenerator.getInstance("Ed25519").generateKeyPair();
        byte[] canonical = PluginPublisherStatementValidator.canonicalizeForSignature(statement);
        Signature signer = Signature.getInstance("Ed25519");
        signer.initSign(pair.getPrivate());
        signer.update(canonical);
        byte[] signature = signer.sign();

        PluginPublisherSignatureVerifier.Result valid =
                PluginPublisherSignatureVerifier.verify(statement, signature,
                        "com.example.publisher", "test-key-not-trusted", pair.getPublic());
        assertTrue(valid.reason, valid.valid);

        byte[] tampered = signature.clone();
        tampered[0] ^= 1;
        PluginPublisherSignatureVerifier.Result invalid =
                PluginPublisherSignatureVerifier.verify(statement, tampered,
                        "com.example.publisher", "test-key-not-trusted", pair.getPublic());
        assertFalse(invalid.valid);

        PluginPublisherSignatureVerifier.Result wrongKey =
                PluginPublisherSignatureVerifier.verify(statement, signature,
                        "com.example.publisher", "different-key", pair.getPublic());
        assertFalse(wrongKey.valid);
        assertEquals("signature-key-binding-mismatch", wrongKey.reason);

        File trustDirectory = temporary.newFolder();
        LocalPluginPublisherTrustStore trustStore =
                new LocalPluginPublisherTrustStore(trustDirectory);
        trustStore.recordExplicitEnrollment("com.example.publisher", "test-key-not-trusted",
                pair.getPublic().getEncoded(), true);
        PluginPublisherSignatureVerifier.Result trusted =
                PluginPublisherSignatureVerifier.verifyWithTrustStore(statement, signature,
                        "com.example.publisher", trustStore);
        assertTrue(trusted.reason, trusted.valid);
        assertTrue(trustStore.revoke("com.example.publisher", "test-key-not-trusted"));
        PluginPublisherSignatureVerifier.Result revoked =
                PluginPublisherSignatureVerifier.verifyWithTrustStore(statement, signature,
                        "com.example.publisher", trustStore);
        assertFalse(revoked.valid);
        assertEquals("publisher-key-not-trusted", revoked.reason);
    }


    @Test public void publisherTrustStoreDeniesByDefaultRequiresConfirmationAndRevokes() throws Exception {
        File trustDirectory = temporary.newFolder();
        LocalPluginPublisherTrustStore store = new LocalPluginPublisherTrustStore(trustDirectory);
        KeyPair pair = KeyPairGenerator.getInstance("Ed25519").generateKeyPair();

        assertNull(store.findTrustedKey("com.example.publisher", "test-key"));
        boolean confirmationRequired = false;
        try {
            store.recordExplicitEnrollment("com.example.publisher", "test-key",
                    pair.getPublic().getEncoded(), false);
        } catch (SecurityException expected) {
            confirmationRequired = true;
        }
        assertTrue(confirmationRequired);
        assertNull(store.findTrustedKey("com.example.publisher", "test-key"));

        store.recordExplicitEnrollment("com.example.publisher", "test-key",
                pair.getPublic().getEncoded(), true);
        LocalPluginPublisherTrustStore reloaded = new LocalPluginPublisherTrustStore(trustDirectory);
        assertNotNull(reloaded.findTrustedKey("com.example.publisher", "test-key"));
        assertTrue(reloaded.revoke("com.example.publisher", "test-key"));
        assertNull(reloaded.findTrustedKey("com.example.publisher", "test-key"));
        assertFalse(reloaded.revoke("com.example.publisher", "test-key"));
    }


    @Test public void trustedSignaturePreflightStopsAtExplicitConsentBoundary() throws Exception {
        byte[] payload = "signed-staged-plugin".getBytes(StandardCharsets.UTF_8);
        String manifest = manifestJson(payload);
        String publisher = publisherJson(manifest, payload);
        byte[] statement = publisher.getBytes(StandardCharsets.UTF_8);
        KeyPair pair = KeyPairGenerator.getInstance("Ed25519").generateKeyPair();
        Signature signer = Signature.getInstance("Ed25519");
        signer.initSign(pair.getPrivate());
        signer.update(PluginPublisherStatementValidator.canonicalizeForSignature(statement));
        byte[] signature = signer.sign();
        File archive = packageFileWithSignature(manifest, publisher, signature,
                "plugin/main.js", payload);
        File staging = temporary.newFolder();
        File trustDirectory = temporary.newFolder();
        LocalPluginPublisherTrustStore trustStore = new LocalPluginPublisherTrustStore(trustDirectory);
        trustStore.recordExplicitEnrollment("com.example.publisher", "test-key-not-trusted",
                pair.getPublic().getEncoded(), true);
        PluginRecord record = new PluginRecord("com.example.plugin", "org.example.plugin",
                "Example plugin", "1.0.0", "", "1.x", Collections.emptyList(),
                PluginRecord.State.AVAILABLE);
        PluginPackageDescriptor descriptor = new PluginPackageDescriptor("com.example.plugin",
                "org.example.plugin", "1.0.0",
                sha256(java.nio.file.Files.readAllBytes(archive.toPath())), archive.length());

        PluginPackagePreflightService.Result result = new PluginPackagePreflightService()
                .inspectManifestBackedWithTrustFromPrivateStaging(archive, staging, descriptor,
                        record, Collections.emptyMap(), "1.0.0", trustStore);

        assertTrue(result.reason, result.structurallyValid);
        assertFalse(result.admitted);
        assertEquals("publisher-signature-valid-user-consent-required", result.reason);
        assertEquals(0, staging.list().length);
    }

    @Test public void privateStagingRejectsSymbolicLinkPackageSource() throws Exception {
        byte[] payload = "symlink-source".getBytes(StandardCharsets.UTF_8);
        String manifest = manifestJson(payload);
        String publisher = publisherJson(manifest, payload);
        File actual = packageFileWithMetadata(manifest, publisher, "plugin/main.js", payload);
        File link = new File(temporary.getRoot(), "linked-package.zip");
        try {
            java.nio.file.Files.createSymbolicLink(link.toPath(), actual.toPath());
        } catch (UnsupportedOperationException | java.io.IOException | SecurityException unavailable) {
            org.junit.Assume.assumeNoException("Symbolic links unavailable in this test environment", unavailable);
        }
        File staging = temporary.newFolder("symlink-staging");
        PluginRecord record = new PluginRecord("com.example.plugin", "org.example.plugin",
                "Example plugin", "1.0.0", "", "1.x", Collections.emptyList(),
                PluginRecord.State.AVAILABLE);
        PluginPackageDescriptor descriptor = new PluginPackageDescriptor("com.example.plugin",
                "org.example.plugin", "1.0.0",
                sha256(java.nio.file.Files.readAllBytes(actual.toPath())), actual.length());

        PluginPackagePreflightService.Result result = new PluginPackagePreflightService()
                .inspectManifestBackedFromPrivateStaging(link, staging, descriptor, record,
                        Collections.emptyMap(), "1.0.0");

        assertFalse(result.structurallyValid);
        assertFalse(result.admitted);
        assertEquals("package-source-file-invalid", result.reason);
        assertEquals(0, staging.list().length);
    }

    private PluginPackagePreflightService.Result preflightWithPrivateStaging(File archive,
            PluginPackageDescriptor descriptor, PluginRecord record) throws Exception {
        return preflightWithPrivateStaging(archive, descriptor, record, Collections.emptyMap());
    }

    private PluginPackagePreflightService.Result preflightWithPrivateStaging(File archive,
            PluginPackageDescriptor descriptor, PluginRecord record,
            Map<String, Integer> supportedCapabilities) throws Exception {
        File staging = temporary.newFolder();
        PluginPackagePreflightService.Result result = new PluginPackagePreflightService()
                .inspectManifestBackedFromPrivateStaging(archive, staging, descriptor, record,
                        supportedCapabilities, "1.0.0");
        assertEquals(0, staging.list().length);
        return result;
    }

    private String manifestJsonWithCapability(byte[] payload, String capabilityId, int version)
            throws Exception {
        String request = "[{\"id\":\"" + capabilityId + "\",\"version\":" + version
                + ",\"reason\":\"Required for the plugin's documented feature.\"}]";
        return manifestJson(payload).replace("\"requestedCapabilities\":[]",
                "\"requestedCapabilities\":" + request);
    }

    private String manifestJson(byte[] payload) throws Exception {
        return "{"
            + "\"manifestVersion\":1,"
            + "\"id\":\"com.example.plugin\","
            + "\"version\":\"1.0.0\","
            + "\"name\":\"Example plugin\","
            + "\"description\":\"A test plugin\","
            + "\"publisher\":{\"id\":\"com.example.publisher\",\"displayName\":\"Example publisher\"},"
            + "\"entry\":\"plugin/main.js\","
            + "\"runtime\":{\"name\":\"syntax-js-sandbox\",\"version\":\"1\"},"
            + "\"hostApi\":{\"minimum\":\"1.0.0\",\"maximumExclusive\":\"2.0.0\"},"
            + "\"requestedCapabilities\":[],\"dependencies\":[],"
            + "\"files\":[{\"path\":\"plugin/main.js\",\"size\":" + payload.length
            + ",\"sha256\":\"" + sha256(payload) + "\"}],"
            + "\"dataSchemaVersion\":1}";
    }

    private File packageFileWithManifest(String manifest, String payloadName, byte[] payload)
            throws Exception {
        return packageFileWithMetadata(manifest, "{}", payloadName, payload);
    }

    private File packageFileWithMetadata(String manifest, String publisher, String payloadName,
            byte[] payload) throws Exception {
        return packageFileWithSignature(manifest, publisher, new byte[64], payloadName, payload);
    }

    private File packageFileWithSignature(String manifest, String publisher, byte[] signature,
            String payloadName, byte[] payload) throws Exception {
        File file = temporary.newFile("manifest-candidate.zip");
        try (ZipOutputStream zip = new ZipOutputStream(new FileOutputStream(file))) {
            put(zip, "manifest.json", manifest.getBytes(StandardCharsets.UTF_8));
            put(zip, "META-INF/syntax/publisher.json", publisher.getBytes(StandardCharsets.UTF_8));
            put(zip, "META-INF/syntax/publisher.sig", signature);
            if (payloadName != null) put(zip, payloadName, payload);
        }
        return file;
    }

    private String publisherJson(String manifest, byte[] payload) throws Exception {
        String inventory = "[{\"path\":\"plugin/main.js\",\"sha256\":\""
                + sha256(payload) + "\",\"size\":" + payload.length + "}]";
        return "{"
            + "\"format\":\"syntax-publisher-statement/1\","
            + "\"pluginId\":\"com.example.plugin\","
            + "\"pluginVersion\":\"1.0.0\","
            + "\"publisherId\":\"com.example.publisher\","
            + "\"manifestSha256\":\"" + sha256(manifest.getBytes(StandardCharsets.UTF_8)) + "\","
            + "\"payloadInventorySha256\":\"" + sha256(inventory.getBytes(StandardCharsets.UTF_8)) + "\","
            + "\"packageFormat\":\"syntax-plugin-zip/1\","
            + "\"keyId\":\"test-key-not-trusted\","
            + "\"createdAt\":\"2026-12-26T00:00:00Z\","
            + "\"signatureAlgorithm\":\"Ed25519\"}";
    }

    private File packageFile(String payloadName, byte[] payload) throws Exception {
        File file = File.createTempFile("candidate-", ".zip", temporary.getRoot());
        try (ZipOutputStream zip = new ZipOutputStream(new FileOutputStream(file))) {
            put(zip, "manifest.json", "{}".getBytes(StandardCharsets.UTF_8));
            put(zip, "META-INF/syntax/publisher.json", "{}".getBytes(StandardCharsets.UTF_8));
            put(zip, "META-INF/syntax/publisher.sig", new byte[64]);
            if (payloadName != null) put(zip, payloadName, payload);
        }
        return file;
    }

    private static long findZipSignature(RandomAccessFile file, int signature) throws Exception {
        for (long offset = 0; offset <= file.length() - 4; offset++) {
            file.seek(offset);
            if (file.readInt() == signature) return offset;
        }
        return -1;
    }

    private static int readU16LE(RandomAccessFile file, long offset) throws Exception {
        file.seek(offset);
        int a = file.readUnsignedByte();
        int b = file.readUnsignedByte();
        return a | (b << 8);
    }

    private static long readU32LE(RandomAccessFile file, long offset) throws Exception {
        file.seek(offset);
        long a = file.readUnsignedByte(), b = file.readUnsignedByte();
        long c = file.readUnsignedByte(), d = file.readUnsignedByte();
        return a | (b << 8) | (c << 16) | (d << 24);
    }

    private static void writeU16LE(RandomAccessFile file, long offset, int value) throws Exception {
        file.seek(offset);
        file.write(value & 255);
        file.write((value >>> 8) & 255);
    }

    private static void writeU32LE(RandomAccessFile file, long offset, long value) throws Exception {
        file.seek(offset);
        file.write((int) value & 255);
        file.write((int) (value >>> 8) & 255);
        file.write((int) (value >>> 16) & 255);
        file.write((int) (value >>> 24) & 255);
    }

    private static long findCentralEntry(RandomAccessFile file, String wantedName) throws Exception {
        long cursor = findZipSignature(file, 0x504b0102);
        while (cursor >= 0 && cursor < file.length()) {
            file.seek(cursor);
            if (file.readInt() != 0x504b0102) return -1;
            int nameLength = readU16LE(file, cursor + 28);
            int extraLength = readU16LE(file, cursor + 30);
            int commentLength = readU16LE(file, cursor + 32);
            byte[] name = new byte[nameLength];
            file.seek(cursor + 46);
            file.readFully(name);
            if (wantedName.equals(new String(name, StandardCharsets.US_ASCII))) return cursor;
            cursor += 46L + nameLength + extraLength + commentLength;
        }
        return -1;
    }

    private File packageFileWithPayloads(String[] names, byte[][] payloads) throws Exception {
        File file = temporary.newFile("multiple-payloads.zip");
        try (ZipOutputStream zip = new ZipOutputStream(new FileOutputStream(file))) {
            put(zip, "manifest.json", "{}".getBytes(StandardCharsets.UTF_8));
            put(zip, "META-INF/syntax/publisher.json", "{}".getBytes(StandardCharsets.UTF_8));
            put(zip, "META-INF/syntax/publisher.sig", new byte[64]);
            for (int i = 0; i < names.length; i++) put(zip, names[i], payloads[i]);
        }
        return file;
    }

    private static void put(ZipOutputStream zip, String name, byte[] bytes) throws Exception {
        zip.putNextEntry(new ZipEntry(name));
        zip.write(bytes);
        zip.closeEntry();
    }

    private static String sha256(byte[] bytes) throws Exception {
        byte[] digest = MessageDigest.getInstance("SHA-256").digest(bytes);
        StringBuilder hex = new StringBuilder();
        for (byte value : digest) hex.append(String.format("%02x", value & 0xff));
        return hex.toString();
    }
    @Test public void corruptPublisherTrustStoreFailsClosedForLookupAndEnrollment() throws Exception {
        File trustDirectory = temporary.newFolder("corrupt-trust-store");
        File trustFile = new File(trustDirectory, "syntax_publisher_trust.json");
        try (FileOutputStream out = new FileOutputStream(trustFile)) {
            out.write("{malformed".getBytes(StandardCharsets.UTF_8));
            out.flush();
            out.getFD().sync();
        }

        LocalPluginPublisherTrustStore store = new LocalPluginPublisherTrustStore(trustDirectory);
        boolean lookupFailedClosed = false;
        try {
            store.findTrustedKey("com.example.publisher", "key-1");
        } catch (java.io.IOException expected) {
            lookupFailedClosed = true;
        }
        assertTrue("Corrupt trust data must not be interpreted as an empty trust store", lookupFailedClosed);

        KeyPair pair = KeyPairGenerator.getInstance("Ed25519").generateKeyPair();
        boolean enrollmentFailedClosed = false;
        try {
            store.recordExplicitEnrollment("com.example.publisher", "key-1",
                    pair.getPublic().getEncoded(), true);
        } catch (java.io.IOException expected) {
            enrollmentFailedClosed = true;
        }
        assertTrue("Corrupt trust data must not be overwritten during enrollment", enrollmentFailedClosed);
        assertEquals("{malformed", new String(java.nio.file.Files.readAllBytes(trustFile.toPath()),
                StandardCharsets.UTF_8));
    }

    @Test public void publisherTrustStoreRejectsOversizedPersistedFile() throws Exception {
        File trustDirectory = temporary.newFolder("oversized-trust-store");
        File trustFile = new File(trustDirectory, "syntax_publisher_trust.json");
        try (FileOutputStream out = new FileOutputStream(trustFile)) {
            byte[] block = new byte[8192];
            int remaining = 256 * 1024 + 1;
            while (remaining > 0) {
                int count = Math.min(remaining, block.length);
                out.write(block, 0, count);
                remaining -= count;
            }
        }
        LocalPluginPublisherTrustStore store = new LocalPluginPublisherTrustStore(trustDirectory);
        boolean rejected = false;
        try {
            store.findTrustedKey("com.example.publisher", "key-1");
        } catch (java.io.IOException expected) {
            rejected = true;
        }
        assertTrue("Oversized trust data must be rejected", rejected);
    }

}
