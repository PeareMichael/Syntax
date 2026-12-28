package com.pearemichael.syntax.plugin;

import static org.junit.Assert.*;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;
import java.io.File;
import java.io.FileOutputStream;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Collections;

public class PluginPackageInstallStoreTest {
    private static PluginRecord recordWithCapability(PluginRecord.State state) {
        return new PluginRecord("com.example.plugin", "org.example.plugin", "Example Plugin",
                "1.0.0", "test package", "1.0.0",
                Collections.singletonList("storage.private"), state);
    }

    private static String sha256(byte[] bytes) throws Exception {
        byte[] digest = MessageDigest.getInstance("SHA-256").digest(bytes);
        StringBuilder value = new StringBuilder();
        for (byte item : digest) value.append(String.format(java.util.Locale.ROOT, "%02x", item & 255));
        return value.toString();
    }

    @Test public void uninstallFindsAndRemovesOnlyDigestVerifiedCurrentPackage() throws Exception {
        File installed = temporary.newFolder("installed-uninstall");
        File metadata = temporary.newFolder("metadata-uninstall");
        PluginRecord record = recordWithCapability(PluginRecord.State.ENABLED);
        LocalPluginRepository repository = new LocalPluginRepository(metadata);
        repository.put(record);
        LocalPluginPermissionStore permissions = new LocalPluginPermissionStore(metadata);
        new PluginPermissionManager(repository, permissions)
                .recordExplicitDecision(record.id, "storage.private", true);
        byte[] bytes = "verified-private-package".getBytes(StandardCharsets.UTF_8);
        String digest = sha256(bytes);
        File packageFile = new File(installed,
                record.id + "-" + record.version + "-" + digest + ".zip");
        java.nio.file.Files.write(packageFile.toPath(), bytes);
        java.util.List<String> events = new java.util.ArrayList<>();
        PluginRuntimeLifecycleController.RuntimeStopper stopper =
                new PluginRuntimeLifecycleController.RuntimeStopper() {
            @Override public void beginTransition(String id) { events.add("begin"); }
            @Override public void stop(String id, String reason) { events.add("stop:" + reason); }
            @Override public void endTransition(String id) { events.add("end"); }
        };

        assertTrue(new PluginPackageUninstallCoordinator(installed, new File(metadata, "updates"),
                new LocalPluginInstallConsentStore(metadata), repository, permissions, stopper).uninstall(record.id));
        assertFalse(packageFile.exists());
        assertNull(repository.get(record.id));
        assertNull(permissions.get(record.id, "storage.private"));
        assertEquals(java.util.Arrays.asList("begin", "stop:uninstall", "end"), events);
    }

    @Test public void tamperedInstalledPackageLeavesDisabledRecordAndGrantsForRetry() throws Exception {
        File installed = temporary.newFolder("installed-tampered");
        File metadata = temporary.newFolder("metadata-tampered");
        PluginRecord record = recordWithCapability(PluginRecord.State.ENABLED);
        LocalPluginRepository repository = new LocalPluginRepository(metadata);
        repository.put(record);
        LocalPluginPermissionStore permissions = new LocalPluginPermissionStore(metadata);
        new PluginPermissionManager(repository, permissions)
                .recordExplicitDecision(record.id, "storage.private", true);
        byte[] original = "original-package".getBytes(StandardCharsets.UTF_8);
        String digest = sha256(original);
        File packageFile = new File(installed,
                record.id + "-" + record.version + "-" + digest + ".zip");
        java.nio.file.Files.write(packageFile.toPath(),
                "tampered-package".getBytes(StandardCharsets.UTF_8));
        java.util.List<String> events = new java.util.ArrayList<>();
        PluginRuntimeLifecycleController.RuntimeStopper stopper =
                new PluginRuntimeLifecycleController.RuntimeStopper() {
            @Override public void beginTransition(String id) { events.add("begin"); }
            @Override public void stop(String id, String reason) { events.add("stop:" + reason); }
            @Override public void endTransition(String id) { events.add("end"); }
        };

        try {
            new PluginPackageUninstallCoordinator(installed, new File(metadata, "updates"),
                    new LocalPluginInstallConsentStore(metadata), repository, permissions, stopper).uninstall(record.id);
            fail("Tampered installed bytes must not be deleted");
        } catch (java.io.IOException expected) {
            assertTrue(expected.getMessage().contains("digest"));
        }
        assertEquals(PluginRecord.State.INSTALLED_DISABLED, repository.get(record.id).state);
        assertNotNull(permissions.get(record.id, "storage.private"));
        assertTrue(packageFile.exists());
        assertEquals(java.util.Arrays.asList("begin", "stop:uninstall", "end"), events);
    }

