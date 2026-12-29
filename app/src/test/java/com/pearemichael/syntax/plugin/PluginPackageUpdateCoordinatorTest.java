package com.pearemichael.syntax.plugin;

import static org.junit.Assert.*;

import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import java.io.File;
import java.io.FileOutputStream;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.Signature;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;
import org.json.JSONArray;
import org.json.JSONObject;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

public final class PluginPackageUpdateCoordinatorTest {
    @Rule public TemporaryFolder temporary = new TemporaryFolder();

    private static PluginRecord record(String version, PluginRecord.State state) {
        return new PluginRecord("com.example.plugin", "org.example.plugin",
                "Example Plugin", version, "", "1.0.0",
                Collections.singletonList("storage.private"), state);
    }

    private static String sha256(byte[] bytes) throws Exception {
        StringBuilder value = new StringBuilder(64);
        for (byte b : MessageDigest.getInstance("SHA-256").digest(bytes))
            value.append(String.format(java.util.Locale.ROOT, "%02x", b & 255));
        return value.toString();
    }


    static final String TEST_PUBLISHER = "org.example.publisher";
    static final String TEST_KEY_ID = "test-key-1";

    static File signedPackage(File root, PluginRecord record, KeyPair keyPair,
            String payloadText) throws Exception {
        byte[] payload = payloadText.getBytes(StandardCharsets.UTF_8);
        String payloadDigest = sha256(payload);
        JSONObject manifest = new JSONObject();
        manifest.put("manifestVersion", 1);
        manifest.put("id", record.id);
        manifest.put("version", record.version);
        manifest.put("name", record.displayName);
        manifest.put("description", "Signed rollback fixture");
        manifest.put("publisher", new JSONObject().put("id", TEST_PUBLISHER)
                .put("displayName", "Example Publisher"));
        manifest.put("entry", "plugin/main.js");
        manifest.put("runtime", new JSONObject().put("name", "syntax-js-sandbox")
                .put("version", "1"));
        manifest.put("hostApi", new JSONObject().put("minimum", "1.0.0")
                .put("maximumExclusive", "2.0.0"));
        JSONArray requested = new JSONArray();
        requested.put(new JSONObject().put("id", "storage.private")
                .put("version", 1).put("reason", "Persist plugin-local state"));
        manifest.put("requestedCapabilities", requested);
        manifest.put("dependencies", new JSONArray());
        JSONArray files = new JSONArray();
        files.put(new JSONObject().put("path", "plugin/main.js")
                .put("size", payload.length).put("sha256", payloadDigest));
        manifest.put("files", files);
        manifest.put("dataSchemaVersion", 1);
        byte[] manifestBytes = manifest.toString().getBytes(StandardCharsets.UTF_8);

        String inventory = "[{\"path\":\"plugin/main.js\",\"sha256\":\""
                + payloadDigest + "\",\"size\":" + payload.length + "}]";
        JSONObject statement = new JSONObject();
        statement.put("format", "syntax-publisher-statement/1");
        statement.put("pluginId", record.id);
        statement.put("pluginVersion", record.version);
        statement.put("publisherId", TEST_PUBLISHER);
        statement.put("manifestSha256", sha256(manifestBytes));
        statement.put("payloadInventorySha256", sha256(inventory.getBytes(StandardCharsets.UTF_8)));
        statement.put("packageFormat", "syntax-plugin-zip/1");
        statement.put("keyId", TEST_KEY_ID);
        statement.put("createdAt", "2026-12-28T00:00:00Z");
        statement.put("signatureAlgorithm", "Ed25519");
        byte[] statementBytes = statement.toString().getBytes(StandardCharsets.UTF_8);
        Signature signer = Signature.getInstance("Ed25519");
        signer.initSign(keyPair.getPrivate());
        signer.update(PluginPublisherStatementValidator.canonicalizeForSignature(statementBytes));
        byte[] signatureBytes = signer.sign();

        File archive = new File(root, "signed-" + record.version + ".zip");
        try (ZipOutputStream zip = new ZipOutputStream(new FileOutputStream(archive))) {
            writeZipEntry(zip, "manifest.json", manifestBytes);
            writeZipEntry(zip, "META-INF/syntax/publisher.json", statementBytes);
            writeZipEntry(zip, "META-INF/syntax/publisher.sig", signatureBytes);
            writeZipEntry(zip, "plugin/main.js", payload);
        }
        return archive;
    }

    private static void writeZipEntry(ZipOutputStream zip, String name, byte[] bytes)
            throws Exception {
        zip.putNextEntry(new ZipEntry(name));
        zip.write(bytes);
        zip.closeEntry();
    }

    static PluginPackageDescriptor descriptor(File archive, PluginRecord record)
            throws Exception {
        byte[] bytes = java.nio.file.Files.readAllBytes(archive.toPath());
        return new PluginPackageDescriptor(record.id, record.packageName, record.version,
                sha256(bytes), bytes.length);
    }

    private Object[] stage(File root, String version, String payload) throws Exception {
        byte[] bytes = payload.getBytes(StandardCharsets.UTF_8);
        File source = new File(root, "candidate-" + version + ".zip");
        try (FileOutputStream output = new FileOutputStream(source)) {
            output.write(bytes);
        }
        PluginPackageDescriptor descriptor = new PluginPackageDescriptor(
                "com.example.plugin", "org.example.plugin", version, sha256(bytes), bytes.length);
        PluginPackageStagingStore staging = new PluginPackageStagingStore(new File(root, "staged"));
        return new Object[] { staging, staging.stage(source, descriptor), descriptor };
    }

    private static PluginRepository repository(PluginRecord initial) {
        return new PluginRepository() {
            private PluginRecord current = initial;
            @Override public void put(PluginRecord record) { current = record; }
            @Override public PluginRecord get(String id) {
                return initial.id.equals(id) ? current : null;
            }
            @Override public List<PluginRecord> list() { return Collections.singletonList(current); }
            @Override public boolean remove(String id) { return false; }
        };
    }


