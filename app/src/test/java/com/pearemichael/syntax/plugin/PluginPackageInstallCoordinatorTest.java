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
import java.util.List;

public final class PluginPackageInstallCoordinatorTest {
    @Rule public TemporaryFolder temporary = new TemporaryFolder();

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

    private static String sha256(byte[] bytes) throws Exception {
        StringBuilder value = new StringBuilder(64);
        for (byte b : MessageDigest.getInstance("SHA-256").digest(bytes)) {
            value.append(String.format(java.util.Locale.ROOT, "%02x", b & 255));
        }
        return value.toString();
    }
}