    @Test public void uninstallRemovesMetadataWhenNoInstalledPackageExists() throws Exception {
        File installed = temporary.newFolder("installed-empty");
        File metadata = temporary.newFolder("metadata-empty");
        PluginRecord record = record();
        LocalPluginRepository repository = new LocalPluginRepository(metadata);
        repository.put(record);
        LocalPluginPermissionStore permissions = new LocalPluginPermissionStore(metadata);
        java.util.List<String> events = new java.util.ArrayList<>();
        PluginRuntimeLifecycleController.RuntimeStopper stopper =
                new PluginRuntimeLifecycleController.RuntimeStopper() {
            @Override public void beginTransition(String id) { events.add("begin"); }
            @Override public void stop(String id, String reason) { events.add("stop:" + reason); }
            @Override public void endTransition(String id) { events.add("end"); }
        };

        assertTrue(new PluginPackageUninstallCoordinator(installed, new File(metadata, "updates"),
                new LocalPluginInstallConsentStore(metadata), repository, permissions, stopper).uninstall(record.id));
        assertNull(repository.get(record.id));
        assertEquals(java.util.Arrays.asList("begin", "stop:uninstall", "end"), events);
    }

    @Test public void uninstallRemovesCurrentAndAllRetainedVerifiedVersions() throws Exception {
        File installed = temporary.newFolder("installed-history");
        File metadata = temporary.newFolder("metadata-history");
        PluginRecord record = recordWithCapability(PluginRecord.State.INSTALLED_DISABLED);
        LocalPluginRepository repository = new LocalPluginRepository(metadata);
        repository.put(record);
        LocalPluginPermissionStore permissions = new LocalPluginPermissionStore(metadata);
        byte[] oldBytes = "retained-old-package".getBytes(StandardCharsets.UTF_8);
        byte[] currentBytes = "current-package".getBytes(StandardCharsets.UTF_8);
        File oldFile = new File(installed, record.id + "-0.9.0-" + sha256(oldBytes) + ".zip");
        File currentFile = new File(installed, record.id + "-" + record.version + "-" + sha256(currentBytes) + ".zip");
        java.nio.file.Files.write(oldFile.toPath(), oldBytes);
        java.nio.file.Files.write(currentFile.toPath(), currentBytes);
        PluginRuntimeLifecycleController.RuntimeStopper stopper =
                new PluginRuntimeLifecycleController.RuntimeStopper() {
            @Override public void beginTransition(String id) { }
            @Override public void stop(String id, String reason) { }
            @Override public void endTransition(String id) { }
        };

        assertTrue(new PluginPackageUninstallCoordinator(installed, new File(metadata, "updates"),
                new LocalPluginInstallConsentStore(metadata), repository, permissions, stopper).uninstall(record.id));
        assertFalse(oldFile.exists());
        assertFalse(currentFile.exists());
        assertNull(repository.get(record.id));
    }