    @Test public void signedUpdateAndExplicitRollbackRestorePreviousDisabledPackageWithoutGrants()
            throws Exception {
        File root = temporary.newFolder("signed-update-rollback");
        File installedDirectory = new File(root, "installed");
        File transactionDirectory = new File(root, "transactions");
        File stagedDirectory = new File(root, "staged");
        PluginRecord previous = record("1.0.0", PluginRecord.State.INSTALLED_DISABLED);
        PluginRecord candidate = record("1.1.0", PluginRecord.State.INSTALLED_DISABLED);
        KeyPairGenerator generator = KeyPairGenerator.getInstance("Ed25519");
        KeyPair keyPair = generator.generateKeyPair();
        LocalPluginPublisherTrustStore trust = new LocalPluginPublisherTrustStore(root);
        trust.recordExplicitEnrollment(TEST_PUBLISHER, TEST_KEY_ID,
                keyPair.getPublic().getEncoded(), true);

        File previousArchive = signedPackage(root, previous, keyPair, "export default 1; // previous");
        File candidateArchive = signedPackage(root, candidate, keyPair, "export default 2; // candidate");
        PluginPackageDescriptor previousDescriptor = descriptor(previousArchive, previous);
        PluginPackageDescriptor candidateDescriptor = descriptor(candidateArchive, candidate);
        PluginPackageStagingStore staging = new PluginPackageStagingStore(stagedDirectory);
        PluginPackageStagingStore.StagedPackage previousStaged =
                staging.stage(previousArchive, previousDescriptor);
        File installedPrevious = new PluginPackageInstallStore(installedDirectory)
                .installDisabled(previousStaged, previousDescriptor, previous);
        assertTrue(staging.delete(previousStaged));
        assertTrue(new PluginPackagePreflightService().inspectInstalledPackage(installedPrevious,
                previousDescriptor, previous, Collections.singletonMap("storage.private", 1),
                "1.0.0", trust).structurallyValid);

        PluginPackageStagingStore.StagedPackage candidateStaged =
                staging.stage(candidateArchive, candidateDescriptor);
        PluginInstallReviewCoordinator reviews = new PluginInstallReviewCoordinator(transactionDirectory);
        PluginInstallTransactionJournal.Transaction review = reviews.beginReview(candidateStaged,
                candidateDescriptor, candidate, TEST_PUBLISHER, "1.0.0", "1.0.0-draft",
                Collections.singletonMap("storage.private", 1));
        LocalPluginInstallConsentStore consent = new LocalPluginInstallConsentStore(root);
        consent.recordExplicitConsent(candidate.id, TEST_PUBLISHER, candidate.version,
                candidateDescriptor.sha256, 2000L);
        reviews.recordExplicitConsent(review.id, candidateStaged, consent);

        PluginRepository repository = repository(previous);
        LocalPluginPermissionStore permissions = new LocalPluginPermissionStore(root);
        permissions.put(new PluginPermissionStore.Decision(previous.id,
                "storage.private", true, 1234L));
        PluginPackageUpdateCoordinator coordinator = new PluginPackageUpdateCoordinator(
                installedDirectory, transactionDirectory, repository);
        PluginPackageUpdateCoordinator.Result update = coordinator.updateDisabled(
                candidateStaged, staging, candidateDescriptor, previous, candidate,
                consent, trust, permissions, Collections.singletonMap("storage.private", 1),
                "1.0.0", "1.0.0-draft", true);

        assertEquals(candidate, repository.get(candidate.id));
        assertTrue(update.previousPackageRetained);
        assertNull("Update clears all prior capability decisions",
                permissions.get(candidate.id, "storage.private"));
        assertTrue("Candidate package is stored before metadata is switched",
                new PluginPackageInstallStore(installedDirectory)
                        .verifyInstalled(candidate, candidateDescriptor));

        PluginPackageUpdateJournal journal = new PluginPackageUpdateJournal(transactionDirectory);
        PluginPackageUpdateJournal.Transaction completed = journal.list().get(0);
        assertEquals(PluginPackageUpdateJournal.State.COMPLETED, completed.state);
        coordinator.rollbackCompletedUpdate(completed.id, true, trust, permissions, consent,
                Collections.singletonMap("storage.private", 1), "1.0.0");

        assertEquals("Rollback restores the prior record as disabled", previous,
                repository.get(previous.id));
        assertTrue("Previous signed package remains available and digest verified",
                new PluginPackageInstallStore(installedDirectory)
                        .verifyInstalled(previous, previousDescriptor));
        assertFalse("Superseded candidate package is removed only after rollback commits",
                new PluginPackageInstallStore(installedDirectory)
                        .verifyInstalled(candidate, candidateDescriptor));
        assertNull("Rollback does not resurrect old capability grants",
                permissions.get(previous.id, "storage.private"));
        assertEquals(PluginPackageUpdateJournal.State.ROLLED_BACK, journal.get(completed.id).state);
        assertFalse("Explicit rollback withdraws the superseded candidate's exact install consent",
                consent.hasConsent(candidate.id, TEST_PUBLISHER, candidate.version,
                        candidateDescriptor.sha256));
    }


    @Test public void startupRecoveryRestoresPreviousSignedPackageAfterMetadataSwitchCrash()
            throws Exception {
        File root = temporary.newFolder("signed-update-metadata-switch-crash");
        File installedDirectory = new File(root, "installed");
        File transactionDirectory = new File(root, "transactions");
        File stagedDirectory = new File(root, "staged");
        PluginRecord previous = record("1.0.0", PluginRecord.State.INSTALLED_DISABLED);
        PluginRecord candidate = record("1.1.0", PluginRecord.State.INSTALLED_DISABLED);
        KeyPairGenerator generator = KeyPairGenerator.getInstance("Ed25519");
        KeyPair keyPair = generator.generateKeyPair();
        LocalPluginPublisherTrustStore trust = new LocalPluginPublisherTrustStore(root);
        trust.recordExplicitEnrollment(TEST_PUBLISHER, TEST_KEY_ID,
                keyPair.getPublic().getEncoded(), true);

        File previousArchive = signedPackage(root, previous, keyPair, "export default 1; // previous");
        File candidateArchive = signedPackage(root, candidate, keyPair, "export default 2; // candidate");
        PluginPackageDescriptor previousDescriptor = descriptor(previousArchive, previous);
        PluginPackageDescriptor candidateDescriptor = descriptor(candidateArchive, candidate);
        PluginPackageStagingStore staging = new PluginPackageStagingStore(stagedDirectory);
        PluginPackageStagingStore.StagedPackage previousStaged =
                staging.stage(previousArchive, previousDescriptor);
        PluginPackageInstallStore packageStore = new PluginPackageInstallStore(installedDirectory);
        File installedPrevious = packageStore.installDisabled(previousStaged, previousDescriptor, previous);
        assertTrue(staging.delete(previousStaged));

        PluginPackageStagingStore.StagedPackage candidateStaged =
                staging.stage(candidateArchive, candidateDescriptor);
        PluginInstallReviewCoordinator reviews = new PluginInstallReviewCoordinator(transactionDirectory);
        PluginInstallTransactionJournal.Transaction review = reviews.beginReview(candidateStaged,
                candidateDescriptor, candidate, TEST_PUBLISHER, "1.0.0", "1.0.0-draft",
                Collections.singletonMap("storage.private", 1));
        LocalPluginInstallConsentStore consent = new LocalPluginInstallConsentStore(root);
        consent.recordExplicitConsent(candidate.id, TEST_PUBLISHER, candidate.version,
                candidateDescriptor.sha256, 3000L);
        reviews.recordExplicitConsent(review.id, candidateStaged, consent);

        PluginRepository repository = repository(previous);
        LocalPluginPermissionStore permissions = new LocalPluginPermissionStore(root);
        permissions.put(new PluginPermissionStore.Decision(previous.id,
                "storage.private", true, 1234L));
        PluginPackageUpdateJournal journal = new PluginPackageUpdateJournal(transactionDirectory);
        PluginPackageUpdateJournal.Transaction update = journal.begin(previous, previousDescriptor,
                candidate, candidateDescriptor, review.id);

        packageStore.installDisabled(candidateStaged, candidateDescriptor, candidate);
        journal.advance(update.id, PluginPackageUpdateJournal.State.PREPARED,
                PluginPackageUpdateJournal.State.CANDIDATE_STORED);
        permissions.removeAll(previous.id);
        journal.advance(update.id, PluginPackageUpdateJournal.State.CANDIDATE_STORED,
                PluginPackageUpdateJournal.State.PERMISSIONS_CLEARED);
        repository.put(candidate);
        journal.advance(update.id, PluginPackageUpdateJournal.State.PERMISSIONS_CLEARED,
                PluginPackageUpdateJournal.State.METADATA_SWITCHED);
        // Simulated process death: candidate metadata is current, but review/update completion
        // has not been durably recorded. Startup must restore the verified previous package.
        assertEquals(candidate, repository.get(candidate.id));

        int recovered = new PluginPackageUpdateCoordinator(installedDirectory,
                transactionDirectory, repository).recoverInterruptedUpdates(trust, permissions,
                    Collections.singletonMap("storage.private", 1), "1.0.0", staging, consent);

        assertEquals(1, recovered);
        assertEquals("Recovery restores previous metadata as disabled", previous,
                repository.get(previous.id));
        assertTrue("Previous signed bytes remain verified", packageStore.verifyInstalled(previous,
                previousDescriptor));
        assertFalse("Uncommitted candidate package is removed after old metadata read-back",
                packageStore.verifyInstalled(candidate, candidateDescriptor));
        assertNull("No previous capability grant is resurrected",
                permissions.get(previous.id, "storage.private"));
        assertEquals(PluginPackageUpdateJournal.State.ROLLED_BACK, journal.get(update.id).state);
        assertEquals("Abandoned review is durably cancelled",
                PluginInstallTransactionJournal.State.ROLLED_BACK,
                new PluginInstallTransactionJournal(transactionDirectory).get(review.id).state);
        assertFalse("Interrupted candidate staging is cleaned", candidateStaged.isIntact());
        assertFalse("Exact candidate consent is withdrawn",
                consent.hasConsent(candidate.id, TEST_PUBLISHER, candidate.version,
                        candidateDescriptor.sha256));
        assertTrue("The previous package existed before the simulated crash", installedPrevious.isFile());
    }


