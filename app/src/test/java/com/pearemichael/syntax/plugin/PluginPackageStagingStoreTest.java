package com.pearemichael.syntax.plugin;

import static org.junit.Assert.*;

import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import java.io.File;
import java.io.IOException;
import java.io.FileOutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.security.MessageDigest;

public class PluginPackageStagingStoreTest {
    @Rule public TemporaryFolder temporary = new TemporaryFolder();

    @Test public void stagesVerifiedCopyAndDeletesOnlyThatCopy() throws Exception {
        byte[] bytes = "verified-package-bytes".getBytes(StandardCharsets.UTF_8);
        File source = temporary.newFile("source.zip");
        try (FileOutputStream out = new FileOutputStream(source)) { out.write(bytes); }
        File privateDirectory = new File(temporary.getRoot(), "private-stage");
        PluginPackageStagingStore store = new PluginPackageStagingStore(privateDirectory);
        PluginPackageDescriptor descriptor = descriptor(bytes);

        PluginPackageStagingStore.StagedPackage staged = store.stage(source, descriptor);

        assertNotNull(staged);
        assertTrue(staged.fileForHostInstaller().isFile());
        assertNotSame(source.getCanonicalFile(), staged.fileForHostInstaller().getCanonicalFile());
        assertArrayEquals(bytes, Files.readAllBytes(staged.fileForHostInstaller().toPath()));
        assertEquals(descriptor.sha256, staged.sha256);
        assertEquals(bytes.length, staged.sizeBytes);
        assertTrue(store.delete(staged));
        assertFalse(staged.fileForHostInstaller().exists());
    }

    @Test public void rejectsDigestMismatchWithoutLeavingStagedBytes() throws Exception {
        byte[] bytes = "tampered-package".getBytes(StandardCharsets.UTF_8);
        File source = temporary.newFile("tampered.zip");
        try (FileOutputStream out = new FileOutputStream(source)) { out.write(bytes); }
        File privateDirectory = new File(temporary.getRoot(), "digest-stage");
        PluginPackageStagingStore store = new PluginPackageStagingStore(privateDirectory);
        PluginPackageDescriptor descriptor = new PluginPackageDescriptor("com.example.plugin",
                "org.example.plugin", "1.0.0", repeat('0', 64), bytes.length);

        try {
            store.stage(source, descriptor);
            fail("Expected digest mismatch");
        } catch (java.io.IOException expected) {
            assertTrue(expected.getMessage().contains("digest"));
        }
        assertNoStagedPayloads(privateDirectory);
    }

    @Test public void rejectsSymbolicLinkSourceWithoutCreatingStagedBytes() throws Exception {
        byte[] bytes = "linked-source".getBytes(StandardCharsets.UTF_8);
        File actual = temporary.newFile("actual.zip");
        try (FileOutputStream out = new FileOutputStream(actual)) { out.write(bytes); }
        File link = new File(temporary.getRoot(), "linked.zip");
        try {
            Files.createSymbolicLink(link.toPath(), actual.toPath());
        } catch (UnsupportedOperationException | java.io.IOException | SecurityException unavailable) {
            org.junit.Assume.assumeNoException("Symbolic links unavailable", unavailable);
        }
        File privateDirectory = new File(temporary.getRoot(), "link-stage");
        PluginPackageStagingStore store = new PluginPackageStagingStore(privateDirectory);
        try {
            store.stage(link, descriptor(bytes));
            fail("Expected symbolic link rejection");
        } catch (java.io.IOException expected) {
            assertTrue(expected.getMessage().contains("regular"));
        }
        assertNoStagedPayloads(privateDirectory);
    }

