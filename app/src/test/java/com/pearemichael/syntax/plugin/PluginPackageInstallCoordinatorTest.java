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
import java.util.Collections;
import java.util.List;

public final class PluginPackageInstallCoordinatorTest {
    @Rule public TemporaryFolder temporary = new TemporaryFolder();


    @Test public void freshInstallClearsStaleCapabilityGrantsBeforeAdmittingPackage()
            throws Exception {
        File root = temporary.newFolder("fresh-install-clears-grants");
        File installedDirectory = new File(root, "installed");
        File transactionDirectory = new File(root, "transactions");
        PluginRecord available = new PluginRecord("com.example.plugin", "org.example.plugin",
                "Example Plugin", "1.0.0", "description", "1.0.0",
                Collections.singletonList("storage.private"), PluginRecord.State.AVAILABLE);
        KeyPair keyPair = KeyPairGenerator.getInstance("Ed25519").generateKeyPair();
        LocalPluginPublisherTrustStore trust = new LocalPluginPublisherTrustStore(root);
        trust.recordExplicitEnrollment(PluginPackageUpdateCoordinatorTest.TEST_PUBLISHER,
                PluginPackageUpdateCoordinatorTest.TEST_KEY_ID, keyPair.getPublic().getEncoded(), true);
        File archive = PluginPackageUpdateCoordinatorTest.signedPackage(root, available,
                keyPair, "export default 1; // first install");
        PluginPackageDescriptor descriptor =
                PluginPackageUpdateCoordinatorTest.descriptor(archive, available);
        PluginPackageStagingStore staging = new PluginPackageStagingStore(new File(root, "staged"));
        PluginPackageStagingStore.StagedPackage staged = staging.stage(archive, descriptor);
        PluginInstallReviewCoordinator reviews = new PluginInstallReviewCoordinator(transactionDirectory);
        PluginInstallTransactionJournal.Transaction review = reviews.beginReview(staged, descriptor,
                available, PluginPackageUpdateCoordinatorTest.TEST_PUBLISHER, "1.0.0",
                "1.0.0-draft", Collections.singletonMap("storage.private", 1));
        LocalPluginInstallConsentStore consent = new LocalPluginInstallConsentStore(root);
        consent.recordExplicitConsent(available.id,
                PluginPackageUpdateCoordinatorTest.TEST_PUBLISHER, available.version,
                descriptor.sha256, 7000L);
        reviews.recordExplicitConsent(review.id, staged, consent);

        LocalPluginPermissionStore permissions = new LocalPluginPermissionStore(root);
        permissions.put(new PluginPermissionStore.Decision(available.id,
                "storage.private", true, 6000L));
        PluginRepository repository = new PluginRepository() {
            private PluginRecord current = available;
            @Override public void put(PluginRecord record) { current = record; }
            @Override public PluginRecord get(String id) {
                return available.id.equals(id) ? current : null;
            }
            @Override public List<PluginRecord> list() { return Collections.singletonList(current); }
            @Override public boolean remove(String id) { return false; }
        };

        PluginPackageInstallCoordinator coordinator = new PluginPackageInstallCoordinator(
                installedDirectory, transactionDirectory, repository);
        coordinator.installDisabled(staged, staging, descriptor, available, consent, trust,
                Collections.singletonMap("storage.private", 1), "1.0.0", "1.0.0-draft", true);

        assertEquals(PluginRecord.State.INSTALLED_DISABLED, repository.get(available.id).state);
        assertNull("A fresh install must not inherit a stale pre-install capability grant",
                permissions.get(available.id, "storage.private"));
        assertTrue("The admitted signed package is stored in private installed storage",
                new PluginPackageInstallStore(installedDirectory).verifyInstalled(
                        repository.get(available.id), descriptor));
        assertFalse("The staged copy is cleaned after durable installation",
                staging.hasStagingArtifacts(staged.stagingId));
    }