    @Test public void tamperedHistoricalVersionBlocksAllPackageDeletion() throws Exception {
        File installed = temporary.newFolder("installed-history-tampered");
        File metadata = temporary.newFolder("metadata-history-tampered");
        PluginRecord record = recordWithCapability(PluginRecord.State.INSTALLED_DISABLED);
        LocalPluginRepository repository = new LocalPluginRepository(metadata);
        repository.put(record);
        LocalPluginPermissionStore permissions = new LocalPluginPermissionStore(metadata);
        byte[] currentBytes = "current-package".getBytes(StandardCharsets.UTF_8);
        byte[] historicalBytes = "historical-package".getBytes(StandardCharsets.UTF_8);
        File currentFile = new File(installed, record.id + "-" + record.version + "-" + sha256(currentBytes) + ".zip");
        File historicalFile = new File(installed, record.id + "-0.9.0-" + sha256(historicalBytes) + ".zip");
        java.nio.file.Files.write(currentFile.toPath(), currentBytes);
        java.nio.file.Files.write(historicalFile.toPath(), "tampered".getBytes(StandardCharsets.UTF_8));
        PluginRuntimeLifecycleController.RuntimeStopper stopper =
                new PluginRuntimeLifecycleController.RuntimeStopper() {
            @Override public void beginTransition(String id) { }
            @Override public void stop(String id, String reason) { }
            @Override public void endTransition(String id) { }
        };

        try {
            new PluginPackageUninstallCoordinator(installed, new File(metadata, "updates"),
                    new LocalPluginInstallConsentStore(metadata), repository, permissions, stopper).uninstall(record.id);
            fail("Tampered historical bytes must block uninstall cleanup");
        } catch (java.io.IOException expected) {
            assertTrue(expected.getMessage().contains("digest"));
        }
        assertTrue("Current package must remain when any historical version fails verification", currentFile.exists());
        assertTrue("Tampered historical package must be preserved for investigation/retry", historicalFile.exists());
        assertEquals(PluginRecord.State.INSTALLED_DISABLED, repository.get(record.id).state);
    }

    @Rule public TemporaryFolder temporary = new TemporaryFolder();

    private String hash(byte[] bytes) throws Exception {
        StringBuilder value = new StringBuilder();
        for (byte b : MessageDigest.getInstance("SHA-256").digest(bytes))
            value.append(String.format(java.util.Locale.ROOT, "%02x", b & 255));
        return value.toString();
    }

    private static PluginRecord record() {
        return new PluginRecord("com.example.plugin", "org.example.plugin", "Example Plugin",
                "1.0.0", "test package", "1.0.0", Collections.emptyList(),
                PluginRecord.State.AVAILABLE);
    }

    private Object[] stagedPackage(File root, byte[] bytes) throws Exception {
        File source = new File(root, "source.zip");
        try (FileOutputStream out = new FileOutputStream(source)) { out.write(bytes); }
        PluginRecord record = record();
        PluginPackageDescriptor descriptor = new PluginPackageDescriptor(record.id,
                record.packageName, record.version, hash(bytes), bytes.length);
        PluginPackageStagingStore staging = new PluginPackageStagingStore(new File(root, "staged"));
        return new Object[] { staging, staging.stage(source, descriptor), descriptor, record };
    }

    @Test public void installsVerifiedBytesIntoPrivateDisabledStoreAndIsIdempotent() throws Exception {
        File root = temporary.newFolder("install-store");
        byte[] bytes = "verified-plugin-package".getBytes(StandardCharsets.UTF_8);
        Object[] values = stagedPackage(root, bytes);
        PluginPackageStagingStore.StagedPackage staged = (PluginPackageStagingStore.StagedPackage) values[1];
        PluginPackageDescriptor descriptor = (PluginPackageDescriptor) values[2];
        PluginRecord record = (PluginRecord) values[3];
        PluginPackageInstallStore store = new PluginPackageInstallStore(new File(root, "installed"));

        File installed = store.installDisabled(staged, descriptor, record);

        assertTrue(installed.isFile());
        assertTrue(store.verifyInstalled(record, descriptor));
        assertEquals(bytes.length, installed.length());
        assertEquals(installed, store.installDisabled(staged, descriptor, record));
        assertTrue(store.verifyInstalled(record, descriptor));
    }