    @Test public void rejectsSymbolicLinkLockFileWithoutTouchingTarget() throws Exception {
        File privateDirectory = temporary.newFolder("linked-lock-stage");
        File target = temporary.newFile("lock-target");
        byte[] sentinel = "do-not-modify".getBytes(StandardCharsets.UTF_8);
        Files.write(target.toPath(), sentinel);
        File lock = new File(privateDirectory, ".syntax-plugin-staging.lock");
        try {
            Files.createSymbolicLink(lock.toPath(), target.toPath());
        } catch (UnsupportedOperationException | java.io.IOException | SecurityException unavailable) {
            org.junit.Assume.assumeNoException("Symbolic links unavailable in this test environment", unavailable);
        }
        byte[] packageBytes = "lock-link-package".getBytes(StandardCharsets.UTF_8);
        File source = temporary.newFile("lock-source.zip");
        try (FileOutputStream out = new FileOutputStream(source)) { out.write(packageBytes); }

        try {
            new PluginPackageStagingStore(privateDirectory).stage(source, descriptor(packageBytes));
            fail("Expected linked lock rejection");
        } catch (java.io.IOException expected) {
            assertTrue(expected.getMessage().contains("lock") || expected.getMessage().contains("symbolic"));
        }
        assertArrayEquals(sentinel, Files.readAllBytes(target.toPath()));
    }

    @Test public void stagedHandleCannotBeDeletedByAnotherStoreInstance() throws Exception {
        byte[] bytes = "owned-staged-package".getBytes(StandardCharsets.UTF_8);
        File source = temporary.newFile("owned.zip");
        try (FileOutputStream out = new FileOutputStream(source)) { out.write(bytes); }
        File privateDirectory = new File(temporary.getRoot(), "owned-stage");
        PluginPackageStagingStore owner = new PluginPackageStagingStore(privateDirectory);
        PluginPackageStagingStore other = new PluginPackageStagingStore(privateDirectory);
        PluginPackageStagingStore.StagedPackage staged = owner.stage(source, descriptor(bytes));
        try {
            other.delete(staged);
            fail("Expected foreign store handle rejection");
        } catch (java.io.IOException expected) {
            assertTrue(expected.getMessage().contains("another store"));
        }
        assertTrue(staged.fileForHostInstaller().isFile());
        assertTrue(owner.delete(staged));
    }

    @Test public void nextOperationRecoversOnlyAbandonedPartialFiles() throws Exception {
        byte[] bytes = "recovery-package".getBytes(StandardCharsets.UTF_8);
        File source = temporary.newFile("recovery.zip");
        try (FileOutputStream out = new FileOutputStream(source)) { out.write(bytes); }
        File privateDirectory = new File(temporary.getRoot(), "recovery-stage");
        assertTrue(privateDirectory.mkdirs());
        File orphan = new File(privateDirectory, "syntax-package-abandoned.part");
        try (FileOutputStream out = new FileOutputStream(orphan)) { out.write("partial".getBytes(StandardCharsets.UTF_8)); }
        File unrelated = new File(privateDirectory, "keep-me.txt");
        try (FileOutputStream out = new FileOutputStream(unrelated)) { out.write("keep".getBytes(StandardCharsets.UTF_8)); }

        PluginPackageStagingStore store = new PluginPackageStagingStore(privateDirectory);
        PluginPackageStagingStore.StagedPackage staged = store.stage(source, descriptor(bytes));

        assertFalse(orphan.exists());
        assertTrue(unrelated.isFile());
        assertTrue(staged.fileForHostInstaller().isFile());
        assertTrue(store.delete(staged));
    }

    @Test public void readOnlyRecoveryArtifactCheckTracksPayloadAndRecordWithoutDeletingThem() throws Exception {
        File root=temporary.newFolder("read-only-recovery-artifacts");
        PluginPackageStagingStore store=new PluginPackageStagingStore(root);
        byte[] bytes="read-only-recovery-check".getBytes(StandardCharsets.UTF_8);
        File source=temporary.newFile("read-only-recovery-source.zip");
        try(FileOutputStream out=new FileOutputStream(source)){out.write(bytes);}
        PluginPackageStagingStore.StagedPackage staged=store.stage(source,descriptor(bytes));
        File payload=staged.fileForHostInstaller();
        File record=new File(root,staged.stagingId+".record");

        assertTrue(store.hasStagingArtifacts(staged.stagingId));
        assertTrue(payload.isFile());
        assertTrue(record.isFile());
        assertTrue(store.delete(staged));
        assertFalse(store.hasStagingArtifacts(staged.stagingId));
    }