    @Test public void startupRecoveryRestoresSignedPreviousPackageAcrossEveryInterruptedUpdatePhase()
            throws Exception {
        PluginPackageUpdateJournal.State[] phases = {
                PluginPackageUpdateJournal.State.PREPARED,
                PluginPackageUpdateJournal.State.CANDIDATE_STORED,
                PluginPackageUpdateJournal.State.PERMISSIONS_CLEARED,
                PluginPackageUpdateJournal.State.METADATA_SWITCHED,
                PluginPackageUpdateJournal.State.ROLLBACK_PENDING,
                PluginPackageUpdateJournal.State.ROLLBACK_PENDING
        };
        boolean[] candidateIsCurrent = {false, false, false, true, true, false};
        boolean[] candidateWasStored = {false, true, true, true, true, true};

        for (int scenario = 0; scenario < phases.length; scenario++) {
            PluginPackageUpdateJournal.State phase = phases[scenario];
            File root = temporary.newFolder("crash-recovery-" + scenario + "-" + phase);
            File installedDirectory = new File(root, "installed");
            File transactionDirectory = new File(root, "transactions");
            PluginRecord previous = record("1.0.0", PluginRecord.State.INSTALLED_DISABLED);
            if (scenario == 0) previous = previous.withInvalidatedCapability("storage.private");
            PluginRecord candidate = record("1.1.0", PluginRecord.State.INSTALLED_DISABLED);
            KeyPair keyPair = KeyPairGenerator.getInstance("Ed25519").generateKeyPair();
            LocalPluginPublisherTrustStore trust = new LocalPluginPublisherTrustStore(root);
            trust.recordExplicitEnrollment(TEST_PUBLISHER, TEST_KEY_ID,
                    keyPair.getPublic().getEncoded(), true);
            File previousArchive = signedPackage(root, previous, keyPair,
                    "export default 1; // recovery previous");
            File candidateArchive = signedPackage(root, candidate, keyPair,
                    "export default 2; // recovery candidate");
            PluginPackageDescriptor previousDescriptor = descriptor(previousArchive, previous);
            PluginPackageDescriptor candidateDescriptor = descriptor(candidateArchive, candidate);
            PluginPackageStagingStore staging = new PluginPackageStagingStore(new File(root, "staged"));
            PluginPackageStagingStore.StagedPackage previousStaged =
                    staging.stage(previousArchive, previousDescriptor);
            new PluginPackageInstallStore(installedDirectory).installDisabled(
                    previousStaged, previousDescriptor, previous);
            assertTrue(staging.delete(previousStaged));

            PluginPackageStagingStore.StagedPackage candidateStaged =
                    staging.stage(candidateArchive, candidateDescriptor);
            PluginInstallReviewCoordinator reviews = new PluginInstallReviewCoordinator(transactionDirectory);
            PluginInstallTransactionJournal.Transaction review = reviews.beginReview(candidateStaged,
                    candidateDescriptor, candidate, TEST_PUBLISHER, "1.0.0", "1.0.0-draft",
                    Collections.singletonMap("storage.private", 1));
            LocalPluginInstallConsentStore consent = new LocalPluginInstallConsentStore(root);
            consent.recordExplicitConsent(candidate.id, TEST_PUBLISHER, candidate.version,
                    candidateDescriptor.sha256, 3000L + scenario);
            reviews.recordExplicitConsent(review.id, candidateStaged, consent);

            PluginPackageUpdateJournal journal = new PluginPackageUpdateJournal(transactionDirectory);
            PluginPackageUpdateJournal.Transaction update = journal.begin(previous, previousDescriptor,
                    candidate, candidateDescriptor, review.id);
            if (candidateWasStored[scenario]) {
                new PluginPackageInstallStore(installedDirectory).installDisabled(
                        candidateStaged, candidateDescriptor, candidate);
            }
            LocalPluginPermissionStore permissions = new LocalPluginPermissionStore(root);
            permissions.put(new PluginPermissionStore.Decision(previous.id,
                    "storage.private", true, 4000L + scenario));
            if (phase == PluginPackageUpdateJournal.State.PERMISSIONS_CLEARED
                    || phase == PluginPackageUpdateJournal.State.METADATA_SWITCHED
                    || phase == PluginPackageUpdateJournal.State.ROLLBACK_PENDING) {
                permissions.removeAll(previous.id);
            }

            PluginPackageUpdateJournal.State current = PluginPackageUpdateJournal.State.PREPARED;
            if (phase != PluginPackageUpdateJournal.State.PREPARED) {
                journal.advance(update.id, current, PluginPackageUpdateJournal.State.CANDIDATE_STORED);
                current = PluginPackageUpdateJournal.State.CANDIDATE_STORED;
            }
            if (phase == PluginPackageUpdateJournal.State.PERMISSIONS_CLEARED
                    || phase == PluginPackageUpdateJournal.State.METADATA_SWITCHED
                    || phase == PluginPackageUpdateJournal.State.ROLLBACK_PENDING) {
                journal.advance(update.id, current, PluginPackageUpdateJournal.State.PERMISSIONS_CLEARED);
                current = PluginPackageUpdateJournal.State.PERMISSIONS_CLEARED;
            }
            if (phase == PluginPackageUpdateJournal.State.METADATA_SWITCHED
                    || phase == PluginPackageUpdateJournal.State.ROLLBACK_PENDING) {
                journal.advance(update.id, current, PluginPackageUpdateJournal.State.METADATA_SWITCHED);
                current = PluginPackageUpdateJournal.State.METADATA_SWITCHED;
            }
            if (phase == PluginPackageUpdateJournal.State.ROLLBACK_PENDING) {
                journal.advance(update.id, current, PluginPackageUpdateJournal.State.ROLLBACK_PENDING);
            }

            PluginRepository repository = repository(candidateIsCurrent[scenario] ? candidate : previous);
            PluginPackageUpdateCoordinator coordinator = new PluginPackageUpdateCoordinator(
                    installedDirectory, transactionDirectory, repository);
            int recovered = coordinator.recoverInterruptedUpdates(trust, permissions,
                    Collections.singletonMap("storage.private", 1), "1.0.0", staging, consent);

            assertEquals("One interrupted update must be recovered for phase " + phase, 1, recovered);
            assertEquals("Recovery restores the previous disabled record for phase " + phase,
                    previous, repository.get(previous.id));
            assertEquals(PluginPackageUpdateJournal.State.ROLLED_BACK, journal.get(update.id).state);
            assertTrue("Previous signed package remains intact for phase " + phase,
                    new PluginPackageInstallStore(installedDirectory)
                            .verifyInstalled(previous, previousDescriptor));
            assertFalse("Candidate package is removed after restoration for phase " + phase,
                    new PluginPackageInstallStore(installedDirectory)
                            .verifyInstalled(candidate, candidateDescriptor));
            assertFalse("Candidate staging and review consent are cleaned for phase " + phase,
                    staging.hasStagingArtifacts(candidateStaged.stagingId));
            assertFalse("Interrupted update review consent is withdrawn for phase " + phase,
                    consent.hasConsent(candidate.id, TEST_PUBLISHER, candidate.version,
                            candidateDescriptor.sha256));
            if (phase == PluginPackageUpdateJournal.State.PREPARED) {
                assertTrue("A PREPARED update never crossed the permission boundary",
                        permissions.get(previous.id, "storage.private").granted);
                if (scenario == 0) {
                    assertTrue("PREPARED recovery preserves the durable Deny marker",
                            repository.get(previous.id).isCapabilityInvalidated("storage.private"));
                    assertFalse("Retained stale Allow cannot enable an invalidated capability",
                            new PluginLifecycle(repository, permissions).enable(previous.id));
                    assertEquals(PluginRecord.State.INSTALLED_DISABLED, repository.get(previous.id).state);
                }
            } else {
                assertNull("Later interrupted phases fail closed and do not restore grants",
                        permissions.get(previous.id, "storage.private"));
            }
        }
    }