    @Test public void rejectsChangedStagedBytesAndDoesNotPublishInstalledPackage() throws Exception {
        File root = temporary.newFolder("tampered-stage");
        Object[] values = stagedPackage(root, "original".getBytes(StandardCharsets.UTF_8));
        PluginPackageStagingStore.StagedPackage staged = (PluginPackageStagingStore.StagedPackage) values[1];
        PluginPackageDescriptor descriptor = (PluginPackageDescriptor) values[2];
        PluginRecord record = (PluginRecord) values[3];
        java.nio.file.Files.write(staged.fileForHostInstaller().toPath(),
                "tamper!".getBytes(StandardCharsets.UTF_8));
        PluginPackageInstallStore store = new PluginPackageInstallStore(new File(root, "installed"));

        try {
            store.installDisabled(staged, descriptor, record);
            fail("Changed staged bytes must be rejected");
        } catch (java.io.IOException expected) {
            assertTrue(expected.getMessage().contains("Staged package"));
        }
        assertFalse(new File(root, "installed").exists()
                && new File(root, "installed").list().length > 0);
    }

    @Test public void rejectsInstalledPackageTamperingDuringVerification() throws Exception {
        File root = temporary.newFolder("tampered-installed");
        Object[] values = stagedPackage(root, "trusted".getBytes(StandardCharsets.UTF_8));
        PluginPackageStagingStore.StagedPackage staged = (PluginPackageStagingStore.StagedPackage) values[1];
        PluginPackageDescriptor descriptor = (PluginPackageDescriptor) values[2];
        PluginRecord record = (PluginRecord) values[3];
        PluginPackageInstallStore store = new PluginPackageInstallStore(new File(root, "installed"));
        File installed = store.installDisabled(staged, descriptor, record);
        java.nio.file.Files.write(installed.toPath(), "tamper!".getBytes(StandardCharsets.UTF_8));

        try {
            store.verifyInstalled(record, descriptor);
            fail("Installed package tampering must be detected");
        } catch (java.io.IOException expected) {
            assertTrue(expected.getMessage().contains("digest"));
        }
    }