    @Test public void readOnlyRecoveryArtifactCheckCountsSymlinkWithoutFollowingIt() throws Exception {
        File root=temporary.newFolder("read-only-linked-recovery-artifact");
        PluginPackageStagingStore store=new PluginPackageStagingStore(root);
        byte[] bytes="read-only-link-check".getBytes(StandardCharsets.UTF_8);
        File source=temporary.newFile("read-only-link-source.zip");
        try(FileOutputStream out=new FileOutputStream(source)){out.write(bytes);}
        PluginPackageStagingStore.StagedPackage staged=store.stage(source,descriptor(bytes));
        File payload=staged.fileForHostInstaller();
        assertTrue(payload.delete());
        assertTrue(new File(root,staged.stagingId+".record").delete());
        File target=new File(root,"nonexistent-target");
        try {
            Files.createSymbolicLink(payload.toPath(),target.toPath());
        } catch(UnsupportedOperationException|java.io.IOException|SecurityException unavailable) {
            org.junit.Assume.assumeNoException("Symbolic links unavailable in this test environment",unavailable);
        }

        assertTrue(store.hasStagingArtifacts(staged.stagingId));
        assertTrue(Files.isSymbolicLink(payload.toPath()));
        assertFalse(target.exists());
    }

    @Test public void stagingTempRecoveryFailsClosedBeforeScanningOversizedDirectory() throws Exception {
        byte[] bytes = "bounded-staging-recovery".getBytes(StandardCharsets.UTF_8);
        File source = temporary.newFile("bounded-recovery-source.zip");
        try (FileOutputStream out = new FileOutputStream(source)) { out.write(bytes); }
        File privateDirectory = new File(temporary.getRoot(), "oversized-staging-recovery");
        assertTrue(privateDirectory.mkdirs());
        for (int i = 0; i < 1024; i++) {
            assertTrue(new File(privateDirectory, "unrelated-" + i).createNewFile());
        }
        File abandoned = new File(privateDirectory, "syntax-package-abandoned.part");
        Files.write(abandoned.toPath(), "partial".getBytes(StandardCharsets.UTF_8));

        try {
            new PluginPackageStagingStore(privateDirectory).stage(source, descriptor(bytes));
            fail("Expected bounded staging recovery to reject an oversized directory");
        } catch (java.io.IOException expected) {
            assertTrue(expected.getMessage().contains("directory entry limit"));
        }
        assertTrue("Oversized recovery must not delete partial data before failing closed",
                abandoned.isFile());
        assertArrayEquals("partial".getBytes(StandardCharsets.UTF_8), Files.readAllBytes(abandoned.toPath()));
    }

    @Test public void nextOperationPreservesPayloadWhenItsStagingJournalIsMissing() throws Exception {
        byte[] originalBytes = "transaction-bound-orphan-payload".getBytes(StandardCharsets.UTF_8);
        File originalSource = temporary.newFile("orphan-payload-source.zip");
        try (FileOutputStream out = new FileOutputStream(originalSource)) { out.write(originalBytes); }
        File privateDirectory = new File(temporary.getRoot(), "orphan-payload-stage");
        PluginPackageStagingStore first = new PluginPackageStagingStore(privateDirectory);
        PluginPackageStagingStore.StagedPackage original = first.stage(originalSource, descriptor(originalBytes));
        bindToTransaction(original);
        File originalPayload = original.fileForHostInstaller();
        assertTrue(new File(privateDirectory, original.stagingId + ".record").delete());

        byte[] nextBytes = "next-package".getBytes(StandardCharsets.UTF_8);
        File nextSource = temporary.newFile("next-package-source.zip");
        try (FileOutputStream out = new FileOutputStream(nextSource)) { out.write(nextBytes); }
        PluginPackageStagingStore afterRestart = new PluginPackageStagingStore(privateDirectory);
        PluginPackageStagingStore.StagedPackage next = afterRestart.stage(nextSource, descriptor(nextBytes));

        assertTrue("Missing stage metadata must not authorize deletion of a possibly transaction-bound payload",
                originalPayload.isFile());
        assertArrayEquals(originalBytes, Files.readAllBytes(originalPayload.toPath()));
        assertTrue(afterRestart.delete(next));
        assertTrue(originalPayload.delete());
    }