    @Test public void completedInstallRecoveryDoesNotDowngradeAnEnabledPlugin() throws Exception {
        File root = temporary.newFolder("enabled-recovery");
        File installedDirectory = new File(root, "installed");
        File transactionDirectory = new File(root, "transactions");
        File stagingDirectory = new File(root, "staged");
        File source = new File(root, "candidate.zip");
        byte[] bytes = "previously-verified-package".getBytes(StandardCharsets.UTF_8);
        try (FileOutputStream output = new FileOutputStream(source)) {
            output.write(bytes);
        }

        String digest = sha256(bytes);
        PluginRecord enabled = new PluginRecord("com.example.plugin", "org.example.plugin",
                "Example Plugin", "1.0.0", "", "1.0.0", Collections.emptyList(),
                PluginRecord.State.ENABLED);
        PluginPackageDescriptor descriptor = new PluginPackageDescriptor(enabled.id,
                enabled.packageName, enabled.version, digest, bytes.length);
        PluginPackageStagingStore staging = new PluginPackageStagingStore(stagingDirectory);
        PluginPackageStagingStore.StagedPackage staged = staging.stage(source, descriptor);
        new PluginPackageInstallStore(installedDirectory).installDisabled(staged, descriptor, enabled);

        LocalPluginInstallConsentStore consents = new LocalPluginInstallConsentStore(root);
        consents.recordExplicitConsent(enabled.id, "com.example.publisher",
                enabled.version, digest, 1234L);
        PluginInstallTransactionJournal journal = new PluginInstallTransactionJournal(transactionDirectory);
        PluginInstallTransactionJournal.Binding binding = new PluginInstallTransactionJournal.Binding(
                staged.stagingId, digest, bytes.length, enabled.id, "com.example.publisher",
                enabled.version, "1.0.0", "1.0.0-draft", Collections.emptyList());
        PluginInstallTransactionJournal.Transaction transaction = journal.create(binding);
        journal.markPreflighted(transaction.id);
        journal.recordConsent(transaction.id, consents);
        journal.requestAdmissionReview(transaction.id);
        journal.markInstalledDisabled(transaction.id);

        PluginRepository repository = new PluginRepository() {
            private PluginRecord current = enabled;
            @Override public void put(PluginRecord record) { current = record; }
            @Override public PluginRecord get(String id) { return enabled.id.equals(id) ? current : null; }
            @Override public List<PluginRecord> list() { return Collections.singletonList(current); }
            @Override public boolean remove(String id) { return false; }
        };

        PluginPackageInstallCoordinator coordinator = new PluginPackageInstallCoordinator(
                installedDirectory, transactionDirectory, repository);
        int recovered = coordinator.reconcileCompletedInstallations(staging);

        assertEquals(0, recovered);
        assertEquals("A completed install journal must not overwrite a later user-enabled state",
                PluginRecord.State.ENABLED, repository.get(enabled.id).state);
        assertEquals(PluginInstallTransactionJournal.State.INSTALLED_DISABLED,
                journal.get(transaction.id).state);
    }