    @Test public void coordinatorRequiresSeparateExplicitHostConfirmation() throws Exception {
        File root = temporary.newFolder("explicit-host-decision");
        PluginRepository repository = new PluginRepository() {
            @Override public void put(PluginRecord record) { }
            @Override public PluginRecord get(String id) { return null; }
            @Override public java.util.List<PluginRecord> list() { return java.util.Collections.emptyList(); }
            @Override public boolean remove(String id) { return false; }
        };
        PluginPackageInstallCoordinator coordinator = new PluginPackageInstallCoordinator(
                new File(root, "installed"), new File(root, "transactions"), repository);
        try {
            coordinator.installDisabled(null, null, null, null, null, null, null,
                    null, null, false);
            fail("Package consent alone must not authorize host installation");
        } catch (java.io.IOException expected) {
            assertTrue(expected.getMessage().contains("explicit host installation confirmation"));
        }
        assertFalse(new File(root, "installed").exists());
    }
    @Test public void uninstallClearsCompletedUpdateHistoryAndAllPackageConsents() throws Exception {
        File installed = temporary.newFolder("installed-clear-history");
        File metadata = temporary.newFolder("metadata-clear-history");
        PluginRecord current = new PluginRecord("com.example.plugin", "org.example.plugin",
                "Example Plugin", "1.1.0", "test package", "1.0.0",
                Collections.singletonList("storage.private"), PluginRecord.State.INSTALLED_DISABLED);
        PluginRecord previous = new PluginRecord("com.example.plugin", "org.example.plugin",
                "Example Plugin", "1.0.0", "test package", "1.0.0",
                Collections.singletonList("storage.private"), PluginRecord.State.INSTALLED_DISABLED);
        LocalPluginRepository repository = new LocalPluginRepository(metadata);
        repository.put(current);
        LocalPluginPermissionStore permissions = new LocalPluginPermissionStore(metadata);
        permissions.put(new PluginPermissionStore.Decision(current.id, "storage.private", true, 1234L));
        LocalPluginInstallConsentStore consents = new LocalPluginInstallConsentStore(metadata);
        String publisher = "org.example.publisher";
        String oldDigest = sha256("old".getBytes(StandardCharsets.UTF_8));
        String newDigest = sha256("new".getBytes(StandardCharsets.UTF_8));
        consents.recordExplicitConsent(current.id, publisher, previous.version, oldDigest, 1234L);
        consents.recordExplicitConsent(current.id, publisher, current.version, newDigest, 1235L);

        File updateDirectory = new File(metadata, "updates");
        PluginPackageUpdateJournal journal = new PluginPackageUpdateJournal(updateDirectory);
        PluginPackageUpdateJournal.Transaction tx = journal.begin(previous,
                new PluginPackageDescriptor(previous.id, previous.packageName, previous.version,
                        oldDigest, 3L),
                current, new PluginPackageDescriptor(current.id, current.packageName, current.version,
                        newDigest, 3L),
                "00000000-0000-0000-0000-000000000099");
        journal.advance(tx.id, PluginPackageUpdateJournal.State.PREPARED,
                PluginPackageUpdateJournal.State.CANDIDATE_STORED);
        journal.advance(tx.id, PluginPackageUpdateJournal.State.CANDIDATE_STORED,
                PluginPackageUpdateJournal.State.PERMISSIONS_CLEARED);
        journal.advance(tx.id, PluginPackageUpdateJournal.State.PERMISSIONS_CLEARED,
                PluginPackageUpdateJournal.State.METADATA_SWITCHED);
        journal.advance(tx.id, PluginPackageUpdateJournal.State.METADATA_SWITCHED,
                PluginPackageUpdateJournal.State.COMPLETED);

        PluginRuntimeLifecycleController.RuntimeStopper stopper =
                new PluginRuntimeLifecycleController.RuntimeStopper() {
            @Override public void beginTransition(String id) { }
            @Override public void stop(String id, String reason) { }
            @Override public void endTransition(String id) { }
        };
        assertTrue(new PluginPackageUninstallCoordinator(installed, updateDirectory, consents,
                repository, permissions, stopper).uninstall(current.id));

        assertTrue(journal.list().isEmpty());
        assertFalse(consents.hasConsent(current.id, publisher, previous.version, oldDigest));
        assertFalse(consents.hasConsent(current.id, publisher, current.version, newDigest));
        assertNull(permissions.get(current.id, "storage.private"));
        assertNull(repository.get(current.id));
    }

