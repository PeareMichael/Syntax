package com.pearemichael.syntax.plugin;

import org.junit.Test;
import org.junit.Rule;
import org.junit.rules.TemporaryFolder;
import java.io.File;
import java.io.FileOutputStream;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Arrays;
import java.util.Collections;
import java.util.Map;
import java.util.zip.ZipOutputStream;
import java.util.zip.ZipEntry;
import java.security.Signature;
import java.security.KeyPairGenerator;
import java.security.KeyPair;
import static org.junit.Assert.*;

public final class PluginHostAdmissionReviewServiceTest {
    @Rule public TemporaryFolder temporary = new TemporaryFolder();
    @Test public void missingTransactionFailsClosedWithoutTrustOrConsentAccess() {
        PluginHostAdmissionReviewService.Result result =
                new PluginHostAdmissionReviewService().review(
                        null, null, null, null, null, null, "1.0.0", "1.0.0-draft");
        assertFalse(result.eligibleForExplicitHostDecision);
        assertEquals("Required host admission evidence is unavailable", result.reason);
    }

    @Test public void missingCurrentTrustStoreFailsClosed() {
        PluginHostAdmissionReviewService.Result result =
                new PluginHostAdmissionReviewService().review(
                        null, null, null, null, null,
                        PluginCapabilityCatalog.supportedVersions(), "1.0.0",
                        PluginCapabilityCatalog.VERSION);
        assertFalse(result.eligibleForExplicitHostDecision);
        assertTrue(result.reason.contains("unavailable"));
    }
    @Test public void mismatchedCurrentPluginRecordFailsBeforePublisherTrustReview() throws Exception {
        File root = temporary.newFolder("record-mismatch");
        byte[] bytes = "staged-review-payload".getBytes(StandardCharsets.UTF_8);
        File source = new File(root, "candidate.zip");
        try (FileOutputStream output = new FileOutputStream(source)) { output.write(bytes); }
        StringBuilder digest = new StringBuilder();
        for (byte value : MessageDigest.getInstance("SHA-256").digest(bytes)) {
            digest.append(String.format("%02x", value & 0xff));
        }
        PluginPackageDescriptor descriptor = new PluginPackageDescriptor(
                "com.example.plugin", "org.example.plugin", "1.0.0", digest.toString(), bytes.length);
        PluginPackageStagingStore staging = new PluginPackageStagingStore(new File(root, "staged"));
        PluginPackageStagingStore.StagedPackage staged = staging.stage(source, descriptor);
        PluginInstallTransactionJournal journal =
                new PluginInstallTransactionJournal(new File(root, "transactions"));
        PluginInstallTransactionJournal.Transaction transaction = journal.create(
                new PluginInstallTransactionJournal.Binding(staged.stagingId, staged.sha256,
                        staged.sizeBytes, descriptor.pluginId, "org.example.publisher",
                        descriptor.version, "1.0.0", "1.0.0-draft", Collections.emptyList()));
        PluginRecord differentRecord = new PluginRecord("com.example.other",
                "org.example.plugin", "Other", "1.0.0", "", "",
                Collections.emptyList(), PluginRecord.State.AVAILABLE);

        PluginHostAdmissionReviewService.Result result =
                new PluginHostAdmissionReviewService().review(transaction, staged, differentRecord,
                        new LocalPluginInstallConsentStore(new File(root, "consents")),
                        new LocalPluginPublisherTrustStore(new File(root, "trust")),
                        Collections.emptyMap(), "1.0.0", "1.0.0-draft");

        assertFalse(result.eligibleForExplicitHostDecision);
        assertEquals("Current host plugin record does not match the reviewed package", result.reason);
        assertEquals(PluginInstallTransactionJournal.State.STAGED,
                journal.get(transaction.id).state);
        assertTrue("Review must not mutate or delete staged bytes", staged.isIntact());
    }