    @Test public void nextOperationPreservesOrphanStagingJournalForTransactionAwareRecovery() throws Exception {
        byte[] originalBytes = "transaction-bound-orphan-record".getBytes(StandardCharsets.UTF_8);
        File originalSource = temporary.newFile("orphan-record-source.zip");
        try (FileOutputStream out = new FileOutputStream(originalSource)) { out.write(originalBytes); }
        File privateDirectory = new File(temporary.getRoot(), "orphan-record-stage");
        PluginPackageStagingStore first = new PluginPackageStagingStore(privateDirectory);
        PluginPackageStagingStore.StagedPackage original = first.stage(originalSource, descriptor(originalBytes));
        bindToTransaction(original);
        File originalPayload = original.fileForHostInstaller();
        File originalRecord = new File(privateDirectory, original.stagingId + ".record");
        assertTrue(originalPayload.delete());

        byte[] nextBytes = "next-package".getBytes(StandardCharsets.UTF_8);
        File nextSource = temporary.newFile("next-record-package-source.zip");
        try (FileOutputStream out = new FileOutputStream(nextSource)) { out.write(nextBytes); }
        PluginPackageStagingStore afterRestart = new PluginPackageStagingStore(privateDirectory);
        PluginPackageStagingStore.StagedPackage next = afterRestart.stage(nextSource, descriptor(nextBytes));

        assertTrue("Orphan staging metadata may still be referenced by a transaction journal",
                originalRecord.isFile());
        assertTrue(afterRestart.delete(next));
        assertTrue(originalRecord.delete());
    }

    @Test public void stagedPackageIntegrityCanBeRecheckedBeforeConsent() throws Exception {
        byte[] bytes = "intact-package".getBytes(StandardCharsets.UTF_8);
        File source = temporary.newFile("intact.zip");
        try (FileOutputStream out = new FileOutputStream(source)) { out.write(bytes); }
        PluginPackageStagingStore store =
                new PluginPackageStagingStore(new File(temporary.getRoot(), "intact-stage"));
        PluginPackageStagingStore.StagedPackage staged = store.stage(source, descriptor(bytes));
        assertTrue(staged.isIntact());
        try (FileOutputStream out = new FileOutputStream(staged.fileForHostInstaller(), false)) {
            out.write("changed".getBytes(StandardCharsets.UTF_8));
        }
        assertFalse(staged.isIntact());
        assertTrue(store.delete(staged));
    }

    @Test public void stagedHandleCanBeRecoveredByNewStoreInstance() throws Exception {
        byte[] bytes = "restart-recovery-package".getBytes(StandardCharsets.UTF_8);
        File source = temporary.newFile("restart.zip");
        try (FileOutputStream out = new FileOutputStream(source)) { out.write(bytes); }
        File privateDirectory = new File(temporary.getRoot(), "restart-stage");
        PluginPackageStagingStore first = new PluginPackageStagingStore(privateDirectory);
        PluginPackageStagingStore.StagedPackage staged = first.stage(source, descriptor(bytes));

        PluginPackageStagingStore afterRestart = new PluginPackageStagingStore(privateDirectory);
        PluginPackageStagingStore.StagedPackage recovered = afterRestart.recover(staged.stagingId);

        assertEquals(staged.sha256, recovered.sha256);
        assertEquals(staged.sizeBytes, recovered.sizeBytes);
        assertTrue(recovered.isIntact());
        assertTrue(afterRestart.delete(recovered));
        assertFalse(new File(privateDirectory, staged.stagingId + ".record").exists());
    }

