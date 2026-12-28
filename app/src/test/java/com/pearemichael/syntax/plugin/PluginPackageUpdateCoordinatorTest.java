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
            coordinator.rollbackCompletedUpdate(tx.id, false, null, null, null, "1.0.0");
            fail("A completed update must require separate explicit owner confirmation");
        } catch (java.io.IOException expected) {
            assertTrue(expected.getMessage().contains("explicit host rollback confirmation"));
        }
        assertEquals(candidate, repository.get(candidate.id));
        assertEquals(PluginPackageUpdateJournal.State.COMPLETED, journal.get(tx.id).state);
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
                    Collections.emptyMap(), "1.0.0");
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
}
