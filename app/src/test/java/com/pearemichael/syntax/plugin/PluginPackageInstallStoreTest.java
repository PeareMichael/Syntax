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
    @Rule public TemporaryFolder temporary = new TemporaryFolder();

    private String hash(byte[] bytes) throws Exception {
        StringBuilder value = new StringBuilder();
        for (byte b : MessageDigest.getInstance("SHA-256").digest(bytes))
            value.append(String.format(java.util.Locale.ROOT, "%02x", b & 255));
        return value.toString();
    }

    private static PluginRecord record() {
        return new PluginRecord("example.plugin", "org.example.plugin", "Example Plugin",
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
                "tampered".getBytes(StandardCharsets.UTF_8));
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
        java.nio.file.Files.write(installed.toPath(), "tampered".getBytes(StandardCharsets.UTF_8));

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
}