    @Test public void completedUpdateIsNeverAutomaticallyRolledBackDuringStartupRecovery()
            throws Exception {
        File root = temporary.newFolder("completed-update-startup");
        File installedDirectory = new File(root, "installed");
        File transactionDirectory = new File(root, "transactions");
        PluginRecord previous = record("1.0.0", PluginRecord.State.INSTALLED_DISABLED);
        PluginRecord candidate = record("1.1.0", PluginRecord.State.INSTALLED_DISABLED);
        KeyPair keyPair = KeyPairGenerator.getInstance("Ed25519").generateKeyPair();
        LocalPluginPublisherTrustStore trust = new LocalPluginPublisherTrustStore(root);
        trust.recordExplicitEnrollment(TEST_PUBLISHER, TEST_KEY_ID,
                keyPair.getPublic().getEncoded(), true);
        File previousArchive = signedPackage(root, previous, keyPair, "export default 1;");
        File candidateArchive = signedPackage(root, candidate, keyPair, "export default 2;");
        PluginPackageDescriptor previousDescriptor = descriptor(previousArchive, previous);
        PluginPackageDescriptor candidateDescriptor = descriptor(candidateArchive, candidate);
        PluginPackageStagingStore staging = new PluginPackageStagingStore(new File(root, "staged"));
        PluginPackageStagingStore.StagedPackage previousStaged =
                staging.stage(previousArchive, previousDescriptor);
        PluginPackageInstallStore packageStore = new PluginPackageInstallStore(installedDirectory);
        packageStore.installDisabled(previousStaged, previousDescriptor, previous);
        assertTrue(staging.delete(previousStaged));
        PluginPackageStagingStore.StagedPackage candidateStaged =
                staging.stage(candidateArchive, candidateDescriptor);
        packageStore.installDisabled(candidateStaged, candidateDescriptor, candidate);

        PluginInstallReviewCoordinator reviews = new PluginInstallReviewCoordinator(transactionDirectory);
        PluginInstallTransactionJournal.Transaction review = reviews.beginReview(candidateStaged,
                candidateDescriptor, candidate, TEST_PUBLISHER, "1.0.0", "1.0.0-draft",
                Collections.singletonMap("storage.private", 1));
        LocalPluginInstallConsentStore consent = new LocalPluginInstallConsentStore(root);
        consent.recordExplicitConsent(candidate.id, TEST_PUBLISHER, candidate.version,
                candidateDescriptor.sha256, 5000L);
        reviews.recordExplicitConsent(review.id, candidateStaged, consent);
        reviews.markInstalledDisabled(review.id, candidateStaged);
        assertTrue(staging.delete(candidateStaged));

        PluginPackageUpdateJournal journal = new PluginPackageUpdateJournal(transactionDirectory);
        PluginPackageUpdateJournal.Transaction update = journal.begin(previous, previousDescriptor,
                candidate, candidateDescriptor, review.id);
        journal.advance(update.id, PluginPackageUpdateJournal.State.PREPARED,
                PluginPackageUpdateJournal.State.CANDIDATE_STORED);
        journal.advance(update.id, PluginPackageUpdateJournal.State.CANDIDATE_STORED,
                PluginPackageUpdateJournal.State.PERMISSIONS_CLEARED);
        journal.advance(update.id, PluginPackageUpdateJournal.State.PERMISSIONS_CLEARED,
                PluginPackageUpdateJournal.State.METADATA_SWITCHED);
        journal.advance(update.id, PluginPackageUpdateJournal.State.METADATA_SWITCHED,
                PluginPackageUpdateJournal.State.COMPLETED);

        PluginRepository repository = repository(candidate);
        LocalPluginPermissionStore permissions = new LocalPluginPermissionStore(root);
        permissions.put(new PluginPermissionStore.Decision(candidate.id,
                "storage.private", true, 6000L));
        PluginPackageUpdateCoordinator coordinator = new PluginPackageUpdateCoordinator(
                installedDirectory, transactionDirectory, repository);
        assertEquals(0, coordinator.recoverInterruptedUpdates(trust, permissions,
                Collections.singletonMap("storage.private", 1), "1.0.0", staging, consent));

        assertEquals("A completed update remains current after startup recovery",
                candidate, repository.get(candidate.id));
        assertTrue("Both immutable versions remain available until explicit rollback",
                packageStore.verifyInstalled(previous, previousDescriptor)
                        && packageStore.verifyInstalled(candidate, candidateDescriptor));
        assertTrue("Startup recovery does not revoke a later explicit capability grant",
                permissions.get(candidate.id, "storage.private").granted);
        assertTrue("Completed update consent remains bound to the exact candidate",
                consent.hasConsent(candidate.id, TEST_PUBLISHER, candidate.version,
                        candidateDescriptor.sha256));
        assertEquals(PluginPackageUpdateJournal.State.COMPLETED, journal.get(update.id).state);
    }

    @Test public void updateRequiresSeparateExplicitConfirmationBeforeTouchingStores() throws Exception {
        File root = temporary.newFolder("update-confirmation");
        PluginPackageUpdateCoordinator coordinator = new PluginPackageUpdateCoordinator(
                new File(root, "installed"), new File(root, "transactions"), repository(record("1.0.0",
                        PluginRecord.State.INSTALLED_DISABLED)));
        try {
            coordinator.updateDisabled(null, null, null, null, null, null, null, null,
                    null, null, null, false);
            fail("Package consent must not replace the separate host update confirmation");
        } catch (java.io.IOException expected) {
            assertTrue(expected.getMessage().contains("explicit host update confirmation"));
        }
        assertFalse(new File(root, "installed").exists());
    }


    @Test public void updateWaitsForSharedLifecycleAndPermissionGate() throws Exception {
        File root = temporary.newFolder("update-shared-gate");
        PluginPackageUpdateCoordinator coordinator = new PluginPackageUpdateCoordinator(
                new File(root, "installed"), new File(root, "transactions"),
                repository(record("1.0.0", PluginRecord.State.INSTALLED_DISABLED)));
        CountDownLatch started = new CountDownLatch(1);
        CountDownLatch finished = new CountDownLatch(1);
        AtomicReference<Throwable> failure = new AtomicReference<>();
        Thread update = new Thread(() -> {
            started.countDown();
            try {
                coordinator.updateDisabled(null, null, null, null, null, null, null, null,
                        null, null, null, false);
            } catch (Throwable expected) {
                failure.set(expected);
            } finally {
                finished.countDown();
            }
        }, "plugin-update-gate-regression");

        synchronized (PluginPermissionGate.LOCK) {
            update.start();
            assertTrue("Update worker should start", started.await(2, TimeUnit.SECONDS));
            long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(2);
            while (update.getState() != Thread.State.BLOCKED && System.nanoTime() < deadline) {
                Thread.yield();
            }
            assertEquals("Update must block on the shared lifecycle/permission monitor",
                    Thread.State.BLOCKED, update.getState());
            assertEquals("The blocked update must not finish", 1L, finished.getCount());
        }
        assertTrue("Update should proceed after the shared gate is released",
                finished.await(2, TimeUnit.SECONDS));
        assertTrue("The worker should reach the explicit confirmation guard",
                failure.get() instanceof java.io.IOException);
        assertTrue(failure.get().getMessage().contains("explicit host update confirmation"));
    }


    @Test public void startupUpdateRecoveryIsNoOpWhenNoUpdateJournalExists() throws Exception {
        File root = temporary.newFolder("empty-update-recovery");
        PluginPackageUpdateCoordinator coordinator = new PluginPackageUpdateCoordinator(
                new File(root, "installed"), new File(root, "transactions"),
                repository(record("1.0.0", PluginRecord.State.INSTALLED_DISABLED)));
        assertEquals(0, coordinator.recoverInterruptedUpdates(
                new LocalPluginPublisherTrustStore(root), new LocalPluginPermissionStore(root),
                Collections.emptyMap(), "1.0.0"));
    }

    @Test public void enabledPluginMustBeDisabledBeforeUpdate() throws Exception {
        File root = temporary.newFolder("enabled-update");
        PluginRecord enabled = record("1.0.0", PluginRecord.State.ENABLED);
        PluginRecord candidate = record("1.1.0", PluginRecord.State.INSTALLED_DISABLED);
        Object[] values = stage(root, candidate.version, "candidate bytes");
        PluginPackageStagingStore staging = (PluginPackageStagingStore) values[0];
        PluginPackageStagingStore.StagedPackage staged =
                (PluginPackageStagingStore.StagedPackage) values[1];
        PluginPackageDescriptor descriptor = (PluginPackageDescriptor) values[2];
        PluginRepository repository = repository(enabled);
        PluginPackageUpdateCoordinator coordinator = new PluginPackageUpdateCoordinator(
                new File(root, "installed"), new File(root, "transactions"), repository);

        try {
            coordinator.updateDisabled(staged, staging, descriptor, enabled, candidate,
                    new LocalPluginInstallConsentStore(root), new LocalPluginPublisherTrustStore(root),
                    new LocalPluginPermissionStore(root), Collections.emptyMap(),
                    "1.0.0", "1.0.0-draft", true);
            fail("An enabled plugin must never be replaced by the update coordinator");
        } catch (java.io.IOException expected) {
            assertTrue(expected.getMessage().contains("disabled before"));
        }
        assertEquals(PluginRecord.State.ENABLED, repository.get(enabled.id).state);
        assertTrue("Candidate remains staged for explicit review cleanup", staged.isIntact());
        assertFalse(new File(root, "installed").exists());
    }