    @Test public void incompleteCurrentCompatibilityEvidenceFailsClosedBeforePreflight() throws Exception {
        File root = temporary.newFolder("incomplete-compatibility-evidence");
        byte[] bytes = "staged-review-payload".getBytes(StandardCharsets.UTF_8);
        File source = new File(root, "candidate.zip");
        try (FileOutputStream output = new FileOutputStream(source)) { output.write(bytes); }
        StringBuilder digest = new StringBuilder();
        for (byte value : MessageDigest.getInstance("SHA-256").digest(bytes)) {
            digest.append(String.format("%02x", value & 0xff));
        }
        PluginPackageDescriptor descriptor = new PluginPackageDescriptor(
                "com.example.plugin", "org.example.plugin", "1.0.0", digest.toString(), bytes.length);
        PluginPackageStagingStore staging = new PluginPackageStagingStore(new File(root, "staged"));
        PluginPackageStagingStore.StagedPackage staged = staging.stage(source, descriptor);
        PluginInstallTransactionJournal journal =
                new PluginInstallTransactionJournal(new File(root, "transactions"));
        PluginInstallTransactionJournal.Transaction transaction = journal.create(
                new PluginInstallTransactionJournal.Binding(staged.stagingId, staged.sha256,
                        staged.sizeBytes, descriptor.pluginId, "org.example.publisher",
                        descriptor.version, "1.0.0", "1.0.0-draft", Collections.emptyList()));
        PluginRecord record = new PluginRecord(descriptor.pluginId, descriptor.packageName,
                "Example", descriptor.version, "", "", Collections.emptyList(),
                PluginRecord.State.AVAILABLE);
        PluginHostAdmissionReviewService service = new PluginHostAdmissionReviewService();
        PluginInstallTransactionJournal journal =
                new PluginInstallTransactionJournal(new File(root, "transactions"));
        LocalPluginInstallConsentStore consents =
                new LocalPluginInstallConsentStore(new File(root, "consents"));
        PluginPublisherTrustStore trust = new LocalPluginPublisherTrustStore(new File(root, "trust"));

        PluginHostAdmissionReviewService.Result missingHostApi = service.review(transaction,
                staged, record, consents, trust, Collections.emptyMap(), null, "1.0.0-draft");
        assertFalse(missingHostApi.eligibleForExplicitHostDecision);
        assertEquals("Current host compatibility evidence is unavailable", missingHostApi.reason);

        PluginHostAdmissionReviewService.Result missingCatalogue = service.review(transaction,
                staged, record, consents, trust, Collections.emptyMap(), "1.0.0", " ");
        assertFalse(missingCatalogue.eligibleForExplicitHostDecision);
        assertEquals("Current host compatibility evidence is unavailable", missingCatalogue.reason);

        Map<String, Integer> invalidCapabilities = new java.util.HashMap<>();
        invalidCapabilities.put("storage.private", null);
        PluginHostAdmissionReviewService.Result invalidCatalogue = service.review(transaction,
                staged, record, consents, trust, invalidCapabilities, "1.0.0", "1.0.0-draft");
        assertFalse(invalidCatalogue.eligibleForExplicitHostDecision);
        assertEquals("Host capability catalogue contains invalid evidence", invalidCatalogue.reason);

        assertEquals(PluginInstallTransactionJournal.State.STAGED, journal.get(transaction.id).state);
        assertTrue("Read-only review must preserve staged bytes", staged.isIntact());
    }