    @Test public void initialInstallCoordinatorCannotReplaceAnInstalledVersion() throws Exception {
        File root = temporary.newFolder("no-implicit-update");
        File installedDirectory = new File(root, "installed");
        File transactionDirectory = new File(root, "transactions");
        File stagingDirectory = new File(root, "staged");
        PluginPackageInstallStore packageStore = new PluginPackageInstallStore(installedDirectory);

        byte[] oldBytes = "old-verified-package".getBytes(StandardCharsets.UTF_8);
        File oldSource = new File(root, "old.zip");
        try (FileOutputStream output = new FileOutputStream(oldSource)) { output.write(oldBytes); }
        PluginRecord installed = new PluginRecord("com.example.plugin", "org.example.plugin",
                "Example Plugin", "1.0.0", "", "1.0.0", Collections.emptyList(),
                PluginRecord.State.INSTALLED_DISABLED);
        PluginPackageDescriptor oldDescriptor = new PluginPackageDescriptor(installed.id,
                installed.packageName, installed.version, sha256(oldBytes), oldBytes.length);
        PluginPackageStagingStore oldStagingStore =
                new PluginPackageStagingStore(new File(root, "old-staged"));
        PluginPackageStagingStore.StagedPackage oldStaged =
                oldStagingStore.stage(oldSource, oldDescriptor);
        File oldInstalled = packageStore.installDisabled(oldStaged, oldDescriptor, installed);

        byte[] candidateBytes = "new-candidate-package".getBytes(StandardCharsets.UTF_8);
        File candidateSource = new File(root, "candidate.zip");
        try (FileOutputStream output = new FileOutputStream(candidateSource)) {
            output.write(candidateBytes);
        }
        PluginRecord candidate = new PluginRecord(installed.id, installed.packageName,
                "Example Plugin Updated", "1.1.0", "", "1.0.0", Collections.emptyList(),
                PluginRecord.State.INSTALLED_DISABLED);
        PluginPackageDescriptor candidateDescriptor = new PluginPackageDescriptor(candidate.id,
                candidate.packageName, candidate.version, sha256(candidateBytes), candidateBytes.length);
        PluginPackageStagingStore candidateStagingStore =
                new PluginPackageStagingStore(stagingDirectory);
        PluginPackageStagingStore.StagedPackage candidateStaged =
                candidateStagingStore.stage(candidateSource, candidateDescriptor);

        PluginRepository repository = new PluginRepository() {
            @Override public void put(PluginRecord record) { }
            @Override public PluginRecord get(String id) {
                return installed.id.equals(id) ? installed : null;
            }
            @Override public List<PluginRecord> list() { return Collections.singletonList(installed); }
            @Override public boolean remove(String id) { return false; }
        };
        PluginPackageInstallCoordinator coordinator = new PluginPackageInstallCoordinator(
                installedDirectory, transactionDirectory, repository);

        try {
            coordinator.installDisabled(candidateStaged, candidateStagingStore, candidateDescriptor,
                    candidate, new LocalPluginInstallConsentStore(root),
                    new LocalPluginPublisherTrustStore(root), Collections.emptyMap(),
                    "1.0.0", "1.0.0-draft", true);
            fail("The initial-install path must not act as a package update path");
        } catch (java.io.IOException expected) {
            assertTrue(expected.getMessage().contains("metadata no longer matches"));
        }

        assertTrue("The previously installed package must remain intact",
                packageStore.verifyInstalled(installed, oldDescriptor));
        assertTrue(oldInstalled.isFile());
        assertFalse("The candidate must not be promoted by the initial-install coordinator",
                packageStore.verifyInstalled(candidate, candidateDescriptor));
        assertTrue("Rejected candidate remains staged for explicit review cleanup",
                candidateStaged.isIntact());
    }


    @Test public void initialInstallCannotReplaceSameVersionWithDifferentBytes() throws Exception {
        File root = temporary.newFolder("same-version-replacement");
        File installedDirectory = new File(root, "installed");
        File stagingDirectory = new File(root, "staged");
        PluginPackageInstallStore packageStore = new PluginPackageInstallStore(installedDirectory);

        byte[] oldBytes = "original-installed-package".getBytes(StandardCharsets.UTF_8);
        File oldSource = new File(root, "old.zip");
        try (FileOutputStream output = new FileOutputStream(oldSource)) { output.write(oldBytes); }
        PluginRecord installed = new PluginRecord("com.example.plugin", "org.example.plugin",
                "Example Plugin", "1.0.0", "", "1.0.0", Collections.emptyList(),
                PluginRecord.State.INSTALLED_DISABLED);
        PluginPackageDescriptor oldDescriptor = new PluginPackageDescriptor(installed.id,
                installed.packageName, installed.version, sha256(oldBytes), oldBytes.length);
        PluginPackageStagingStore oldStaging = new PluginPackageStagingStore(new File(root, "old-stage"));
        PluginPackageStagingStore.StagedPackage oldPackage = oldStaging.stage(oldSource, oldDescriptor);
        File oldInstalled = packageStore.installDisabled(oldPackage, oldDescriptor, installed);

        byte[] replacementBytes = "different-bytes-same-version".getBytes(StandardCharsets.UTF_8);
        File replacementSource = new File(root, "replacement.zip");
        try (FileOutputStream output = new FileOutputStream(replacementSource)) {
            output.write(replacementBytes);
        }
        PluginPackageDescriptor replacementDescriptor = new PluginPackageDescriptor(installed.id,
                installed.packageName, installed.version, sha256(replacementBytes), replacementBytes.length);
        PluginPackageStagingStore staging = new PluginPackageStagingStore(stagingDirectory);
        PluginPackageStagingStore.StagedPackage replacement = staging.stage(replacementSource, replacementDescriptor);
        PluginRepository repository = new PluginRepository() {
            @Override public void put(PluginRecord record) { }
            @Override public PluginRecord get(String id) { return installed.id.equals(id) ? installed : null; }
            @Override public List<PluginRecord> list() { return Collections.singletonList(installed); }
            @Override public boolean remove(String id) { return false; }
        };
        PluginPackageInstallCoordinator coordinator = new PluginPackageInstallCoordinator(
                installedDirectory, new File(root, "transactions"), repository);

        try {
            coordinator.installDisabled(replacement, staging, replacementDescriptor, installed,
                    new LocalPluginInstallConsentStore(root), new LocalPluginPublisherTrustStore(root),
                    Collections.emptyMap(), "1.0.0", "1.0.0-draft", true);
            fail("Same-version replacement must use the dedicated update path");
        } catch (java.io.IOException expected) {
            assertTrue(expected.getMessage().contains("dedicated update path"));
        }

        assertTrue(oldInstalled.isFile());
        assertTrue(packageStore.verifyInstalled(installed, oldDescriptor));
        assertFalse(packageStore.verifyInstalled(installed, replacementDescriptor));
        assertEquals("Rejected replacement remains staged for review cleanup", true, replacement.isIntact());
        assertEquals("No second package file may be created", 1, installedDirectory.listFiles().length);
    }