    @Test public void tamperedPreviousPackageBlocksUpdateAndPreservesCurrentMetadataAndGrants()
            throws Exception {
        File root = temporary.newFolder("tampered-previous-package");
        File installedDirectory = new File(root, "installed");
        assertTrue(installedDirectory.mkdirs());
        PluginRecord installed = record("1.0.0", PluginRecord.State.INSTALLED_DISABLED);
        PluginRecord candidate = record("1.1.0", PluginRecord.State.INSTALLED_DISABLED);
        Object[] values = stage(root, candidate.version, "candidate bytes");
        PluginPackageStagingStore staging = (PluginPackageStagingStore) values[0];
        PluginPackageStagingStore.StagedPackage staged =
                (PluginPackageStagingStore.StagedPackage) values[1];
        PluginPackageDescriptor descriptor = (PluginPackageDescriptor) values[2];

        String falseDigest = sha256("different original bytes".getBytes(StandardCharsets.UTF_8));
        File tamperedPrevious = new File(installedDirectory,
                installed.id + "-" + installed.version + "-" + falseDigest + ".zip");
        try (FileOutputStream output = new FileOutputStream(tamperedPrevious)) {
            output.write("tampered bytes".getBytes(StandardCharsets.UTF_8));
        }

        PluginRepository repository = repository(installed);
        LocalPluginPermissionStore permissions = new LocalPluginPermissionStore(root);
        permissions.put(new PluginPermissionStore.Decision(installed.id, "storage.private", true, 1234L));
        PluginPackageUpdateCoordinator coordinator = new PluginPackageUpdateCoordinator(
                installedDirectory, new File(root, "transactions"), repository);

        try {
            coordinator.updateDisabled(staged, staging, descriptor, installed, candidate,
                    new LocalPluginInstallConsentStore(root), new LocalPluginPublisherTrustStore(root),
                    permissions, Collections.emptyMap(), "1.0.0", "1.0.0-draft", true);
            fail("A tampered previous package must block update");
        } catch (java.io.IOException expected) {
            assertTrue(expected.getMessage().contains("digest mismatch"));
        }
        assertEquals("Previous version remains authoritative", "1.0.0",
                repository.get(installed.id).version);
        assertTrue("Previous explicit grants remain unchanged", 
                permissions.get(installed.id, "storage.private").granted);
        assertTrue("Candidate remains staged for safe review cleanup", staged.isIntact());
        assertFalse("Candidate package must not be installed", new File(installedDirectory,
                candidate.id + "-" + candidate.version + "-" + descriptor.sha256 + ".zip").exists());
    }

    @Test public void interruptedRollbackFailsClosedWhenPreviousPackageIsMissing() throws Exception {
        File root = temporary.newFolder("interrupted-update-missing-old-package");
        PluginRecord previous = record("1.0.0", PluginRecord.State.INSTALLED_DISABLED);
        PluginRecord candidate = record("1.1.0", PluginRecord.State.INSTALLED_DISABLED);
        String oldDigest = "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa";
        String newDigest = "bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb";
        PluginPackageDescriptor oldDescriptor = new PluginPackageDescriptor(previous.id,
                previous.packageName, previous.version, oldDigest, 128L);
        PluginPackageDescriptor newDescriptor = new PluginPackageDescriptor(candidate.id,
                candidate.packageName, candidate.version, newDigest, 128L);
        PluginPackageUpdateJournal journal = new PluginPackageUpdateJournal(
                new File(root, "transactions"));
        PluginPackageUpdateJournal.Transaction tx = journal.begin(previous, oldDescriptor,
                candidate, newDescriptor, "00000000-0000-0000-0000-000000000001");
        journal.advance(tx.id, PluginPackageUpdateJournal.State.PREPARED,
                PluginPackageUpdateJournal.State.CANDIDATE_STORED);

        PluginRepository repository = repository(previous);
        LocalPluginPermissionStore permissions = new LocalPluginPermissionStore(root);
        permissions.put(new PluginPermissionStore.Decision(previous.id, "storage.private", true, 1234L));
        PluginPackageUpdateCoordinator coordinator = new PluginPackageUpdateCoordinator(
                new File(root, "installed"), new File(root, "transactions"), repository);

        try {
            coordinator.recoverInterruptedUpdates(new LocalPluginPublisherTrustStore(root),
                    permissions, Collections.emptyMap(), "1.0.0");
            fail("Missing rollback bytes must prevent automatic metadata restoration");
        } catch (java.io.IOException expected) {
            assertTrue(expected.getMessage().contains("digest verification"));
        }
        assertEquals("Previous metadata remains authoritative", previous,
                repository.get(previous.id));
        assertTrue("Recovery must not mutate existing grants when old bytes cannot be verified",
                permissions.get(previous.id, "storage.private").granted);
        assertEquals("Failed recovery remains durably pending",
                PluginPackageUpdateJournal.State.ROLLBACK_PENDING, journal.get(tx.id).state);
    }

    @Test public void completedUpdateRollbackRequiresSeparateExplicitOwnerConfirmation() throws Exception {
        File root = temporary.newFolder("update-rollback-confirmation");
        PluginRecord previous = record("1.0.0", PluginRecord.State.INSTALLED_DISABLED);
        PluginRecord candidate = record("1.1.0", PluginRecord.State.INSTALLED_DISABLED);
        String oldDigest = "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa";
        String newDigest = "bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb";
        PluginPackageUpdateJournal journal = new PluginPackageUpdateJournal(
                new File(root, "transactions"));
        PluginPackageUpdateJournal.Transaction tx = journal.begin(previous,
                new PluginPackageDescriptor(previous.id, previous.packageName, previous.version,
                        oldDigest, 128L), candidate,
                new PluginPackageDescriptor(candidate.id, candidate.packageName, candidate.version,
                        newDigest, 128L), "00000000-0000-0000-0000-000000000002");
        journal.advance(tx.id, PluginPackageUpdateJournal.State.PREPARED,
                PluginPackageUpdateJournal.State.CANDIDATE_STORED);
        journal.advance(tx.id, PluginPackageUpdateJournal.State.CANDIDATE_STORED,
                PluginPackageUpdateJournal.State.PERMISSIONS_CLEARED);
        journal.advance(tx.id, PluginPackageUpdateJournal.State.PERMISSIONS_CLEARED,
                PluginPackageUpdateJournal.State.METADATA_SWITCHED);
        journal.advance(tx.id, PluginPackageUpdateJournal.State.METADATA_SWITCHED,
                PluginPackageUpdateJournal.State.COMPLETED);

        PluginRepository repository = repository(candidate);
        PluginPackageUpdateCoordinator coordinator = new PluginPackageUpdateCoordinator(
                new File(root, "installed"), new File(root, "transactions"), repository);
        try {
            coordinator.rollbackCompletedUpdate(tx.id, false, null, null,
                    new LocalPluginInstallConsentStore(root), null, "1.0.0");
            fail("A completed update must require separate explicit owner confirmation");
        } catch (java.io.IOException expected) {
            assertTrue(expected.getMessage().contains("explicit host rollback confirmation"));
        }
        assertEquals(candidate, repository.get(candidate.id));
        assertEquals(PluginPackageUpdateJournal.State.COMPLETED, journal.get(tx.id).state);
    }