    @Test public void trustedExactConsentReviewIsEligibleButNeverAdmitsAndRevocationIsImmediate()
            throws Exception {
        File root = temporary.newFolder("trusted-read-only-admission-review");
        byte[] payload = "export default 1;".getBytes(StandardCharsets.UTF_8);
        String manifest = "{"
                + "\"manifestVersion\":1,"
                + "\"id\":\"com.example.plugin\","
                + "\"version\":\"1.0.0\","
                + "\"name\":\"Example plugin\","
                + "\"description\":\"Admission review test\","
                + "\"publisher\":{\"id\":\"com.example.publisher\",\"displayName\":\"Example publisher\"},"
                + "\"entry\":\"plugin/main.js\","
                + "\"runtime\":{\"name\":\"syntax-js-sandbox\",\"version\":\"1\"},"
                + "\"hostApi\":{\"minimum\":\"1.0.0\",\"maximumExclusive\":\"2.0.0\"},"
                + "\"requestedCapabilities\":[],\"dependencies\":[],"
                + "\"files\":[{\"path\":\"plugin/main.js\",\"size\":" + payload.length
                + ",\"sha256\":\"" + sha256(payload) + "\"}],"
                + "\"dataSchemaVersion\":1}";
        String inventory = "[{\"path\":\"plugin/main.js\",\"sha256\":\""
                + sha256(payload) + "\",\"size\":" + payload.length + "}]";
        String publisher = "{"
                + "\"format\":\"syntax-publisher-statement/1\","
                + "\"pluginId\":\"com.example.plugin\","
                + "\"pluginVersion\":\"1.0.0\","
                + "\"publisherId\":\"com.example.publisher\","
                + "\"manifestSha256\":\"" + sha256(manifest.getBytes(StandardCharsets.UTF_8)) + "\","
                + "\"payloadInventorySha256\":\"" + sha256(inventory.getBytes(StandardCharsets.UTF_8)) + "\","
                + "\"packageFormat\":\"syntax-plugin-zip/1\","
                + "\"keyId\":\"test-key-1\","
                + "\"createdAt\":\"2026-12-27T00:00:00Z\","
                + "\"signatureAlgorithm\":\"Ed25519\"}";
        byte[] statement = publisher.getBytes(StandardCharsets.UTF_8);
        KeyPair pair = KeyPairGenerator.getInstance("Ed25519").generateKeyPair();
        Signature signer = Signature.getInstance("Ed25519");
        signer.initSign(pair.getPrivate());
        signer.update(PluginPublisherStatementValidator.canonicalizeForSignature(statement));
        byte[] signature = signer.sign();

        File archive = new File(root, "candidate.zip");
        try (ZipOutputStream zip = new ZipOutputStream(new FileOutputStream(archive))) {
            put(zip, "manifest.json", manifest.getBytes(StandardCharsets.UTF_8));
            put(zip, "META-INF/syntax/publisher.json", statement);
            put(zip, "META-INF/syntax/publisher.sig", signature);
            put(zip, "plugin/main.js", payload);
        }
        byte[] archiveBytes = java.nio.file.Files.readAllBytes(archive.toPath());
        PluginPackageDescriptor descriptor = new PluginPackageDescriptor(
                "com.example.plugin", "org.example.plugin", "1.0.0",
                sha256(archiveBytes), archiveBytes.length);
        PluginPackageStagingStore staging = new PluginPackageStagingStore(new File(root, "staged"));
        PluginPackageStagingStore.StagedPackage staged = staging.stage(archive, descriptor);
        PluginRecord record = new PluginRecord(descriptor.pluginId, descriptor.packageName,
                "Example plugin", descriptor.version, "", "1.x", Collections.emptyList(),
                PluginRecord.State.AVAILABLE);
        LocalPluginPublisherTrustStore trust =
                new LocalPluginPublisherTrustStore(new File(root, "trust"));
        trust.recordExplicitEnrollment("com.example.publisher", "test-key-1",
                pair.getPublic().getEncoded(), true);

        PluginPackagePreflightService.Result preflight =
                new PluginPackagePreflightService().inspectStagedPackage(staged, descriptor,
                        record, PluginCapabilityCatalog.supportedVersions(), "1.0.0", trust);
        assertTrue(preflight.reason, preflight.structurallyValid);
        assertEquals("publisher-signature-valid-user-consent-required", preflight.reason);
        assertFalse(preflight.admitted);

        LocalPluginInstallConsentStore consents =
                new LocalPluginInstallConsentStore(new File(root, "consents"));
        PluginInstallReviewCoordinator coordinator =
                new PluginInstallReviewCoordinator(new File(root, "transactions"));
        PluginInstallTransactionJournal.Transaction transaction = coordinator.beginReview(
                staged, descriptor, record, "com.example.publisher", "1.0.0",
                PluginCapabilityCatalog.VERSION, PluginCapabilityCatalog.supportedVersions());
        consents.recordExplicitConsent(descriptor.pluginId, "com.example.publisher",
                descriptor.version, descriptor.sha256, System.currentTimeMillis());
        transaction = coordinator.recordExplicitConsent(transaction.id, staged, consents);
        assertEquals(PluginInstallTransactionJournal.State.ADMISSION_REVIEW_PENDING, transaction.state);

        PluginHostAdmissionReviewService service = new PluginHostAdmissionReviewService();
        PluginHostAdmissionReviewService.Result eligible = service.review(transaction, staged,
                record, consents, trust, PluginCapabilityCatalog.supportedVersions(),
                "1.0.0", PluginCapabilityCatalog.VERSION);
        assertTrue(eligible.reason, eligible.eligibleForExplicitHostDecision);
        assertTrue(eligible.reason.contains("no admission occurred"));
        PluginInstallTransactionJournal journal =
                new PluginInstallTransactionJournal(new File(root, "transactions"));

        // A package that was intact at review start must be rejected if its staged bytes
        // change before the next host decision. Restore the fixture after proving fail-closed
        // behavior so subsequent independent checks use the original verified package.
        File stagedPayload = staged.fileForHostInstaller();
        byte[] originalStagedBytes = java.nio.file.Files.readAllBytes(stagedPayload.toPath());
        java.nio.file.Files.write(stagedPayload.toPath(), new byte[] { 0x13, 0x37, 0x00 });
        PluginHostAdmissionReviewService.Result tamperedPackage = service.review(transaction,
                staged, record, consents, trust, PluginCapabilityCatalog.supportedVersions(),
                "1.0.0", PluginCapabilityCatalog.VERSION);
        assertFalse("Changed staged bytes must never remain eligible for host admission",
                tamperedPackage.eligibleForExplicitHostDecision);
        assertEquals(PluginInstallTransactionJournal.State.ADMISSION_REVIEW_PENDING,
                journal.get(transaction.id).state);
        java.nio.file.Files.write(stagedPayload.toPath(), originalStagedBytes);
        assertTrue("The test must restore the original staged package", staged.isIntact());
        PluginPackageStagingStore.StagedPackage differentStagingHandle = staging.stage(archive, descriptor);
        PluginHostAdmissionReviewService.Result wrongStaging = service.review(transaction,
                differentStagingHandle, record, consents, trust,
                PluginCapabilityCatalog.supportedVersions(), "1.0.0", PluginCapabilityCatalog.VERSION);
        assertFalse("Matching bytes under a different staging ID must not be substituted",
                wrongStaging.eligibleForExplicitHostDecision);
        assertTrue(wrongStaging.reason.contains("does not match transaction binding"));
        assertTrue(staged.isIntact());
        assertTrue(differentStagingHandle.isIntact());
        assertEquals(PluginInstallTransactionJournal.State.ADMISSION_REVIEW_PENDING,
                journal.get(transaction.id).state);
        assertTrue(staged.isIntact());

        assertTrue(consents.revoke(descriptor.pluginId, "com.example.publisher",
                descriptor.version, descriptor.sha256));
        PluginHostAdmissionReviewService.Result revoked = service.review(transaction, staged,
                record, consents, trust, PluginCapabilityCatalog.supportedVersions(),
                "1.0.0", PluginCapabilityCatalog.VERSION);
        assertFalse(revoked.eligibleForExplicitHostDecision);
        assertEquals("Exact package consent is absent or revoked", revoked.reason);
        assertEquals(PluginInstallTransactionJournal.State.ADMISSION_REVIEW_PENDING,
                journal.get(transaction.id).state);
        assertTrue("Read-only admission review must preserve staged bytes", staged.isIntact());

        // A later explicit consent decision cannot compensate for publisher-key revocation.
        // Re-recording consent simulates a separate user action; trust remains independently
        // controlled by the host and the revoked key ID cannot be silently re-enrolled.
        consents.recordExplicitConsent(descriptor.pluginId, "com.example.publisher",
                descriptor.version, descriptor.sha256, System.currentTimeMillis() + 1L);
        assertTrue(trust.revoke("com.example.publisher", "test-key-1"));
        PluginHostAdmissionReviewService.Result revokedPublisher = service.review(transaction,
                staged, record, consents, trust, PluginCapabilityCatalog.supportedVersions(),
                "1.0.0", PluginCapabilityCatalog.VERSION);
        assertFalse("Publisher trust must be revalidated at every admission review",
                revokedPublisher.eligibleForExplicitHostDecision);
        assertTrue("The denial must identify publisher verification failure",
                revokedPublisher.reason.toLowerCase(java.util.Locale.ROOT).contains("publisher"));
        assertEquals(PluginInstallTransactionJournal.State.ADMISSION_REVIEW_PENDING,
                journal.get(transaction.id).state);
        assertTrue("Publisher revocation review must preserve staged bytes", staged.isIntact());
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

}