    @Test public void initialInstallCannotResetAnEnabledPluginToDisabled() throws Exception {
        File root = temporary.newFolder("enabled-not-reset");
        File installedDirectory = new File(root, "installed");
        File source = new File(root, "candidate.zip");
        byte[] bytes = "already-installed-enabled-package".getBytes(StandardCharsets.UTF_8);
        try (FileOutputStream output = new FileOutputStream(source)) { output.write(bytes); }
        PluginRecord enabled = new PluginRecord("com.example.plugin", "org.example.plugin",
                "Example Plugin", "1.0.0", "", "1.0.0", Collections.emptyList(),
                PluginRecord.State.ENABLED);
        PluginPackageDescriptor descriptor = new PluginPackageDescriptor(enabled.id,
                enabled.packageName, enabled.version, sha256(bytes), bytes.length);
        PluginPackageStagingStore staging = new PluginPackageStagingStore(new File(root, "staged"));
        PluginPackageStagingStore.StagedPackage staged = staging.stage(source, descriptor);
        PluginPackageInstallStore packageStore = new PluginPackageInstallStore(installedDirectory);
        File installedFile = packageStore.installDisabled(staged, descriptor, enabled);
        PluginRepository repository = new PluginRepository() {
            @Override public void put(PluginRecord record) { fail("Enabled metadata must not be rewritten"); }
            @Override public PluginRecord get(String id) { return enabled.id.equals(id) ? enabled : null; }
            @Override public List<PluginRecord> list() { return Collections.singletonList(enabled); }
            @Override public boolean remove(String id) { return false; }
        };
        PluginPackageInstallCoordinator coordinator = new PluginPackageInstallCoordinator(
                installedDirectory, new File(root, "transactions"), repository);

        PluginRecord reviewedCandidate = new PluginRecord(enabled.id, enabled.packageName,
                enabled.displayName, enabled.version, enabled.description, enabled.compatibility,
                enabled.declaredCapabilities, PluginRecord.State.AVAILABLE);
        try {
            coordinator.installDisabled(staged, staging, descriptor, reviewedCandidate,
                    new LocalPluginInstallConsentStore(root), new LocalPluginPublisherTrustStore(root),
                    Collections.emptyMap(), "1.0.0", "1.0.0-draft", true);
            fail("The initial-install path must not downgrade an enabled plugin");
        } catch (java.io.IOException expected) {
            assertTrue(expected.getMessage().contains("active plugin"));
        }

        assertEquals(PluginRecord.State.ENABLED, repository.get(enabled.id).state);
        assertTrue(installedFile.isFile());
        assertTrue(packageStore.verifyInstalled(enabled, descriptor));
        assertTrue(staged.isIntact());
    }


    private static String sha256(byte[] bytes) throws Exception {
        StringBuilder value = new StringBuilder(64);
        for (byte b : MessageDigest.getInstance("SHA-256").digest(bytes)) {
            value.append(String.format(java.util.Locale.ROOT, "%02x", b & 255));
        }
        return value.toString();
    }
}