    @Test public void completedRollbackRejectsMissingConsentStoreBeforeChangingJournalOrState()
            throws Exception {
        File root = temporary.newFolder("rollback-missing-consent-store");
        PluginRecord previous = record("1.0.0", PluginRecord.State.INSTALLED_DISABLED);
        PluginRecord candidate = record("1.1.0", PluginRecord.State.INSTALLED_DISABLED);
        String oldDigest = "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa";
        String newDigest = "bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb";
        PluginPackageUpdateJournal journal = new PluginPackageUpdateJournal(
                new File(root, "transactions"));
        PluginPackageUpdateJournal.Transaction tx = journal.begin(previous,
                new PluginPackageDescriptor(previous.id, previous.packageName, previous.version,
                        oldDigest, 128L), candidate,
                new PluginPackageDescriptor(candidate.id, candidate.packageName, candidate.version,
                        newDigest, 128L), "00000000-0000-0000-0000-000000000004");
        journal.advance(tx.id, PluginPackageUpdateJournal.State.PREPARED,
                PluginPackageUpdateJournal.State.CANDIDATE_STORED);
        journal.advance(tx.id, PluginPackageUpdateJournal.State.CANDIDATE_STORED,
                PluginPackageUpdateJournal.State.PERMISSIONS_CLEARED);
        journal.advance(tx.id, PluginPackageUpdateJournal.State.PERMISSIONS_CLEARED,
                PluginPackageUpdateJournal.State.METADATA_SWITCHED);
        journal.advance(tx.id, PluginPackageUpdateJournal.State.METADATA_SWITCHED,
                PluginPackageUpdateJournal.State.COMPLETED);

        PluginRepository repository = repository(candidate);
        LocalPluginPermissionStore permissions = new LocalPluginPermissionStore(root);
        permissions.put(new PluginPermissionStore.Decision(candidate.id,
                "storage.private", true, 1234L));
        File installedDirectory = new File(root, "installed");
        PluginPackageUpdateCoordinator coordinator = new PluginPackageUpdateCoordinator(
                installedDirectory, new File(root, "transactions"), repository);

        try {
            coordinator.rollbackCompletedUpdate(tx.id, true,
                    new LocalPluginPublisherTrustStore(root), permissions, null,
                    Collections.emptyMap(), "1.0.0");
            fail("Rollback must reject missing consent storage before changing durable state");
        } catch (IllegalArgumentException expected) {
            assertTrue(expected.getMessage().contains("consent storage"));
        }

        assertEquals("The completed candidate remains installed in metadata",
                candidate, repository.get(candidate.id));
        assertEquals("The rollback journal remains completed",
                PluginPackageUpdateJournal.State.COMPLETED, journal.get(tx.id).state);
        assertTrue("Existing candidate permissions remain untouched",
                permissions.get(candidate.id, "storage.private").granted);
        assertFalse("No package filesystem mutation occurs before dependency validation",
                installedDirectory.exists());
    }

    @Test public void completedRollbackRefusesStaleInstalledMetadataBeforeTouchingPackageStores()
            throws Exception {
        File root = temporary.newFolder("stale-update-rollback");
        PluginRecord previous = record("1.0.0", PluginRecord.State.INSTALLED_DISABLED);
        PluginRecord candidate = record("1.1.0", PluginRecord.State.INSTALLED_DISABLED);
        String oldDigest = "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa";
        String newDigest = "bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb";
        PluginPackageUpdateJournal journal = new PluginPackageUpdateJournal(
                new File(root, "transactions"));
        PluginPackageUpdateJournal.Transaction tx = journal.begin(previous,
                new PluginPackageDescriptor(previous.id, previous.packageName, previous.version,
                        oldDigest, 128L), candidate,
                new PluginPackageDescriptor(candidate.id, candidate.packageName, candidate.version,
                        newDigest, 128L), "00000000-0000-0000-0000-000000000003");
        journal.advance(tx.id, PluginPackageUpdateJournal.State.PREPARED,
                PluginPackageUpdateJournal.State.CANDIDATE_STORED);
        journal.advance(tx.id, PluginPackageUpdateJournal.State.CANDIDATE_STORED,
                PluginPackageUpdateJournal.State.PERMISSIONS_CLEARED);
        journal.advance(tx.id, PluginPackageUpdateJournal.State.PERMISSIONS_CLEARED,
                PluginPackageUpdateJournal.State.METADATA_SWITCHED);
        journal.advance(tx.id, PluginPackageUpdateJournal.State.METADATA_SWITCHED,
                PluginPackageUpdateJournal.State.COMPLETED);

        PluginRepository repository = repository(previous);
        PluginPackageUpdateCoordinator coordinator = new PluginPackageUpdateCoordinator(
                new File(root, "installed"), new File(root, "transactions"), repository);
        try {
            coordinator.rollbackCompletedUpdate(tx.id, true,
                    new LocalPluginPublisherTrustStore(root), new LocalPluginPermissionStore(root),
                    new LocalPluginInstallConsentStore(root), Collections.emptyMap(), "1.0.0");
            fail("Rollback must refuse when installed metadata no longer matches the completed update");
        } catch (java.io.IOException expected) {
            assertTrue(expected.getMessage().contains("metadata changed"));
        }
        assertEquals(previous, repository.get(previous.id));
        assertEquals(PluginPackageUpdateJournal.State.COMPLETED, journal.get(tx.id).state);
        assertFalse("Stale rollback must not touch installed package storage",
                new File(root, "installed").exists());
    }