    @Test public void recoveryRejectsTamperedDurableJournal() throws Exception {
        byte[] bytes = "journal-integrity-package".getBytes(StandardCharsets.UTF_8);
        File source = temporary.newFile("journal.zip");
        try (FileOutputStream out = new FileOutputStream(source)) { out.write(bytes); }
        File privateDirectory = new File(temporary.getRoot(), "journal-stage");
        PluginPackageStagingStore store = new PluginPackageStagingStore(privateDirectory);
        PluginPackageStagingStore.StagedPackage staged = store.stage(source, descriptor(bytes));
        File journal = new File(privateDirectory, staged.stagingId + ".record");
        Files.write(journal.toPath(), "SYNTAX-STAGE-1\\n".getBytes(StandardCharsets.US_ASCII));
        try {
            new PluginPackageStagingStore(privateDirectory).recover(staged.stagingId);
            fail("Expected invalid journal rejection");
        } catch (java.io.IOException expected) {
            assertTrue(expected.getMessage().contains("journal"));
        }
        assertTrue(store.delete(staged));
    }

    @Test public void nextOperationPreservesUnjournaledPublishedPackageForTransactionAwareRecovery() throws Exception {
        byte[] bytes = "cleanup-trigger".getBytes(StandardCharsets.UTF_8);
        File source = temporary.newFile("cleanup.zip");
        try (FileOutputStream out = new FileOutputStream(source)) { out.write(bytes); }
        File privateDirectory = new File(temporary.getRoot(), "cleanup-stage");
        assertTrue(privateDirectory.mkdirs());
        String orphanName = "12345678-1234-1234-1234-123456789abc.zip";
        File orphan = new File(privateDirectory, orphanName);
        byte[] orphanBytes = "orphan".getBytes(StandardCharsets.UTF_8);
        try (FileOutputStream out = new FileOutputStream(orphan)) { out.write(orphanBytes); }

        PluginPackageStagingStore store = new PluginPackageStagingStore(privateDirectory);
        PluginPackageStagingStore.StagedPackage staged = store.stage(source, descriptor(bytes));

        assertTrue("An unjournalled final package may still be referenced by a transaction journal",
                orphan.isFile());
        assertArrayEquals(orphanBytes, Files.readAllBytes(orphan.toPath()));
        assertTrue(staged.isIntact());
        assertTrue(store.delete(staged));
        assertTrue(orphan.delete());
    }

    private static void assertNoStagedPayloads(File directory) {
        if (!directory.exists()) return;
        File[] entries = directory.listFiles();
        assertNotNull(entries);
        for (File entry : entries) {
            assertFalse("Unexpected staged payload: " + entry.getName(),
                    entry.getName().endsWith(".zip") || entry.getName().endsWith(".part"));
        }
    }

    private void bindToTransaction(PluginPackageStagingStore.StagedPackage staged) throws Exception {
        PluginInstallTransactionJournal journal = new PluginInstallTransactionJournal(
                new File(temporary.getRoot(), "transactions-" + staged.stagingId));
        journal.create(new PluginInstallTransactionJournal.Binding(staged.stagingId,
                staged.sha256, staged.sizeBytes, "com.example.plugin", "org.example.publisher",
                "1.0.0", "1.0.0", "1.0.0", java.util.Collections.emptyList()));
    }

    private static PluginPackageDescriptor descriptor(byte[] bytes) throws Exception {
        byte[] digest = MessageDigest.getInstance("SHA-256").digest(bytes);
        StringBuilder hex = new StringBuilder();
        for (byte value : digest) hex.append(String.format("%02x", value & 0xff));
        return new PluginPackageDescriptor("com.example.plugin", "org.example.plugin",
                "1.0.0", hex.toString(), bytes.length);
    }

    private static String repeat(char value, int count) {
        StringBuilder result = new StringBuilder();
        for (int i = 0; i < count; i++) result.append(value);
        return result.toString();
    }
}