    @Test public void unfinishedUpdateBlocksUninstallBeforePackageOrConsentDeletion() throws Exception {
        File installed = temporary.newFolder("installed-pending-history");
        File metadata = temporary.newFolder("metadata-pending-history");
        PluginRecord current = new PluginRecord("com.example.plugin", "org.example.plugin",
                "Example Plugin", "1.1.0", "test package", "1.0.0",
                Collections.singletonList("storage.private"), PluginRecord.State.INSTALLED_DISABLED);
        PluginRecord previous = new PluginRecord("com.example.plugin", "org.example.plugin",
                "Example Plugin", "1.0.0", "test package", "1.0.0",
                Collections.singletonList("storage.private"), PluginRecord.State.INSTALLED_DISABLED);
        LocalPluginRepository repository = new LocalPluginRepository(metadata);
        repository.put(current);
        LocalPluginPermissionStore permissions = new LocalPluginPermissionStore(metadata);
        LocalPluginInstallConsentStore consents = new LocalPluginInstallConsentStore(metadata);
        String publisher = "org.example.publisher";
        byte[] bytes = "current package".getBytes(StandardCharsets.UTF_8);
        String digest = sha256(bytes);
        consents.recordExplicitConsent(current.id, publisher, current.version, digest, 1234L);
        File packageFile = new File(installed, current.id + "-" + current.version + "-" + digest + ".zip");
        java.nio.file.Files.write(packageFile.toPath(), bytes);

        File updateDirectory = new File(metadata, "updates");
        PluginPackageUpdateJournal journal = new PluginPackageUpdateJournal(updateDirectory);
        journal.begin(previous,
                new PluginPackageDescriptor(previous.id, previous.packageName, previous.version,
                        sha256("old".getBytes(StandardCharsets.UTF_8)), 3L),
                current, new PluginPackageDescriptor(current.id, current.packageName, current.version,
                        digest, bytes.length),
                "00000000-0000-0000-0000-000000000100");
        PluginRuntimeLifecycleController.RuntimeStopper stopper =
                new PluginRuntimeLifecycleController.RuntimeStopper() {
            @Override public void beginTransition(String id) { }
            @Override public void stop(String id, String reason) { }
            @Override public void endTransition(String id) { }
        };

        try {
            new PluginPackageUninstallCoordinator(installed, updateDirectory, consents,
                    repository, permissions, stopper).uninstall(current.id);
            fail("Unfinished update must block uninstall");
        } catch (java.io.IOException expected) {
            assertTrue(expected.getMessage().contains("unfinished update"));
        }
        assertTrue(packageFile.exists());
        assertTrue(consents.hasConsent(current.id, publisher, current.version, digest));
        assertEquals(PluginRecord.State.INSTALLED_DISABLED, repository.get(current.id).state);
        assertEquals(1, journal.list().size());
    }

    @Test public void completedInstallRecoveryReclaimsOnlyMatchingStagedCopy() throws Exception {
        File root = temporary.newFolder("completed-install-staging-recovery");
        Object[] values = stagedPackage(root, "completed-install-package".getBytes(StandardCharsets.UTF_8));
        PluginPackageStagingStore staging = (PluginPackageStagingStore) values[0];
        PluginPackageStagingStore.StagedPackage staged = (PluginPackageStagingStore.StagedPackage) values[1];
        PluginPackageDescriptor descriptor = (PluginPackageDescriptor) values[2];
        PluginRecord available = (PluginRecord) values[3];
        File metadata = new File(root, "metadata");
        LocalPluginRepository repository = new LocalPluginRepository(metadata);
        repository.put(available);
        PluginInstallReviewCoordinator reviews = new PluginInstallReviewCoordinator(
                new File(root, "transactions"));
        PluginInstallTransactionJournal.Transaction review = reviews.beginReview(staged, descriptor,
                available, "org.example.publisher", "1.0.0", "1.0.0-draft",
                java.util.Collections.emptyMap());
        LocalPluginInstallConsentStore consents = new LocalPluginInstallConsentStore(metadata);
        consents.recordExplicitConsent(available.id, "org.example.publisher", available.version,
                staged.sha256, 1234L);
        reviews.recordExplicitConsent(review.id, staged, consents);
        new PluginPackageInstallStore(new File(root, "installed"))
                .installDisabled(staged, descriptor, available);
        repository.put(available.withState(PluginRecord.State.INSTALLED_DISABLED));
        reviews.markInstalledDisabled(review.id, staged);

        PluginPackageInstallCoordinator coordinator = new PluginPackageInstallCoordinator(
                new File(root, "installed"), new File(root, "transactions"), repository);
        int recovered = coordinator.reconcileCompletedInstallations(staging);

        assertEquals("The completed transaction's staged duplicate should be reclaimed", 1, recovered);
        assertFalse(staging.hasStagingArtifacts(staged.stagingId));
        assertTrue(new PluginPackageInstallStore(new File(root, "installed"))
                .verifyInstalled(available.withState(PluginRecord.State.INSTALLED_DISABLED), descriptor));
        assertEquals(PluginInstallTransactionJournal.State.INSTALLED_DISABLED,
                new PluginInstallTransactionJournal(new File(root, "transactions")).get(review.id).state);
    }

}