    @Test public void rejectsNonNewerCandidateBeforeChangingInstalledPackageOrPermissions() throws Exception {
        File root = temporary.newFolder("non-newer-update");
        PluginRecord installed = record("1.2.0", PluginRecord.State.INSTALLED_DISABLED);
        PluginRecord candidate = record("1.2.0", PluginRecord.State.INSTALLED_DISABLED);
        Object[] values = stage(root, candidate.version, "candidate bytes");
        PluginPackageStagingStore staging = (PluginPackageStagingStore) values[0];
        PluginPackageStagingStore.StagedPackage staged =
                (PluginPackageStagingStore.StagedPackage) values[1];
        PluginPackageDescriptor descriptor = (PluginPackageDescriptor) values[2];
        PluginRepository repository = repository(installed);
        LocalPluginPermissionStore permissions = new LocalPluginPermissionStore(root);
        permissions.put(new PluginPermissionStore.Decision(installed.id, "storage.private", true, 1234L));
        PluginPackageUpdateCoordinator coordinator = new PluginPackageUpdateCoordinator(
                new File(root, "installed"), new File(root, "transactions"), repository);

        try {
            coordinator.updateDisabled(staged, staging, descriptor, installed, candidate,
                    new LocalPluginInstallConsentStore(root), new LocalPluginPublisherTrustStore(root),
                    permissions, Collections.emptyMap(), "1.0.0", "1.0.0-draft", true);
            fail("Same-version candidate must not be accepted as an update");
        } catch (java.io.IOException expected) {
            assertTrue(expected.getMessage().contains("identity or version"));
        }
        assertEquals("Installed metadata must remain authoritative", "1.2.0",
                repository.get(installed.id).version);
        assertTrue("Existing explicit permission must remain unchanged before update admission",
                permissions.get(installed.id, "storage.private").granted);
        assertTrue("Rejected candidate remains staged", staged.isIntact());
        assertFalse(new File(root, "installed").exists());
    }
    @Test public void completedUpdateRecoveryReclaimsOnlyItsBoundStagingCopy() throws Exception {
        File root = temporary.newFolder("completed-update-staging-recovery");
        File installedDirectory = new File(root, "installed");
        File transactionDirectory = new File(root, "transactions");
        File stagedDirectory = new File(root, "staged");
        PluginRecord previous = record("1.0.0", PluginRecord.State.INSTALLED_DISABLED);
        PluginRecord candidate = record("1.1.0", PluginRecord.State.INSTALLED_DISABLED);
        KeyPairGenerator generator = KeyPairGenerator.getInstance("Ed25519");
        KeyPair keyPair = generator.generateKeyPair();
        LocalPluginPublisherTrustStore trust = new LocalPluginPublisherTrustStore(root);
        trust.recordExplicitEnrollment(TEST_PUBLISHER, TEST_KEY_ID,
                keyPair.getPublic().getEncoded(), true);
        File previousArchive = signedPackage(root, previous, keyPair, "previous package");
        File candidateArchive = signedPackage(root, candidate, keyPair, "candidate package");
        PluginPackageDescriptor previousDescriptor = descriptor(previousArchive, previous);
        PluginPackageDescriptor candidateDescriptor = descriptor(candidateArchive, candidate);
        PluginPackageStagingStore staging = new PluginPackageStagingStore(stagedDirectory);
        PluginPackageStagingStore.StagedPackage previousStaged = staging.stage(previousArchive, previousDescriptor);
        new PluginPackageInstallStore(installedDirectory).installDisabled(previousStaged, previousDescriptor, previous);
        assertTrue(staging.delete(previousStaged));
        PluginPackageStagingStore.StagedPackage candidateStaged = staging.stage(candidateArchive, candidateDescriptor);
        PluginInstallReviewCoordinator reviews = new PluginInstallReviewCoordinator(transactionDirectory);
        PluginInstallTransactionJournal.Transaction review = reviews.beginReview(candidateStaged,
                candidateDescriptor, candidate, TEST_PUBLISHER, "1.0.0", "1.0.0-draft",
                Collections.singletonMap("storage.private", 1));
        LocalPluginInstallConsentStore consent = new LocalPluginInstallConsentStore(root);
        consent.recordExplicitConsent(candidate.id, TEST_PUBLISHER, candidate.version,
                candidateDescriptor.sha256, 3000L);
        reviews.recordExplicitConsent(review.id, candidateStaged, consent);
        new PluginPackageInstallStore(installedDirectory)
                .installDisabled(candidateStaged, candidateDescriptor, candidate);
        reviews.markInstalledDisabled(review.id, candidateStaged);

        PluginPackageUpdateJournal journal = new PluginPackageUpdateJournal(transactionDirectory);
        PluginPackageUpdateJournal.Transaction update = journal.begin(previous, previousDescriptor,
                candidate, candidateDescriptor, review.id);
        journal.advance(update.id, PluginPackageUpdateJournal.State.PREPARED,
                PluginPackageUpdateJournal.State.CANDIDATE_STORED);
        journal.advance(update.id, PluginPackageUpdateJournal.State.CANDIDATE_STORED,
                PluginPackageUpdateJournal.State.PERMISSIONS_CLEARED);
        journal.advance(update.id, PluginPackageUpdateJournal.State.PERMISSIONS_CLEARED,
                PluginPackageUpdateJournal.State.METADATA_SWITCHED);
        journal.advance(update.id, PluginPackageUpdateJournal.State.METADATA_SWITCHED,
                PluginPackageUpdateJournal.State.COMPLETED);

        PluginPackageUpdateCoordinator coordinator = new PluginPackageUpdateCoordinator(
                installedDirectory, transactionDirectory, repository(candidate));
        coordinator.recoverInterruptedUpdates(trust, new LocalPluginPermissionStore(root),
                Collections.singletonMap("storage.private", 1), "1.0.0", staging, consent);

        assertEquals(PluginPackageUpdateJournal.State.COMPLETED, journal.get(update.id).state);
        assertFalse("Only the completed update's matching staged duplicate should be reclaimed",
                staging.hasStagingArtifacts(candidateStaged.stagingId));
        assertTrue(new PluginPackageInstallStore(installedDirectory)
                .verifyInstalled(candidate, candidateDescriptor));
    }

    @Test public void interruptedMetadataSwitchedRecoveryReclaimsCandidateStaging() throws Exception {
        File root = temporary.newFolder("interrupted-update-staging-cleanup");
        File installedDirectory = new File(root, "installed");
        File transactionDirectory = new File(root, "transactions");
        PluginRecord previous = record("1.0.0", PluginRecord.State.INSTALLED_DISABLED);
        PluginRecord candidate = record("1.1.0", PluginRecord.State.INSTALLED_DISABLED);
        KeyPairGenerator generator = KeyPairGenerator.getInstance("Ed25519");
        KeyPair keyPair = generator.generateKeyPair();
        LocalPluginPublisherTrustStore trust = new LocalPluginPublisherTrustStore(root);
        trust.recordExplicitEnrollment(TEST_PUBLISHER, TEST_KEY_ID,
                keyPair.getPublic().getEncoded(), true);
        File previousArchive = signedPackage(root, previous, keyPair, "previous update recovery");
        File candidateArchive = signedPackage(root, candidate, keyPair, "candidate update recovery");
        PluginPackageDescriptor previousDescriptor = descriptor(previousArchive, previous);
        PluginPackageDescriptor candidateDescriptor = descriptor(candidateArchive, candidate);
        PluginPackageStagingStore staging = new PluginPackageStagingStore(new File(root, "staged"));
        PluginPackageStagingStore.StagedPackage previousStaged = staging.stage(previousArchive, previousDescriptor);
        new PluginPackageInstallStore(installedDirectory).installDisabled(previousStaged, previousDescriptor, previous);
        assertTrue(staging.delete(previousStaged));
        PluginPackageStagingStore.StagedPackage candidateStaged = staging.stage(candidateArchive, candidateDescriptor);
        PluginInstallReviewCoordinator reviews = new PluginInstallReviewCoordinator(transactionDirectory);
        PluginInstallTransactionJournal.Transaction review = reviews.beginReview(candidateStaged,
                candidateDescriptor, candidate, TEST_PUBLISHER, "1.0.0", "1.0.0-draft",
                Collections.singletonMap("storage.private", 1));
        LocalPluginInstallConsentStore consent = new LocalPluginInstallConsentStore(root);
        consent.recordExplicitConsent(candidate.id, TEST_PUBLISHER, candidate.version,
                candidateDescriptor.sha256, 4000L);
        reviews.recordExplicitConsent(review.id, candidateStaged, consent);
        new PluginPackageInstallStore(installedDirectory)
                .installDisabled(candidateStaged, candidateDescriptor, candidate);
        reviews.markInstalledDisabled(review.id, candidateStaged);
        PluginPackageUpdateJournal journal = new PluginPackageUpdateJournal(transactionDirectory);
        PluginPackageUpdateJournal.Transaction update = journal.begin(previous, previousDescriptor,
                candidate, candidateDescriptor, review.id);
        journal.advance(update.id, PluginPackageUpdateJournal.State.PREPARED,
                PluginPackageUpdateJournal.State.CANDIDATE_STORED);
        journal.advance(update.id, PluginPackageUpdateJournal.State.CANDIDATE_STORED,
                PluginPackageUpdateJournal.State.PERMISSIONS_CLEARED);
        journal.advance(update.id, PluginPackageUpdateJournal.State.PERMISSIONS_CLEARED,
                PluginPackageUpdateJournal.State.METADATA_SWITCHED);

        PluginRepository repository = repository(candidate);
        PluginPackageUpdateCoordinator coordinator = new PluginPackageUpdateCoordinator(
                installedDirectory, transactionDirectory, repository);
        int recovered = coordinator.recoverInterruptedUpdates(trust,
                new LocalPluginPermissionStore(root),
                Collections.singletonMap("storage.private", 1), "1.0.0", staging, consent);

        assertEquals(1, recovered);
        assertEquals(previous, repository.get(previous.id));
        assertEquals(PluginPackageUpdateJournal.State.ROLLED_BACK, journal.get(update.id).state);
        assertFalse("Interrupted update staging must be reclaimed after verified rollback",
                staging.hasStagingArtifacts(candidateStaged.stagingId));
        assertFalse("Superseded candidate package must be removed after verified rollback",
                new File(installedDirectory, candidate.id + "-" + candidate.version
                        + "-" + candidateDescriptor.sha256 + ".zip").exists());
        assertFalse("Candidate consent must be withdrawn after rollback",
                consent.hasConsent(candidate.id, TEST_PUBLISHER, candidate.version,
                        candidateDescriptor.sha256));
    }

    @Test public void rolledBackRecoverySurfacesTamperedSupersededCandidate() throws Exception {
        File root = temporary.newFolder("tampered-superseded-candidate");
        File installedDirectory = new File(root, "installed");
        File transactionDirectory = new File(root, "transactions");
        PluginRecord previous = record("1.0.0", PluginRecord.State.INSTALLED_DISABLED);
        PluginRecord candidate = record("1.1.0", PluginRecord.State.INSTALLED_DISABLED);
        KeyPairGenerator generator = KeyPairGenerator.getInstance("Ed25519");
        KeyPair keyPair = generator.generateKeyPair();
        LocalPluginPublisherTrustStore trust = new LocalPluginPublisherTrustStore(root);
        trust.recordExplicitEnrollment(TEST_PUBLISHER, TEST_KEY_ID,
                keyPair.getPublic().getEncoded(), true);
        File candidateArchive = signedPackage(root, candidate, keyPair, "tampered candidate");
        PluginPackageDescriptor candidateDescriptor = descriptor(candidateArchive, candidate);
        PluginPackageStagingStore staging = new PluginPackageStagingStore(new File(root, "staged"));
        PluginPackageStagingStore.StagedPackage candidateStaged = staging.stage(candidateArchive, candidateDescriptor);
        PluginInstallReviewCoordinator reviews = new PluginInstallReviewCoordinator(transactionDirectory);
        PluginInstallTransactionJournal.Transaction review = reviews.beginReview(candidateStaged,
                candidateDescriptor, candidate, TEST_PUBLISHER, "1.0.0", "1.0.0-draft",
                Collections.singletonMap("storage.private", 1));
        LocalPluginInstallConsentStore consent = new LocalPluginInstallConsentStore(root);
        consent.recordExplicitConsent(candidate.id, TEST_PUBLISHER, candidate.version,
                candidateDescriptor.sha256, 5000L);
        reviews.recordExplicitConsent(review.id, candidateStaged, consent);
        new PluginPackageInstallStore(installedDirectory)
                .installDisabled(candidateStaged, candidateDescriptor, candidate);
        PluginPackageUpdateJournal journal = new PluginPackageUpdateJournal(transactionDirectory);
        PluginPackageUpdateJournal.Transaction update = journal.begin(previous,
                new PluginPackageDescriptor(previous.id, previous.packageName, previous.version,
                        "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", 128L),
                candidate, candidateDescriptor, review.id);
        journal.advance(update.id, PluginPackageUpdateJournal.State.PREPARED,
                PluginPackageUpdateJournal.State.CANDIDATE_STORED);
        journal.advance(update.id, PluginPackageUpdateJournal.State.CANDIDATE_STORED,
                PluginPackageUpdateJournal.State.PERMISSIONS_CLEARED);
        journal.advance(update.id, PluginPackageUpdateJournal.State.PERMISSIONS_CLEARED,
                PluginPackageUpdateJournal.State.METADATA_SWITCHED);
        journal.advance(update.id, PluginPackageUpdateJournal.State.METADATA_SWITCHED,
                PluginPackageUpdateJournal.State.ROLLBACK_PENDING);
        journal.advance(update.id, PluginPackageUpdateJournal.State.ROLLBACK_PENDING,
                PluginPackageUpdateJournal.State.ROLLED_BACK);
        File candidateFile = new File(installedDirectory, candidate.id + "-" + candidate.version
                + "-" + candidateDescriptor.sha256 + ".zip");
        try (FileOutputStream output = new FileOutputStream(candidateFile, false)) {
            output.write("tampered bytes".getBytes(StandardCharsets.UTF_8));
        }

        PluginPackageUpdateCoordinator coordinator = new PluginPackageUpdateCoordinator(
                installedDirectory, transactionDirectory, repository(previous));
        try {
            coordinator.recoverInterruptedUpdates(trust, new LocalPluginPermissionStore(root),
                    Collections.singletonMap("storage.private", 1), "1.0.0", staging, consent);
            fail("A present but tampered superseded package must surface a recovery failure");
        } catch (java.io.IOException expected) {
            assertTrue(expected.getMessage().contains("invalid")
                    || expected.getMessage().contains("digest mismatch"));
        }
        assertTrue("Unverified candidate bytes must be preserved for safe manual recovery",
                candidateFile.isFile());
        assertTrue("Consent must not be withdrawn before verified package cleanup",
                consent.hasConsent(candidate.id, TEST_PUBLISHER, candidate.version,
                        candidateDescriptor.sha256));
    }

    @Test public void legacyPreparedRecoveryPreservesNewerPermissionInvalidationMarker()
            throws Exception {
        File root = temporary.newFolder("legacy-prepared-update-marker-recovery");
        File installedDirectory = new File(root, "installed");
        File transactionDirectory = new File(root, "transactions");
        PluginRecord previous = record("1.0.0", PluginRecord.State.INSTALLED_DISABLED);
        PluginRecord currentPrevious = previous.withInvalidatedCapability("storage.private");
        PluginRecord candidate = record("1.1.0", PluginRecord.State.INSTALLED_DISABLED);
        KeyPairGenerator generator = KeyPairGenerator.getInstance("Ed25519");
        KeyPair keyPair = generator.generateKeyPair();
        LocalPluginPublisherTrustStore trust = new LocalPluginPublisherTrustStore(root);
        trust.recordExplicitEnrollment(TEST_PUBLISHER, TEST_KEY_ID,
                keyPair.getPublic().getEncoded(), true);
        File previousArchive = signedPackage(root, previous, keyPair, "legacy previous package");
        File candidateArchive = signedPackage(root, candidate, keyPair, "legacy candidate package");
        PluginPackageDescriptor previousDescriptor = descriptor(previousArchive, previous);
        PluginPackageDescriptor candidateDescriptor = descriptor(candidateArchive, candidate);
        PluginPackageStagingStore staging = new PluginPackageStagingStore(new File(root, "staged"));
        PluginPackageStagingStore.StagedPackage previousStaged = staging.stage(previousArchive, previousDescriptor);
        new PluginPackageInstallStore(installedDirectory).installDisabled(previousStaged, previousDescriptor, previous);
        assertTrue(staging.delete(previousStaged));
        PluginPackageStagingStore.StagedPackage candidateStaged = staging.stage(candidateArchive, candidateDescriptor);
        PluginInstallReviewCoordinator reviews = new PluginInstallReviewCoordinator(transactionDirectory);
        PluginInstallTransactionJournal.Transaction review = reviews.beginReview(candidateStaged,
                candidateDescriptor, candidate, TEST_PUBLISHER, "1.0.0", "1.0.0-draft",
                Collections.singletonMap("storage.private", 1));
        LocalPluginInstallConsentStore consent = new LocalPluginInstallConsentStore(root);
        consent.recordExplicitConsent(candidate.id, TEST_PUBLISHER, candidate.version,
                candidateDescriptor.sha256, 6000L);
        reviews.recordExplicitConsent(review.id, candidateStaged, consent);
        PluginPackageUpdateJournal journal = new PluginPackageUpdateJournal(transactionDirectory);
        PluginPackageUpdateJournal.Transaction update = journal.begin(previous, previousDescriptor,
                candidate, candidateDescriptor, review.id);
        File journalFile = new File(transactionDirectory,
                "syntax-plugin-update-" + update.id + ".json");
        JSONObject legacy = new JSONObject(new String(
                java.nio.file.Files.readAllBytes(journalFile.toPath()), StandardCharsets.UTF_8));
        legacy.getJSONObject("previousRecord").remove("invalidatedCapabilities");
        legacy.getJSONObject("candidateRecord").remove("invalidatedCapabilities");
        java.nio.file.Files.write(journalFile.toPath(),
                legacy.toString().getBytes(StandardCharsets.UTF_8));

        PluginRepository repository = repository(currentPrevious);
        LocalPluginPermissionStore permissions = new LocalPluginPermissionStore(root);
        permissions.put(new PluginPermissionStore.Decision(previous.id, "storage.private", true, 7000L));
        PluginPackageUpdateCoordinator coordinator = new PluginPackageUpdateCoordinator(
                installedDirectory, transactionDirectory, repository);
        coordinator.recoverInterruptedUpdates(trust, permissions,
                Collections.singletonMap("storage.private", 1), "1.0.0", staging, consent);

        PluginRecord recovered = repository.get(previous.id);
        assertTrue("Legacy PREPARED recovery must preserve a newer durable deny marker",
                recovered.isCapabilityInvalidated("storage.private"));
        assertEquals(PluginPackageUpdateJournal.State.ROLLED_BACK, journal.get(update.id).state);
        assertFalse("Legacy candidate staging is reclaimed only after verified rollback",
                staging.hasStagingArtifacts(candidateStaged.stagingId));
        assertTrue("The pre-update grant remains unusable under the preserved marker",
                permissions.get(previous.id, "storage.private").granted);
    }

}
