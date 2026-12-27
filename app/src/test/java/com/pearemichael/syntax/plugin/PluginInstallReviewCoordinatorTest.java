package com.pearemichael.syntax.plugin;

import static org.junit.Assert.*;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;
import java.io.File;
import java.io.FileOutputStream;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

public class PluginInstallReviewCoordinatorTest {
    @Rule public TemporaryFolder temporary = new TemporaryFolder();
    private static final String ID="com.example.plugin", PUB="org.example.publisher", VER="1.0.0";
    private String hash(byte[] bytes) throws Exception {
        StringBuilder value=new StringBuilder();
        for(byte b:MessageDigest.getInstance("SHA-256").digest(bytes)) value.append(String.format("%02x",b&255));
        return value.toString();
    }
    private PluginPackageStagingStore staging(File root) { return new PluginPackageStagingStore(new File(root,"staged")); }
    private PluginPackageStagingStore.StagedPackage stage(File root) throws Exception {
        return stage(root,staging(root),"validated-package");
    }
    private PluginPackageStagingStore.StagedPackage stage(File root, String payload) throws Exception {
        return stage(root,staging(root),payload);
    }
    private PluginPackageStagingStore.StagedPackage stage(
            File root, PluginPackageStagingStore store) throws Exception {
        return stage(root,store,"validated-package");
    }
    private PluginPackageStagingStore.StagedPackage stage(
            File root, PluginPackageStagingStore store, String payload) throws Exception {
        byte[] bytes=payload.getBytes(StandardCharsets.UTF_8);
        File source=new File(root,"source-"+java.util.UUID.randomUUID()+".zip");
        try(FileOutputStream out=new FileOutputStream(source)){out.write(bytes);}
        return store.stage(source,new PluginPackageDescriptor(ID,"org.example.plugin",VER,hash(bytes),bytes.length));
    }
    private PluginRecord record() {
        return new PluginRecord(ID,"org.example.plugin","Example","1.0.0","", "",
                Arrays.asList("storage.private","ui.panel.present"),PluginRecord.State.AVAILABLE);
    }
    private Map<String,Integer> capabilities() {
        Map<String,Integer> values=new HashMap<>();values.put("storage.private",1);values.put("ui.panel.present",1);return values;
    }
    private PluginInstallReviewCoordinator coordinator(File root) {
        return new PluginInstallReviewCoordinator(new File(root,"transactions"));
    }

    @Test public void startupReviewRecoveryCanRetryAfterStagingEvidenceIsRepaired() throws Exception {
        File root=temporary.newFolder("startup-review-retry");
        PluginPackageStagingStore store=staging(root);
        PluginPackageStagingStore.StagedPackage staged=stage(root);
        PluginInstallReviewCoordinator review=coordinator(root);
        PluginInstallTransactionJournal.Transaction tx=review.beginReview(staged,
                new PluginPackageDescriptor(ID,"org.example.plugin",VER,staged.sha256,staged.sizeBytes),
                record(),PUB,"1.0.0","1.0.0-draft",capabilities());
        File payload=staged.fileForHostInstaller();
        byte[] originalPayload=java.nio.file.Files.readAllBytes(payload.toPath());
        File stageRecord=new File(new File(root,"staged"),staged.stagingId+".record");
        byte[] originalRecord=java.nio.file.Files.readAllBytes(stageRecord.toPath());
        java.nio.file.Files.write(stageRecord.toPath(),"corrupt".getBytes(StandardCharsets.US_ASCII));
        LocalPluginInstallConsentStore consents=
                new LocalPluginInstallConsentStore(new File(root,"consents"));

        PluginInstallReviewCoordinator.StartupReviewRecoveryResult failed =
                coordinator(root).recoverInterruptedReviewStates(store,consents);
        assertEquals("Corrupt staged evidence is isolated to this review",1,failed.recoveryFailures);
        assertEquals(0,failed.consentRevalidationFailures);
        assertEquals(0,failed.awaitingExplicitConsent);
        assertEquals(0,failed.awaitingHostDecision);
        assertEquals(PluginInstallTransactionJournal.State.PREFLIGHTED,
                new PluginInstallTransactionJournal(new File(root,"transactions")).get(tx.id).state);
        assertArrayEquals("Failed recovery must preserve package bytes",originalPayload,
                java.nio.file.Files.readAllBytes(payload.toPath()));

        java.nio.file.Files.write(stageRecord.toPath(),originalRecord);
        PluginInstallReviewCoordinator.StartupReviewRecoveryResult retried=
                coordinator(root).recoverInterruptedReviewStates(store,consents);
        assertEquals(1,retried.awaitingExplicitConsent);
        assertEquals(0,retried.awaitingHostDecision);
        assertEquals(PluginInstallTransactionJournal.State.PREFLIGHTED,
                coordinator(root).recoverReview(staged.stagingId,store).state);
        assertArrayEquals(originalPayload,java.nio.file.Files.readAllBytes(payload.toPath()));
    }

    @Test public void startupReviewRecoveryContinuesPastOneRevokedTransactionAndCanRetryIt() throws Exception {
        File root=temporary.newFolder("startup-multi-review-recovery");
        PluginPackageStagingStore store=staging(root);
        PluginPackageStagingStore.StagedPackage revokedStage=stage(root,store);
        byte[] secondBytes="independent-package".getBytes(StandardCharsets.UTF_8);
        File secondSource=new File(root,"second-source.zip");
        try(FileOutputStream out=new FileOutputStream(secondSource)){out.write(secondBytes);}
        PluginPackageStagingStore.StagedPackage awaitingStage=store.stage(secondSource,
                new PluginPackageDescriptor(ID,"org.example.plugin",VER,hash(secondBytes),secondBytes.length));
        PluginInstallReviewCoordinator review=coordinator(root);
        PluginInstallTransactionJournal.Transaction revokedTx=review.beginReview(revokedStage,
                new PluginPackageDescriptor(ID,"org.example.plugin",VER,revokedStage.sha256,revokedStage.sizeBytes),
                record(),PUB,"1.0.0","1.0.0-draft",capabilities());
        PluginInstallTransactionJournal.Transaction awaitingTx=review.beginReview(awaitingStage,
                new PluginPackageDescriptor(ID,"org.example.plugin",VER,awaitingStage.sha256,awaitingStage.sizeBytes),
                record(),PUB,"1.0.0","1.0.0-draft",capabilities());
        LocalPluginInstallConsentStore consents=
                new LocalPluginInstallConsentStore(new File(root,"consents"));
        consents.recordExplicitConsent(ID,PUB,VER,revokedStage.sha256,1234L);
        PluginInstallTransactionJournal journal=new PluginInstallTransactionJournal(new File(root,"transactions"));
        journal.recordConsent(revokedTx.id,consents);
        assertTrue(consents.revoke(ID,PUB,VER,revokedStage.sha256));

        PluginInstallReviewCoordinator.StartupReviewRecoveryResult first=
                coordinator(root).recoverInterruptedReviewStates(store,consents);

        assertEquals(1,first.consentRevalidationFailures);
        assertEquals(1,first.awaitingExplicitConsent);
        assertEquals(0,first.awaitingHostDecision);
        assertEquals(PluginInstallTransactionJournal.State.CONSENTED,journal.get(revokedTx.id).state);
        assertEquals(PluginInstallTransactionJournal.State.PREFLIGHTED,journal.get(awaitingTx.id).state);
        assertTrue(revokedStage.isIntact());
        assertTrue(awaitingStage.isIntact());

        consents.recordExplicitConsent(ID,PUB,VER,revokedStage.sha256,2345L);
        PluginInstallReviewCoordinator.StartupReviewRecoveryResult retried=
                coordinator(root).recoverInterruptedReviewStates(store,consents);

        assertEquals(0,retried.consentRevalidationFailures);
        assertEquals(1,retried.consentTransitionsRecovered);
        assertEquals(1,retried.awaitingExplicitConsent);
        assertEquals(1,retried.awaitingHostDecision);
        assertEquals(PluginInstallTransactionJournal.State.ADMISSION_REVIEW_PENDING,
                journal.get(revokedTx.id).state);
        assertEquals(PluginInstallTransactionJournal.State.PREFLIGHTED,journal.get(awaitingTx.id).state);
        assertTrue(revokedStage.isIntact());
        assertTrue(awaitingStage.isIntact());
    }

    @Test public void startupRecoveryReconcilesPersistedConsentAndPreservesReviewPackage() throws Exception {
        File root=temporary.newFolder("startup-consent-recovery");
        PluginPackageStagingStore store=staging(root);
        PluginPackageStagingStore.StagedPackage staged=stage(root);
        PluginInstallReviewCoordinator review=coordinator(root);
        PluginInstallTransactionJournal.Transaction tx=review.beginReview(staged,
                new PluginPackageDescriptor(ID,"org.example.plugin",VER,staged.sha256,staged.sizeBytes),
                record(),PUB,"1.0.0","1.0.0-draft",capabilities());
        LocalPluginInstallConsentStore consents=new LocalPluginInstallConsentStore(new File(root,"consents"));
        consents.recordExplicitConsent(ID,PUB,VER,staged.sha256,1234L);

        PluginInstallReviewCoordinator.StartupReviewRecoveryResult result =
                coordinator(root).recoverInterruptedReviewStates(store,consents);

        assertEquals(0,result.preflightTransitionsRecovered);
        assertEquals(1,result.consentTransitionsRecovered);
        assertEquals(0,result.awaitingExplicitConsent);
        assertEquals(1,result.awaitingHostDecision);
        assertEquals(PluginInstallTransactionJournal.State.ADMISSION_REVIEW_PENDING,
                coordinator(root).recoverReview(staged.stagingId,store).state);
        assertTrue("Active review recovery must preserve the staged package",staged.isIntact());
        assertEquals(tx.id,new PluginInstallTransactionJournal(new File(root,"transactions"))
                .findByStagingId(staged.stagingId).id);
    }

    @Test public void startupRecoveryPreservesPreflightedPackageWhenConsentIsAbsent() throws Exception {
        File root=temporary.newFolder("startup-no-consent");
        PluginPackageStagingStore store=staging(root);
        PluginPackageStagingStore.StagedPackage staged=stage(root);
        PluginInstallReviewCoordinator review=coordinator(root);
        PluginInstallTransactionJournal.Transaction tx=review.beginReview(staged,
                new PluginPackageDescriptor(ID,"org.example.plugin",VER,staged.sha256,staged.sizeBytes),
                record(),PUB,"1.0.0","1.0.0-draft",capabilities());
        LocalPluginInstallConsentStore consents=new LocalPluginInstallConsentStore(new File(root,"consents"));

        PluginInstallReviewCoordinator.StartupReviewRecoveryResult result =
                coordinator(root).recoverInterruptedReviewStates(store,consents);

        assertEquals(0,result.consentTransitionsRecovered);
        assertEquals(1,result.awaitingExplicitConsent);
        assertEquals(0,result.awaitingHostDecision);
        assertEquals(PluginInstallTransactionJournal.State.PREFLIGHTED,
                new PluginInstallTransactionJournal(new File(root,"transactions")).get(tx.id).state);
        assertTrue("Missing consent must not trigger cleanup",staged.isIntact());
    }

    @Test public void startupRecoveryFailsClosedWhenPendingReviewConsentWasRevoked() throws Exception {
        File root=temporary.newFolder("startup-revoked-consent");
        PluginPackageStagingStore store=staging(root);
        PluginPackageStagingStore.StagedPackage staged=stage(root);
        PluginInstallReviewCoordinator review=coordinator(root);
        PluginInstallTransactionJournal.Transaction tx=review.beginReview(staged,
                new PluginPackageDescriptor(ID,"org.example.plugin",VER,staged.sha256,staged.sizeBytes),
                record(),PUB,"1.0.0","1.0.0-draft",capabilities());
        LocalPluginInstallConsentStore consents=new LocalPluginInstallConsentStore(new File(root,"consents"));
        consents.recordExplicitConsent(ID,PUB,VER,staged.sha256,1234L);
        review.recordExplicitConsent(tx.id,staged,consents);
        assertTrue(consents.revoke(ID,PUB,VER,staged.sha256));

        PluginInstallReviewCoordinator.StartupReviewRecoveryResult result =
                coordinator(root).recoverInterruptedReviewStates(store,consents);
        assertEquals(1,result.consentRevalidationFailures);
        assertEquals(0,result.recoveryFailures);
        assertEquals(PluginInstallTransactionJournal.State.ADMISSION_REVIEW_PENDING,
                new PluginInstallTransactionJournal(new File(root,"transactions")).get(tx.id).state);
        assertTrue("Fail-closed recovery must preserve staged bytes",staged.isIntact());
    }

    @Test public void startupRecoveryContinuesAfterRevokedConsentAndReportsConsentIssue() throws Exception {
        File root=temporary.newFolder("startup-isolated-revoked-consent");
        PluginPackageStagingStore store=staging(root);
        PluginPackageStagingStore.StagedPackage revoked=stage(root,"revoked-package");
        PluginPackageStagingStore.StagedPackage valid=stage(root,"valid-package");
        PluginInstallReviewCoordinator review=coordinator(root);
        PluginInstallTransactionJournal.Transaction revokedTx=review.beginReview(revoked,
                new PluginPackageDescriptor(ID,"org.example.plugin",VER,revoked.sha256,revoked.sizeBytes),
                record(),PUB,"1.0.0","1.0.0-draft",capabilities());
        PluginInstallTransactionJournal.Transaction validTx=review.beginReview(valid,
                new PluginPackageDescriptor(ID,"org.example.plugin",VER,valid.sha256,valid.sizeBytes),
                record(),PUB,"1.0.0","1.0.0-draft",capabilities());
        LocalPluginInstallConsentStore consents=new LocalPluginInstallConsentStore(new File(root,"consents"));
        consents.recordExplicitConsent(ID,PUB,VER,revoked.sha256,1234L);
        review.recordExplicitConsent(revokedTx.id,revoked,consents);
        assertTrue(consents.revoke(ID,PUB,VER,revoked.sha256));
        consents.recordExplicitConsent(ID,PUB,VER,valid.sha256,1235L);

        PluginInstallReviewCoordinator.StartupReviewRecoveryResult result =
                coordinator(root).recoverInterruptedReviewStates(store,consents);

        assertEquals(1,result.consentRevalidationFailures);
        assertEquals(0,result.recoveryFailures);
        assertEquals(1,result.consentTransitionsRecovered);
        assertEquals(1,result.awaitingHostDecision);
        assertEquals(PluginInstallTransactionJournal.State.ADMISSION_REVIEW_PENDING,
                new PluginInstallTransactionJournal(new File(root,"transactions")).get(revokedTx.id).state);
        assertEquals(PluginInstallTransactionJournal.State.ADMISSION_REVIEW_PENDING,
                new PluginInstallTransactionJournal(new File(root,"transactions")).get(validTx.id).state);
        assertTrue(revoked.isIntact());
        assertTrue(valid.isIntact());
    }

    @Test public void startupRecoveryClassifiesConsentStoreCorruptionAsRecoveryFailure() throws Exception {
        File root=temporary.newFolder("startup-corrupt-consent-store");
        PluginPackageStagingStore store=staging(root);
        PluginPackageStagingStore.StagedPackage staged=stage(root);
        PluginInstallReviewCoordinator review=coordinator(root);
        PluginInstallTransactionJournal.Transaction tx=review.beginReview(staged,
                new PluginPackageDescriptor(ID,"org.example.plugin",VER,staged.sha256,staged.sizeBytes),
                record(),PUB,"1.0.0","1.0.0-draft",capabilities());
        File consentDirectory=new File(root,"consents");
        assertTrue(consentDirectory.mkdirs());
        File consentFile=new File(consentDirectory,"syntax_plugin_install_consents.json");
        byte[] corrupt="not-json".getBytes(StandardCharsets.UTF_8);
        java.nio.file.Files.write(consentFile.toPath(),corrupt);
        byte[] original=java.nio.file.Files.readAllBytes(staged.fileForHostInstaller().toPath());

        PluginInstallReviewCoordinator.StartupReviewRecoveryResult result =
                coordinator(root).recoverInterruptedReviewStates(store,
                        new LocalPluginInstallConsentStore(consentDirectory));

        assertEquals(0,result.consentRevalidationFailures);
        assertEquals(1,result.recoveryFailures);
        assertEquals(PluginInstallTransactionJournal.State.PREFLIGHTED,
                new PluginInstallTransactionJournal(new File(root,"transactions")).get(tx.id).state);
        assertArrayEquals(original,java.nio.file.Files.readAllBytes(staged.fileForHostInstaller().toPath()));
        assertArrayEquals(corrupt,java.nio.file.Files.readAllBytes(consentFile.toPath()));
    }

    @Test public void startupRecoveryContinuesAfterCorruptStagingAndReportsFailure() throws Exception {
        File root=temporary.newFolder("startup-isolated-corrupt-staging");
        PluginPackageStagingStore store=staging(root);
        PluginPackageStagingStore.StagedPackage corrupt=stage(root,"corrupt-package");
        PluginPackageStagingStore.StagedPackage valid=stage(root);
        PluginInstallReviewCoordinator review=coordinator(root);
        PluginInstallTransactionJournal.Transaction corruptTx=review.beginReview(corrupt,
                new PluginPackageDescriptor(ID,"org.example.plugin",VER,corrupt.sha256,corrupt.sizeBytes),
                record(),PUB,"1.0.0","1.0.0-draft",capabilities());
        PluginInstallTransactionJournal.Transaction validTx=review.beginReview(valid,
                new PluginPackageDescriptor(ID,"org.example.plugin",VER,valid.sha256,valid.sizeBytes),
                record(),PUB,"1.0.0","1.0.0-draft",capabilities());
        LocalPluginInstallConsentStore consents=new LocalPluginInstallConsentStore(new File(root,"consents"));
        consents.recordExplicitConsent(ID,PUB,VER,valid.sha256,1234L);
        try (java.io.FileOutputStream out = new java.io.FileOutputStream(corrupt.fileForHostInstaller(), false)) {
            out.write("tampered".getBytes(StandardCharsets.UTF_8));
        }

        PluginInstallReviewCoordinator.StartupReviewRecoveryResult result =
                coordinator(root).recoverInterruptedReviewStates(store,consents);

        assertEquals(0,result.consentRevalidationFailures);
        assertEquals(1,result.recoveryFailures);
        assertEquals(1,result.consentTransitionsRecovered);
        assertEquals(PluginInstallTransactionJournal.State.PREFLIGHTED,
                new PluginInstallTransactionJournal(new File(root,"transactions")).get(corruptTx.id).state);
        assertEquals(PluginInstallTransactionJournal.State.ADMISSION_REVIEW_PENDING,
                new PluginInstallTransactionJournal(new File(root,"transactions")).get(validTx.id).state);
        assertTrue("Failed review bytes must be preserved for manual recovery",
                corrupt.fileForHostInstaller().isFile());
        assertTrue(valid.isIntact());
    }

    @Test public void preflightAndExplicitConsentAdvanceOnlyToAdmissionReviewPending() throws Exception {
        File root=temporary.newFolder("consented-review");
        PluginPackageStagingStore store=staging(root);
        PluginPackageStagingStore.StagedPackage staged=stage(root);
        PluginInstallReviewCoordinator coordinator=coordinator(root);
        PluginInstallTransactionJournal.Transaction preflighted=coordinator.beginReview(staged,
                new PluginPackageDescriptor(ID,"org.example.plugin",VER,staged.sha256,staged.sizeBytes),
                record(),PUB,"1.0.0","1.0.0-draft",capabilities());
        assertEquals(PluginInstallTransactionJournal.State.PREFLIGHTED,preflighted.state);
        LocalPluginInstallConsentStore consents=new LocalPluginInstallConsentStore(new File(root,"consents"));
        consents.recordExplicitConsent(ID,PUB,VER,staged.sha256,1234L);
        PluginInstallTransactionJournal.Transaction pending=coordinator.recordExplicitConsent(
                preflighted.id,staged,consents);
        assertEquals(PluginInstallTransactionJournal.State.ADMISSION_REVIEW_PENDING,pending.state);
        assertEquals(pending.id,coordinator.recoverReview(staged.stagingId,store).id);
        assertTrue(staged.isIntact());
    }


    @Test public void recoveryCompletesCrashAfterConsentPersistedBeforeJournalAdvance() throws Exception {
        File root=temporary.newFolder("crash-after-consent");
        PluginPackageStagingStore store=staging(root);
        PluginPackageStagingStore.StagedPackage staged=stage(root);
        PluginInstallReviewCoordinator coordinator=coordinator(root);
        PluginInstallTransactionJournal.Transaction tx=coordinator.beginReview(staged,
                new PluginPackageDescriptor(ID,"org.example.plugin",VER,staged.sha256,staged.sizeBytes),
                record(),PUB,"1.0.0","1.0.0-draft",capabilities());
        LocalPluginInstallConsentStore consents=new LocalPluginInstallConsentStore(new File(root,"consents"));
        // Simulates process death immediately after the confirmation UI durably writes consent.
        consents.recordExplicitConsent(ID,PUB,VER,staged.sha256,1234L);
        PluginInstallTransactionJournal.Transaction recovered=coordinator(root)
                .reconcileInterruptedReview(staged.stagingId,store,consents);
        assertEquals(tx.id,recovered.id);
        assertEquals(PluginInstallTransactionJournal.State.ADMISSION_REVIEW_PENDING,recovered.state);
        assertEquals(PluginInstallTransactionJournal.State.ADMISSION_REVIEW_PENDING,
                coordinator(root).recoverReview(staged.stagingId,store).state);
    }

    @Test public void recoveryCompletesInterruptedPreflightAndRollbackTransitions() throws Exception {
        File root=temporary.newFolder("crash-transitions");
        PluginPackageStagingStore store=staging(root);
        PluginPackageStagingStore.StagedPackage staged=stage(root);
        PluginInstallTransactionJournal journal=new PluginInstallTransactionJournal(new File(root,"transactions"));
        PluginInstallTransactionJournal.Transaction tx=journal.create(new PluginInstallTransactionJournal.Binding(
                staged.stagingId,staged.sha256,staged.sizeBytes,ID,PUB,VER,"1.0.0","1.0.0-draft",
                Arrays.asList("storage.private@1","ui.panel.present@1")));
        LocalPluginInstallConsentStore consents=new LocalPluginInstallConsentStore(new File(root,"consents"));
        PluginInstallTransactionJournal.Transaction recovered=coordinator(root)
                .reconcileInterruptedReview(staged.stagingId,store,consents);
        assertEquals(tx.id,recovered.id);
        assertEquals(PluginInstallTransactionJournal.State.PREFLIGHTED,recovered.state);
        journal.requestRollback(tx.id); // Simulates process death after durable rollback intent.
        recovered=coordinator(root).reconcileInterruptedReview(staged.stagingId,store,consents);
        assertEquals(PluginInstallTransactionJournal.State.ROLLED_BACK,recovered.state);
        assertTrue(staged.isIntact()); // Journal reconciliation does not delete package bytes.
    }

    @Test public void interruptedRollbackCleanupRequiresRollbackAndIsIdempotent() throws Exception {
        File root=temporary.newFolder("rollback-cleanup");
        PluginPackageStagingStore store=staging(root);
        PluginPackageStagingStore.StagedPackage staged=stage(root);
        PluginInstallReviewCoordinator review=coordinator(root);
        PluginInstallTransactionJournal.Transaction tx=review.beginReview(staged,
                new PluginPackageDescriptor(ID,"org.example.plugin",VER,staged.sha256,staged.sizeBytes),
                record(),PUB,"1.0.0","1.0.0-draft",capabilities());
        try {
            review.cleanupRolledBackReview(staged.stagingId,store);
            fail("Active review must not authorize staged-byte cleanup");
        } catch(java.io.IOException expected) {
            assertTrue(expected.getMessage().contains("durable rollback"));
        }
        // Simulates process death after rollback intent was persisted but before completion.
        new PluginInstallTransactionJournal(new File(root,"transactions")).requestRollback(tx.id);
        assertTrue(coordinator(root).cleanupRolledBackReview(staged.stagingId,store));
        assertFalse(new File(new File(root,"staged"),staged.stagingId).exists());
        assertFalse(new File(new File(root,"staged"),staged.stagingId+".record").exists());
        assertFalse(coordinator(root).cleanupRolledBackReview(staged.stagingId,store));
    }

    @Test public void failedReviewSetupRollsBackExistingJournalBeforeDeletingPayload() throws Exception {
        File root=temporary.newFolder("failed-review-setup-cleanup");
        PluginPackageStagingStore store=staging(root);
        PluginPackageStagingStore.StagedPackage staged=stage(root);
        PluginInstallReviewCoordinator review=coordinator(root);
        PluginInstallTransactionJournal.Transaction tx=review.beginReview(staged,
                new PluginPackageDescriptor(ID,"org.example.plugin",VER,staged.sha256,staged.sizeBytes),
                record(),PUB,"1.0.0","1.0.0-draft",capabilities());

        assertTrue(review.rollbackAndCleanupReviewIfPresent(staged,store));
        assertEquals(PluginInstallTransactionJournal.State.ROLLED_BACK,
                new PluginInstallTransactionJournal(new File(root,"transactions")).get(tx.id).state);
        assertFalse(new File(new File(root,"staged"),staged.stagingId).exists());
        assertFalse(new File(new File(root,"staged"),staged.stagingId+".record").exists());
    }

    @Test public void failedReviewSetupDeletesOnlyUnjournalledStoreIssuedStage() throws Exception {
        File root=temporary.newFolder("failed-review-without-journal");
        PluginPackageStagingStore store=staging(root);
        PluginPackageStagingStore.StagedPackage staged=stage(root,store);

        assertTrue(coordinator(root).rollbackAndCleanupReviewIfPresent(staged,store));
        assertFalse(new File(new File(root,"staged"),staged.stagingId).exists());
        assertFalse(new File(new File(root,"staged"),staged.stagingId+".record").exists());
    }

    @Test public void failedReviewSetupPreservesPayloadWhenJournalIsCorrupt() throws Exception {
        File root=temporary.newFolder("failed-review-corrupt-journal");
        PluginPackageStagingStore store=staging(root);
        PluginPackageStagingStore.StagedPackage staged=stage(root);
        PluginInstallReviewCoordinator review=coordinator(root);
        PluginInstallTransactionJournal.Transaction tx=review.beginReview(staged,
                new PluginPackageDescriptor(ID,"org.example.plugin",VER,staged.sha256,staged.sizeBytes),
                record(),PUB,"1.0.0","1.0.0-draft",capabilities());
        File journalFile=new File(new File(root,"transactions"),
                "syntax-install-transaction-"+tx.id+".json");
        java.nio.file.Files.write(journalFile.toPath(),"{broken".getBytes(StandardCharsets.UTF_8));

        try {
            review.rollbackAndCleanupReviewIfPresent(staged,store);
            fail("Corrupt journal must not authorize staged payload deletion");
        } catch(java.io.IOException expected) {
            assertTrue(expected.getMessage().contains("corrupt"));
        }
        assertTrue(staged.isIntact());
        assertTrue(journalFile.isFile());
    }

    @Test public void rollbackCleanupRepairsCrashBetweenPayloadAndRecordDeletion() throws Exception {
        File root=temporary.newFolder("rollback-partial-cleanup");
        PluginPackageStagingStore store=staging(root);
        PluginPackageStagingStore.StagedPackage staged=stage(root);
        PluginInstallReviewCoordinator review=coordinator(root);
        PluginInstallTransactionJournal.Transaction tx=review.beginReview(staged,
                new PluginPackageDescriptor(ID,"org.example.plugin",VER,staged.sha256,staged.sizeBytes),
                record(),PUB,"1.0.0","1.0.0-draft",capabilities());
        new PluginInstallTransactionJournal(new File(root,"transactions")).requestRollback(tx.id);
        new PluginInstallTransactionJournal(new File(root,"transactions")).completeRollback(tx.id);
        File payload=new File(new File(root,"staged"),staged.stagingId);
        assertTrue(payload.delete()); // Simulates a crash after payload deletion, before record deletion.
        assertFalse(coordinator(root).cleanupRolledBackReview(staged.stagingId,store));
        assertFalse(new File(new File(root,"staged"),staged.stagingId+".record").exists());
    }

    @Test public void startupRecoveryCleansOnlyDurablyRolledBackPackages() throws Exception {
        File root=temporary.newFolder("startup-rollback-recovery");
        PluginPackageStagingStore store=staging(root);
        PluginPackageStagingStore.StagedPackage active=stage(root);
        PluginPackageStagingStore.StagedPackage cancelled=stage(root,"cancelled-package");
        PluginInstallReviewCoordinator review=coordinator(root);
        PluginInstallTransactionJournal.Transaction activeTx=review.beginReview(active,
                new PluginPackageDescriptor(ID,"org.example.plugin",VER,active.sha256,active.sizeBytes),
                record(),PUB,"1.0.0","1.0.0-draft",capabilities());
        PluginInstallTransactionJournal.Transaction rollbackTx=review.beginReview(cancelled,
                new PluginPackageDescriptor(ID,"org.example.plugin",VER,cancelled.sha256,cancelled.sizeBytes),
                record(),"org.example.otherpublisher","1.0.0","1.0.0-draft",capabilities());
        new PluginInstallTransactionJournal(new File(root,"transactions")).requestRollback(rollbackTx.id);

        PluginInstallReviewCoordinator.StartupRecoveryResult result =
                coordinator(root).recoverInterruptedRollbackCleanup(store);

        assertEquals(1,result.rollbackTransactionsCompleted);
        assertEquals(1,result.stagedPackagesRemoved);
        assertEquals(PluginInstallTransactionJournal.State.PREFLIGHTED,
                coordinator(root).recoverReview(active.stagingId,store).state);
        assertTrue(active.isIntact());
        assertFalse(new File(new File(root,"staged"),cancelled.stagingId).exists());
        assertFalse(new File(new File(root,"staged"),cancelled.stagingId+".record").exists());
        PluginInstallReviewCoordinator.StartupRecoveryResult repeated =
                coordinator(root).recoverInterruptedRollbackCleanup(store);
        assertEquals(0,repeated.rollbackTransactionsCompleted);
        assertEquals(0,repeated.stagedPackagesRemoved);
    }

    @Test public void recoveryDoesNotInventConsentWhenConsentRecordIsAbsent() throws Exception {
        File root=temporary.newFolder("no-consent-recovery");
        PluginPackageStagingStore store=staging(root);
        PluginPackageStagingStore.StagedPackage staged=stage(root);
        PluginInstallReviewCoordinator coordinator=coordinator(root);
        PluginInstallTransactionJournal.Transaction tx=coordinator.beginReview(staged,
                new PluginPackageDescriptor(ID,"org.example.plugin",VER,staged.sha256,staged.sizeBytes),
                record(),PUB,"1.0.0","1.0.0-draft",capabilities());
        LocalPluginInstallConsentStore consents=new LocalPluginInstallConsentStore(new File(root,"consents"));
        PluginInstallTransactionJournal.Transaction recovered=coordinator(root)
                .reconcileInterruptedReview(staged.stagingId,store,consents);
        assertEquals(tx.id,recovered.id);
        assertEquals(PluginInstallTransactionJournal.State.PREFLIGHTED,recovered.state);
        assertFalse(consents.hasConsent(ID,PUB,VER,staged.sha256));
    }

    @Test public void mismatchedStagedDigestCannotRecordConsent() throws Exception {
        File root=temporary.newFolder("mismatch");
        PluginPackageStagingStore.StagedPackage staged=stage(root);
        PluginInstallReviewCoordinator coordinator=coordinator(root);
        PluginInstallTransactionJournal.Transaction tx=coordinator.beginReview(staged,
                new PluginPackageDescriptor(ID,"org.example.plugin",VER,staged.sha256,staged.sizeBytes),
                record(),PUB,"1.0.0","1.0.0-draft",capabilities());
        byte[] other="different-package".getBytes(StandardCharsets.UTF_8);
        File source=new File(root,"other.zip");try(FileOutputStream out=new FileOutputStream(source)){out.write(other);}
        PluginPackageStagingStore.StagedPackage different=staging(root).stage(source,
                new PluginPackageDescriptor(ID,"org.example.plugin",VER,hash(other),other.length));
        LocalPluginInstallConsentStore consents=new LocalPluginInstallConsentStore(new File(root,"consents"));
        consents.recordExplicitConsent(ID,PUB,VER,different.sha256,1234L);
        try { coordinator.recordExplicitConsent(tx.id,different,consents); fail("Expected staged binding rejection"); }
        catch(java.io.IOException expected) { assertTrue(expected.getMessage().contains("does not match")); }
        assertEquals(PluginInstallTransactionJournal.State.PREFLIGHTED,coordinator.recoverReview(staged.stagingId,staging(root)).state);
    }

    @Test public void userConfirmedCancellationAfterRestartRollsBackAndRemovesExactStagedPackage() throws Exception {
        File root=temporary.newFolder("cancel-persisted-review");
        PluginPackageStagingStore store=staging(root);
        PluginPackageStagingStore.StagedPackage staged=stage(root);
        PluginInstallReviewCoordinator review=coordinator(root);
        PluginInstallTransactionJournal.Transaction tx=review.beginReview(staged,
                new PluginPackageDescriptor(ID,"org.example.plugin",VER,staged.sha256,staged.sizeBytes),
                record(),PUB,"1.0.0","1.0.0-draft",capabilities());
        LocalPluginInstallConsentStore consents=
                new LocalPluginInstallConsentStore(new File(root,"consents"));
        consents.recordExplicitConsent(ID,PUB,VER,staged.sha256,1234L);
        review.recordExplicitConsent(tx.id,staged,consents);
        assertTrue(staged.isIntact());

        boolean removed=coordinator(root).cancelReviewByTransactionId(tx.id,store,consents);

        assertTrue(removed);
        assertEquals(PluginInstallTransactionJournal.State.ROLLED_BACK,
                new PluginInstallTransactionJournal(new File(root,"transactions")).get(tx.id).state);
        assertFalse(staged.fileForHostInstaller().exists());
        assertFalse(new File(new File(root,"staged"),staged.stagingId+".record").exists());
        assertFalse(consents.hasConsent(ID,PUB,VER,staged.sha256));
    }

    @Test public void cancellationClosesReviewWithoutAdmissionOrCapabilityGrant() throws Exception {
        File root=temporary.newFolder("cancel");
        PluginPackageStagingStore.StagedPackage staged=stage(root);
        PluginInstallReviewCoordinator coordinator=coordinator(root);
        PluginInstallTransactionJournal.Transaction tx=coordinator.beginReview(staged,
                new PluginPackageDescriptor(ID,"org.example.plugin",VER,staged.sha256,staged.sizeBytes),
                record(),PUB,"1.0.0","1.0.0-draft",capabilities());
        assertEquals(PluginInstallTransactionJournal.State.ROLLED_BACK,
                coordinator.cancelReview(tx.id,staged).state);
        assertTrue(staged.isIntact());
    }

    @Test public void recoveredReviewCanBeUserCancelledByTransactionIdAndCleaned() throws Exception {
        File root=temporary.newFolder("cancel-recovered-review");
        PluginPackageStagingStore store=staging(root);
        PluginPackageStagingStore.StagedPackage staged=stage(root);
        PluginInstallReviewCoordinator coordinator=coordinator(root);
        PluginInstallTransactionJournal.Transaction tx=coordinator.beginReview(staged,
                new PluginPackageDescriptor(ID,"org.example.plugin",VER,staged.sha256,staged.sizeBytes),
                record(),PUB,"1.0.0","1.0.0-draft",capabilities());
        LocalPluginInstallConsentStore consents=
                new LocalPluginInstallConsentStore(new File(root,"consents"));

        assertTrue(coordinator.cancelReviewByTransactionId(tx.id,store,consents));
        assertEquals(PluginInstallTransactionJournal.State.ROLLED_BACK,
                new PluginInstallTransactionJournal(new File(root,"transactions")).get(tx.id).state);
        assertFalse(staged.fileForHostInstaller().exists());
    }

    @Test public void recoveredReviewCancellationIsIdempotentAfterCleanup() throws Exception {
        File root=temporary.newFolder("cancel-recovered-review-idempotent");
        PluginPackageStagingStore store=staging(root);
        PluginPackageStagingStore.StagedPackage staged=stage(root);
        PluginInstallReviewCoordinator coordinator=coordinator(root);
        PluginInstallTransactionJournal.Transaction tx=coordinator.beginReview(staged,
                new PluginPackageDescriptor(ID,"org.example.plugin",VER,staged.sha256,staged.sizeBytes),
                record(),PUB,"1.0.0","1.0.0-draft",capabilities());
        LocalPluginInstallConsentStore consents=
                new LocalPluginInstallConsentStore(new File(root,"consents"));

        assertTrue(coordinator.cancelReviewByTransactionId(tx.id,store,consents));
        assertFalse("A repeated cancellation must be a no-op after cleanup",
                coordinator.cancelReviewByTransactionId(tx.id,store,consents));
        assertEquals(PluginInstallTransactionJournal.State.ROLLED_BACK,
                new PluginInstallTransactionJournal(new File(root,"transactions")).get(tx.id).state);
        assertFalse(staged.fileForHostInstaller().exists());
    }

    @Test public void stalePendingReviewCancellationCleansAlreadyRolledBackTransaction() throws Exception {
        File root=temporary.newFolder("cancel-stale-review-dialog");
        PluginPackageStagingStore store=staging(root);
        PluginPackageStagingStore.StagedPackage staged=stage(root);
        PluginInstallReviewCoordinator coordinator=coordinator(root);
        PluginInstallTransactionJournal.Transaction tx=coordinator.beginReview(staged,
                new PluginPackageDescriptor(ID,"org.example.plugin",VER,staged.sha256,staged.sizeBytes),
                record(),PUB,"1.0.0","1.0.0-draft",capabilities());
        LocalPluginInstallConsentStore consents=
                new LocalPluginInstallConsentStore(new File(root,"consents"));
        assertEquals(PluginInstallTransactionJournal.State.ROLLED_BACK,
                coordinator.cancelReview(tx.id,staged).state);
        assertTrue("The original cancellation path intentionally leaves cleanup for recovery",
                staged.fileForHostInstaller().isFile());

        assertTrue(coordinator.cancelReviewByTransactionId(tx.id,store,consents));
        assertEquals(PluginInstallTransactionJournal.State.ROLLED_BACK,
                new PluginInstallTransactionJournal(new File(root,"transactions")).get(tx.id).state);
        assertFalse(staged.fileForHostInstaller().exists());
    }

    @Test public void userCancellationRevokesExactConsentBeforeRollbackAndCleanup() throws Exception {
        File root=temporary.newFolder("cancel-recovered-consent");
        PluginPackageStagingStore store=staging(root);
        PluginPackageStagingStore.StagedPackage staged=stage(root);
        PluginInstallReviewCoordinator coordinator=coordinator(root);
        PluginInstallTransactionJournal.Transaction tx=coordinator.beginReview(staged,
                new PluginPackageDescriptor(ID,"org.example.plugin",VER,staged.sha256,staged.sizeBytes),
                record(),PUB,"1.0.0","1.0.0-draft",capabilities());
        LocalPluginInstallConsentStore consents=
                new LocalPluginInstallConsentStore(new File(root,"consents"));
        consents.recordExplicitConsent(ID,PUB,VER,staged.sha256,1234L);
        coordinator.recordExplicitConsent(tx.id,staged,consents);
        assertTrue(consents.hasConsent(ID,PUB,VER,staged.sha256));

        assertTrue(coordinator.cancelReviewByTransactionId(tx.id,store,consents));

        assertFalse("Cancellation must revoke the exact package consent",consents.hasConsent(ID,PUB,VER,staged.sha256));
        assertEquals(PluginInstallTransactionJournal.State.ROLLED_BACK,
                new PluginInstallTransactionJournal(new File(root,"transactions")).get(tx.id).state);
        assertFalse(staged.fileForHostInstaller().exists());
    }

    @Test public void cancellationFailsClosedWhenConsentStoreCannotVerifyRevocation() throws Exception {
        File root=temporary.newFolder("cancel-corrupt-consent-store");
        PluginPackageStagingStore store=staging(root);
        PluginPackageStagingStore.StagedPackage staged=stage(root);
        PluginInstallReviewCoordinator coordinator=coordinator(root);
        PluginInstallTransactionJournal.Transaction tx=coordinator.beginReview(staged,
                new PluginPackageDescriptor(ID,"org.example.plugin",VER,staged.sha256,staged.sizeBytes),
                record(),PUB,"1.0.0","1.0.0-draft",capabilities());
        LocalPluginInstallConsentStore consents=
                new LocalPluginInstallConsentStore(new File(root,"consents"));
        consents.recordExplicitConsent(ID,PUB,VER,staged.sha256,1234L);
        coordinator.recordExplicitConsent(tx.id,staged,consents);
        File consentFile=new File(root,"consents/syntax_plugin_install_consents.json");
        java.nio.file.Files.write(consentFile.toPath(),"corrupt".getBytes(StandardCharsets.US_ASCII));
        byte[] original=java.nio.file.Files.readAllBytes(staged.fileForHostInstaller().toPath());

        try {
            coordinator.cancelReviewByTransactionId(tx.id,store,consents);
            fail("Cancellation must not proceed when exact consent withdrawal cannot be verified");
        } catch(java.io.IOException expected) {
            assertTrue(expected.getMessage().contains("consent") || expected.getMessage().contains("invalid"));
        }
        assertEquals(PluginInstallTransactionJournal.State.ADMISSION_REVIEW_PENDING,
                new PluginInstallTransactionJournal(new File(root,"transactions")).get(tx.id).state);
        assertArrayEquals(original,java.nio.file.Files.readAllBytes(staged.fileForHostInstaller().toPath()));
    }

    @Test public void userCancellationByTransactionIdPreservesPayloadWhenStagingEvidenceIsCorrupt() throws Exception {
        File root=temporary.newFolder("cancel-corrupt-recovered-review");
        PluginPackageStagingStore store=staging(root);
        PluginPackageStagingStore.StagedPackage staged=stage(root);
        PluginInstallReviewCoordinator coordinator=coordinator(root);
        PluginInstallTransactionJournal.Transaction tx=coordinator.beginReview(staged,
                new PluginPackageDescriptor(ID,"org.example.plugin",VER,staged.sha256,staged.sizeBytes),
                record(),PUB,"1.0.0","1.0.0-draft",capabilities());
        LocalPluginInstallConsentStore consents=
                new LocalPluginInstallConsentStore(new File(root,"consents"));
        byte[] original=java.nio.file.Files.readAllBytes(staged.fileForHostInstaller().toPath());
        File recordFile=new File(new File(root,"staged"),staged.stagingId+".record");
        java.nio.file.Files.write(recordFile.toPath(),"corrupt".getBytes(StandardCharsets.US_ASCII));

        try {
            coordinator.cancelReviewByTransactionId(tx.id,store,consents);
            fail("Corrupt staging evidence must prevent package deletion");
        } catch(java.io.IOException expected) {
            assertTrue(expected.getMessage().contains("invalid") || expected.getMessage().contains("journal"));
        }
        assertEquals(PluginInstallTransactionJournal.State.ROLLED_BACK,
                new PluginInstallTransactionJournal(new File(root,"transactions")).get(tx.id).state);
        assertArrayEquals(original,java.nio.file.Files.readAllBytes(staged.fileForHostInstaller().toPath()));
    }

    @Test public void unsupportedCapabilityCannotEnterReviewJournal() throws Exception {
        File root=temporary.newFolder("unsupported");
        PluginPackageStagingStore.StagedPackage staged=stage(root);
        Map<String,Integer> supported=new HashMap<>();supported.put("storage.private",1);
        try {
            coordinator(root).beginReview(staged,
                    new PluginPackageDescriptor(ID,"org.example.plugin",VER,staged.sha256,staged.sizeBytes),
                    record(),PUB,"1.0.0","1.0.0-draft",supported);
            fail("Expected unsupported capability rejection");
        } catch(java.io.IOException expected) { assertTrue(expected.getMessage().contains("does not support")); }
    }

    @Test public void startupRollbackCleanupRejectsDuplicateTransactionBindingsBeforeDeletingAnything() throws Exception {
        File root=temporary.newFolder("duplicate-rollback-bindings");
        PluginPackageStagingStore store=staging(root);
        PluginPackageStagingStore.StagedPackage staged=stage(root);
        PluginInstallTransactionJournal journal=new PluginInstallTransactionJournal(new File(root,"transactions"));
        PluginInstallTransactionJournal.Binding binding=new PluginInstallTransactionJournal.Binding(
                staged.stagingId,staged.sha256,staged.sizeBytes,ID,PUB,VER,"1.0.0","1.0.0-draft",
                Arrays.asList("storage.private@1","ui.panel.present@1"));
        PluginInstallTransactionJournal.Transaction rolledBack=journal.create(binding);
        journal.requestRollback(rolledBack.id);
        journal.completeRollback(rolledBack.id);
        // Simulate a legacy/externally duplicated durable record. The current create()
        // API rejects duplicate staging bindings before they can be introduced.
        String activeId = java.util.UUID.randomUUID().toString();
        File rolledBackFile = new File(new File(root,"transactions"),
                "syntax-install-transaction-" + rolledBack.id + ".json");
        String rolledBackJson = new String(java.nio.file.Files.readAllBytes(rolledBackFile.toPath()),
                StandardCharsets.UTF_8);
        String duplicateJson = new org.json.JSONObject(rolledBackJson)
                .put("id", activeId).put("state", "STAGED").toString();
        java.nio.file.Files.write(new File(new File(root,"transactions"),
                "syntax-install-transaction-" + activeId + ".json").toPath(),
                duplicateJson.getBytes(StandardCharsets.UTF_8));

        try {
            coordinator(root).recoverInterruptedRollbackCleanup(store);
            fail("Duplicate transaction bindings must make startup cleanup ambiguous");
        } catch(java.io.IOException expected) {
            assertTrue(expected.getMessage().contains("Multiple transactions"));
        }

        assertEquals(PluginInstallTransactionJournal.State.ROLLED_BACK,journal.get(rolledBack.id).state);
        assertEquals(PluginInstallTransactionJournal.State.STAGED,journal.get(activeId).state);
        assertTrue("No payload may be deleted while another transaction still references it",
                staged.fileForHostInstaller().isFile());
        assertTrue(staged.isIntact());
    }

    @Test public void retryingCleanupForOldRollbackDoesNotWithdrawNewActiveReviewsConsent() throws Exception {
        File root=temporary.newFolder("old-rollback-cleanup-new-review");
        PluginPackageStagingStore store=staging(root);
        PluginInstallReviewCoordinator review=coordinator(root);
        PluginPackageStagingStore.StagedPackage oldStage=stage(root,store);
        PluginInstallTransactionJournal.Transaction oldTx=review.beginReview(oldStage,
                new PluginPackageDescriptor(ID,"org.example.plugin",VER,oldStage.sha256,oldStage.sizeBytes),
                record(),PUB,"1.0.0","1.0.0-draft",capabilities());
        LocalPluginInstallConsentStore consents=
                new LocalPluginInstallConsentStore(new File(root,"consents"));
        consents.recordExplicitConsent(ID,PUB,VER,oldStage.sha256,1234L);
        review.recordExplicitConsent(oldTx.id,oldStage,consents);
        PluginInstallTransactionJournal journal=new PluginInstallTransactionJournal(new File(root,"transactions"));
        journal.requestRollback(oldTx.id);
        journal.completeRollback(oldTx.id);

        PluginPackageStagingStore.StagedPackage newStage=stage(root,store);
        PluginInstallTransactionJournal.Transaction newTx=review.beginReview(newStage,
                new PluginPackageDescriptor(ID,"org.example.plugin",VER,newStage.sha256,newStage.sizeBytes),
                record(),PUB,"1.0.0","1.0.0-draft",capabilities());
        review.recordExplicitConsent(newTx.id,newStage,consents);
        assertEquals(PluginInstallTransactionJournal.State.ADMISSION_REVIEW_PENDING,journal.get(newTx.id).state);

        assertTrue(coordinator(root).cancelReviewByTransactionId(oldTx.id,store,consents));

        assertTrue("Cleanup of an older rolled-back transaction must preserve consent used by the newer review",
                consents.hasConsent(ID,PUB,VER,newStage.sha256));
        assertEquals(PluginInstallTransactionJournal.State.ADMISSION_REVIEW_PENDING,journal.get(newTx.id).state);
        assertTrue(newStage.isIntact());
        assertFalse(oldStage.fileForHostInstaller().exists());
        assertFalse(new File(new File(root,"staged"),oldStage.stagingId+".record").exists());
    }

    @Test public void cancellationRejectsDuplicateTransactionBindingsBeforeRevokingConsentOrChangingState() throws Exception {
        File root=temporary.newFolder("cancel-duplicate-bindings");
        PluginPackageStagingStore store=staging(root);
        PluginPackageStagingStore.StagedPackage staged=stage(root);
        PluginInstallReviewCoordinator review=coordinator(root);
        PluginInstallTransactionJournal.Transaction tx=review.beginReview(staged,
                new PluginPackageDescriptor(ID,"org.example.plugin",VER,staged.sha256,staged.sizeBytes),
                record(),PUB,"1.0.0","1.0.0-draft",capabilities());
        LocalPluginInstallConsentStore consents=
                new LocalPluginInstallConsentStore(new File(root,"consents"));
        consents.recordExplicitConsent(ID,PUB,VER,staged.sha256,1234L);
        review.recordExplicitConsent(tx.id,staged,consents);
        PluginInstallTransactionJournal journal=new PluginInstallTransactionJournal(new File(root,"transactions"));
        String duplicateId=java.util.UUID.randomUUID().toString();
        File originalFile=new File(new File(root,"transactions"),"syntax-install-transaction-"+tx.id+".json");
        String originalJson=new String(java.nio.file.Files.readAllBytes(originalFile.toPath()),StandardCharsets.UTF_8);
        String duplicateJson=new org.json.JSONObject(originalJson).put("id",duplicateId)
                .put("state","STAGED").toString();
        java.nio.file.Files.write(new File(new File(root,"transactions"),
                "syntax-install-transaction-"+duplicateId+".json").toPath(),
                duplicateJson.getBytes(StandardCharsets.UTF_8));

        try {
            coordinator(root).cancelReviewByTransactionId(tx.id,store,consents);
            fail("Ambiguous staging bindings must block cancellation before consent or journal changes");
        } catch(java.io.IOException expected) {
            assertTrue(expected.getMessage().contains("Multiple transactions"));
        }

        assertTrue(consents.hasConsent(ID,PUB,VER,staged.sha256));
        assertEquals(PluginInstallTransactionJournal.State.ADMISSION_REVIEW_PENDING,journal.get(tx.id).state);
        assertEquals(PluginInstallTransactionJournal.State.STAGED,journal.get(duplicateId).state);
        assertTrue(staged.isIntact());
    }

    @Test public void startupRecoveryPreservesAdmissionPendingPackageAndJournal() throws Exception {
        File root=temporary.newFolder("startup-preserves-admission-pending");
        PluginPackageStagingStore store=staging(root);
        PluginPackageStagingStore.StagedPackage staged=stage(root);
        PluginInstallReviewCoordinator review=coordinator(root);
        PluginInstallTransactionJournal.Transaction preflighted=review.beginReview(staged,
                new PluginPackageDescriptor(ID,"org.example.plugin",VER,staged.sha256,staged.sizeBytes),
                record(),PUB,"1.0.0","1.0.0-draft",capabilities());
        LocalPluginInstallConsentStore consents=
                new LocalPluginInstallConsentStore(new File(root,"consents"));
        consents.recordExplicitConsent(ID,PUB,VER,staged.sha256,1234L);
        PluginInstallTransactionJournal.Transaction pending=
                review.recordExplicitConsent(preflighted.id,staged,consents);
        assertEquals(PluginInstallTransactionJournal.State.ADMISSION_REVIEW_PENDING,pending.state);

        PluginInstallReviewCoordinator.StartupRecoveryResult result=
                coordinator(root).recoverInterruptedRollbackCleanup(store);

        assertEquals(0,result.rollbackTransactionsCompleted);
        assertEquals(0,result.stagedPackagesRemoved);
        assertEquals(PluginInstallTransactionJournal.State.ADMISSION_REVIEW_PENDING,
                coordinator(root).recoverReview(staged.stagingId,store).state);
        assertTrue(staged.fileForHostInstaller().isFile());
        assertTrue(staged.isIntact());
        assertTrue(consents.hasConsent(ID,PUB,VER,staged.sha256));
    }

    @Test public void rollbackCleanupRevalidatesQueueSnapshotWhenStagingRecordDisappears() throws Exception {
        File root=temporary.newFolder("rollback-queue-record-disappears");
        PluginPackageStagingStore store=staging(root);
        PluginPackageStagingStore.StagedPackage staged=stage(root,store);
        PluginInstallReviewCoordinator review=coordinator(root);
        PluginInstallTransactionJournal.Transaction tx=review.beginReview(staged,
                new PluginPackageDescriptor(ID,"org.example.plugin",VER,staged.sha256,staged.sizeBytes),
                record(),PUB,"1.0.0","1.0.0-draft",capabilities());
        PluginInstallTransactionJournal journal=new PluginInstallTransactionJournal(new File(root,"transactions"));
        journal.requestRollback(tx.id);
        journal.completeRollback(tx.id);
        LocalPluginInstallConsentStore consents=
                new LocalPluginInstallConsentStore(new File(root,"consents"));
        File recordFile=new File(new File(root,"staged"),staged.stagingId+".record");
        byte[] originalRecord=java.nio.file.Files.readAllBytes(recordFile.toPath());
        assertTrue(store.hasStagingArtifacts(staged.stagingId));
        assertTrue(recordFile.delete());
        assertTrue(store.hasStagingArtifacts(staged.stagingId));

        try {
            coordinator(root).cancelReviewByTransactionId(tx.id,store,consents);
            fail("Cleanup must revalidate a queue snapshot when its staging record disappears");
        } catch(java.io.IOException expected) {
            assertTrue(expected.getMessage().contains("recovery journal"));
        }
        assertTrue(staged.fileForHostInstaller().isFile());

        java.nio.file.Files.write(recordFile.toPath(),originalRecord);
        assertTrue(coordinator(root).cancelReviewByTransactionId(tx.id,store,consents));
        assertFalse(store.hasStagingArtifacts(staged.stagingId));
    }

    @Test public void rollbackCleanupPreservesMismatchedOrphanRecordUntilItsBindingIsRepaired() throws Exception {
        File root=temporary.newFolder("rollback-mismatched-orphan-record");
        PluginPackageStagingStore store=staging(root);
        PluginPackageStagingStore.StagedPackage staged=stage(root,store);
        PluginInstallReviewCoordinator review=coordinator(root);
        PluginInstallTransactionJournal.Transaction tx=review.beginReview(staged,
                new PluginPackageDescriptor(ID,"org.example.plugin",VER,staged.sha256,staged.sizeBytes),
                record(),PUB,"1.0.0","1.0.0-draft",capabilities());
        PluginInstallTransactionJournal journal=new PluginInstallTransactionJournal(new File(root,"transactions"));
        journal.requestRollback(tx.id);
        journal.completeRollback(tx.id);
        LocalPluginInstallConsentStore consents=
                new LocalPluginInstallConsentStore(new File(root,"consents"));
        File recordFile=new File(new File(root,"staged"),staged.stagingId+".record");
        byte[] originalRecord=java.nio.file.Files.readAllBytes(recordFile.toPath());
        assertTrue(staged.fileForHostInstaller().delete());
        String tampered=new String(originalRecord,StandardCharsets.US_ASCII)
                .replace(staged.sha256,"0000000000000000000000000000000000000000000000000000000000000000");
        java.nio.file.Files.write(recordFile.toPath(),tampered.getBytes(StandardCharsets.US_ASCII));
        assertTrue(store.hasStagingArtifacts(staged.stagingId));

        try {
            coordinator(root).cancelReviewByTransactionId(tx.id,store,consents);
            fail("Cleanup must not remove a mismatched orphan staging record");
        } catch(java.io.IOException expected) {
            assertTrue(expected.getMessage().contains("does not match transaction"));
        }
        assertTrue(recordFile.isFile());
        assertFalse(staged.fileForHostInstaller().exists());

        java.nio.file.Files.write(recordFile.toPath(),originalRecord);
        assertFalse(coordinator(root).cancelReviewByTransactionId(tx.id,store,consents));
        assertFalse(store.hasStagingArtifacts(staged.stagingId));
    }

    @Test public void startupCleanupRepairsOldRollbackOrphanRecordWithoutRevokingNewReviewConsent() throws Exception {
        File root=temporary.newFolder("startup-old-rollback-orphan-record");
        PluginPackageStagingStore store=staging(root);
        PluginInstallReviewCoordinator review=coordinator(root);
        LocalPluginInstallConsentStore consents=
                new LocalPluginInstallConsentStore(new File(root,"consents"));
        PluginPackageStagingStore.StagedPackage oldStage=stage(root,store);
        PluginInstallTransactionJournal.Transaction oldTx=review.beginReview(oldStage,
                new PluginPackageDescriptor(ID,"org.example.plugin",VER,oldStage.sha256,oldStage.sizeBytes),
                record(),PUB,"1.0.0","1.0.0-draft",capabilities());
        consents.recordExplicitConsent(ID,PUB,VER,oldStage.sha256,1234L);
        review.recordExplicitConsent(oldTx.id,oldStage,consents);
        PluginInstallTransactionJournal journal=new PluginInstallTransactionJournal(new File(root,"transactions"));
        journal.requestRollback(oldTx.id);
        journal.completeRollback(oldTx.id);
        assertTrue(oldStage.fileForHostInstaller().delete());
        File oldRecord=new File(new File(root,"staged"),oldStage.stagingId+".record");
        assertTrue(oldRecord.isFile());

        PluginPackageStagingStore.StagedPackage newStage=stage(root,store);
        PluginInstallTransactionJournal.Transaction newTx=review.beginReview(newStage,
                new PluginPackageDescriptor(ID,"org.example.plugin",VER,newStage.sha256,newStage.sizeBytes),
                record(),PUB,"1.0.0","1.0.0-draft",capabilities());
        review.recordExplicitConsent(newTx.id,newStage,consents);

        coordinator(root).recoverInterruptedRollbackCleanup(store);
        PluginInstallReviewCoordinator.StartupReviewRecoveryResult reviewRecovery=
                coordinator(root).recoverInterruptedReviewStates(store,consents);

        assertFalse("Startup rollback recovery must remove only the old transaction's orphan record",
                oldRecord.exists());
        assertTrue(consents.hasConsent(ID,PUB,VER,newStage.sha256));
        assertEquals(PluginInstallTransactionJournal.State.ADMISSION_REVIEW_PENDING,journal.get(newTx.id).state);
        assertTrue(newStage.isIntact());
        assertEquals(1,reviewRecovery.awaitingHostDecision);
    }

    @Test public void startupRollbackCleanupContinuesPastOneDamagedPackageAndRetriesIt() throws Exception {
        File root=temporary.newFolder("startup-rollback-continues-after-damage");
        PluginPackageStagingStore store=staging(root);
        PluginInstallReviewCoordinator review=coordinator(root);
        PluginPackageStagingStore.StagedPackage damaged=stage(root,store,"first-independent-package");
        PluginPackageStagingStore.StagedPackage healthy=stage(root,store,"second-independent-package");
        PluginInstallTransactionJournal journal=new PluginInstallTransactionJournal(new File(root,"transactions"));
        PluginInstallTransactionJournal.Transaction damagedTx=review.beginReview(damaged,
                new PluginPackageDescriptor(ID,"org.example.plugin",VER,damaged.sha256,damaged.sizeBytes),
                record(),PUB,"1.0.0","1.0.0-draft",capabilities());
        PluginInstallTransactionJournal.Transaction healthyTx=review.beginReview(healthy,
                new PluginPackageDescriptor(ID,"org.example.plugin",VER,healthy.sha256,healthy.sizeBytes),
                record(),PUB,"1.0.0","1.0.0-draft",capabilities());
        journal.requestRollback(damagedTx.id);
        journal.requestRollback(healthyTx.id);
        byte[] originalDamagedBytes=java.nio.file.Files.readAllBytes(
                damaged.fileForHostInstaller().toPath());
        java.nio.file.Files.write(damaged.fileForHostInstaller().toPath(),
                "tampered-package".getBytes(StandardCharsets.UTF_8));

        PluginInstallReviewCoordinator.StartupRecoveryResult first=
                coordinator(root).recoverInterruptedRollbackCleanup(store);

        assertEquals("Both durable rollback decisions should complete independently",2,
                first.rollbackTransactionsCompleted);
        assertEquals("The damaged package must be counted as a cleanup failure",1,
                first.cleanupFailures);
        assertEquals("The unrelated intact package should still be removed",1,
                first.stagedPackagesRemoved);
        assertEquals(PluginInstallTransactionJournal.State.ROLLED_BACK,journal.get(damagedTx.id).state);
        assertEquals(PluginInstallTransactionJournal.State.ROLLED_BACK,journal.get(healthyTx.id).state);
        assertTrue("Damaged package bytes must be preserved for investigation",
                damaged.fileForHostInstaller().isFile());
        assertTrue("Damaged package staging record must also be preserved",
                new File(new File(root,"staged"),damaged.stagingId+".record").isFile());
        assertFalse(healthy.fileForHostInstaller().exists());
        assertFalse(new File(new File(root,"staged"),healthy.stagingId+".record").exists());

        java.nio.file.Files.write(damaged.fileForHostInstaller().toPath(),originalDamagedBytes);
        PluginInstallReviewCoordinator.StartupRecoveryResult retry=
                coordinator(root).recoverInterruptedRollbackCleanup(store);
        assertEquals(0,retry.cleanupFailures);
        assertEquals(1,retry.stagedPackagesRemoved);
        assertFalse("Repaired rollback evidence should be safely cleanable on retry",
                store.hasStagingArtifacts(damaged.stagingId));
    }

    @Test public void rollbackCleanupRejectsSymbolicLinkPayloadWithoutTouchingTarget() throws Exception {
        File root=temporary.newFolder("rollback-symlink-payload");
        PluginPackageStagingStore store=staging(root);
        PluginPackageStagingStore.StagedPackage staged=stage(root,store);
        PluginInstallReviewCoordinator review=coordinator(root);
        PluginInstallTransactionJournal.Transaction tx=review.beginReview(staged,
                new PluginPackageDescriptor(ID,"org.example.plugin",VER,staged.sha256,staged.sizeBytes),
                record(),PUB,"1.0.0","1.0.0-draft",capabilities());
        PluginInstallTransactionJournal journal=new PluginInstallTransactionJournal(new File(root,"transactions"));
        journal.requestRollback(tx.id);
        journal.completeRollback(tx.id);
        File target=temporary.newFile("external-payload-target.zip");
        byte[] targetBytes="external-payload-must-survive".getBytes(StandardCharsets.UTF_8);
        try(FileOutputStream out=new FileOutputStream(target)){out.write(targetBytes);}
        File payload=staged.fileForHostInstaller();
        java.nio.file.Files.delete(payload.toPath());
        java.nio.file.Files.createSymbolicLink(payload.toPath(),target.toPath());
        LocalPluginInstallConsentStore consents=
                new LocalPluginInstallConsentStore(new File(root,"consents"));

        try {
            coordinator(root).cancelReviewByTransactionId(tx.id,store,consents);
            fail("Rollback cleanup must reject a symbolic-link payload");
        } catch(java.io.IOException expected) {
            assertTrue(expected.getMessage().contains("link"));
        }

        assertTrue(java.nio.file.Files.isSymbolicLink(payload.toPath()));
        assertArrayEquals(targetBytes,java.nio.file.Files.readAllBytes(target.toPath()));
        assertTrue(new File(new File(root,"staged"),staged.stagingId+".record").isFile());
    }

    @Test public void rollbackCleanupRejectsSymbolicLinkRecordWithoutTouchingTargetOrPayload() throws Exception {
        File root=temporary.newFolder("rollback-symlink-record");
        PluginPackageStagingStore store=staging(root);
        PluginPackageStagingStore.StagedPackage staged=stage(root,store);
        PluginInstallReviewCoordinator review=coordinator(root);
        PluginInstallTransactionJournal.Transaction tx=review.beginReview(staged,
                new PluginPackageDescriptor(ID,"org.example.plugin",VER,staged.sha256,staged.sizeBytes),
                record(),PUB,"1.0.0","1.0.0-draft",capabilities());
        PluginInstallTransactionJournal journal=new PluginInstallTransactionJournal(new File(root,"transactions"));
        journal.requestRollback(tx.id);
        journal.completeRollback(tx.id);
        File target=temporary.newFile("external-record-target");
        byte[] targetBytes="external-record-must-survive".getBytes(StandardCharsets.UTF_8);
        try(FileOutputStream out=new FileOutputStream(target)){out.write(targetBytes);}
        File recordFile=new File(new File(root,"staged"),staged.stagingId+".record");
        java.nio.file.Files.delete(recordFile.toPath());
        java.nio.file.Files.createSymbolicLink(recordFile.toPath(),target.toPath());
        LocalPluginInstallConsentStore consents=
                new LocalPluginInstallConsentStore(new File(root,"consents"));

        try {
            coordinator(root).cancelReviewByTransactionId(tx.id,store,consents);
            fail("Rollback cleanup must reject a symbolic-link staging record");
        } catch(java.io.IOException expected) {
            assertTrue(expected.getMessage().contains("link"));
        }

        assertTrue(java.nio.file.Files.isSymbolicLink(recordFile.toPath()));
        assertArrayEquals(targetBytes,java.nio.file.Files.readAllBytes(target.toPath()));
        assertTrue(staged.fileForHostInstaller().isFile());
        assertArrayEquals("validated-package".getBytes(StandardCharsets.UTF_8),
                java.nio.file.Files.readAllBytes(staged.fileForHostInstaller().toPath()));
    }

    @Test public void rollbackCleanupRejectsMismatchedStagingJournalWithoutDeletingPayload() throws Exception {
        File root=temporary.newFolder("rollback-mismatched-staging-journal");
        PluginPackageStagingStore store=staging(root);
        PluginPackageStagingStore.StagedPackage staged=stage(root);
        PluginInstallReviewCoordinator review=coordinator(root);
        PluginInstallTransactionJournal.Transaction tx=review.beginReview(staged,
                new PluginPackageDescriptor(ID,"org.example.plugin",VER,staged.sha256,staged.sizeBytes),
                record(),PUB,"1.0.0","1.0.0-draft",capabilities());
        review.cancelReview(tx.id, staged);

        File payload=staged.fileForHostInstaller();
        byte[] original=java.nio.file.Files.readAllBytes(payload.toPath());
        File stagingRecord=new File(new File(root,"staged"),staged.stagingId+".record");
        java.nio.file.Files.write(stagingRecord.toPath(),
                ("SYNTAX-STAGE-1\n0000000000000000000000000000000000000000000000000000000000000000\n"+staged.sizeBytes+"\n")
                        .getBytes(StandardCharsets.US_ASCII));

        try {
            coordinator(root).cleanupRolledBackReview(staged.stagingId,store);
            fail("Mismatched staging journal must not authorize payload deletion");
        } catch(java.io.IOException expected) {
            assertTrue(expected.getMessage().contains("does not match transaction"));
        }
        assertTrue(payload.isFile());
        assertArrayEquals(original,java.nio.file.Files.readAllBytes(payload.toPath()));
        assertTrue(stagingRecord.isFile());
    }

    @Test public void revokedConsentCannotBeReportedAsSuccessfulOnPendingReviewRetryOrRecovery() throws Exception {
        File root=temporary.newFolder("revoked-consent-pending-review");
        PluginPackageStagingStore store=staging(root);
        PluginPackageStagingStore.StagedPackage staged=stage(root);
        PluginInstallReviewCoordinator review=coordinator(root);
        PluginInstallTransactionJournal.Transaction preflighted=review.beginReview(staged,
                new PluginPackageDescriptor(ID,"org.example.plugin",VER,staged.sha256,staged.sizeBytes),
                record(),PUB,"1.0.0","1.0.0-draft",capabilities());
        LocalPluginInstallConsentStore consents=
                new LocalPluginInstallConsentStore(new File(root,"consents"));
        consents.recordExplicitConsent(ID,PUB,VER,staged.sha256,1234L);
        PluginInstallTransactionJournal.Transaction pending=
                review.recordExplicitConsent(preflighted.id,staged,consents);
        assertEquals(PluginInstallTransactionJournal.State.ADMISSION_REVIEW_PENDING,pending.state);
        assertTrue(consents.revoke(ID,PUB,VER,staged.sha256));

        try {
            review.recordExplicitConsent(pending.id,staged,consents);
            fail("A pending-review retry must not report success after exact consent was revoked");
        } catch(java.io.IOException expected) {
            assertTrue(expected.getMessage().contains("consent"));
        }
        try {
            coordinator(root).reconcileInterruptedReview(staged.stagingId,store,consents);
            fail("Recovery must revalidate exact consent for an already-pending review");
        } catch(java.io.IOException expected) {
            assertTrue(expected.getMessage().contains("consent"));
        }

        assertEquals(PluginInstallTransactionJournal.State.ADMISSION_REVIEW_PENDING,
                coordinator(root).recoverReview(staged.stagingId,store).state);
        assertFalse(consents.hasConsent(ID,PUB,VER,staged.sha256));
        assertTrue("Revocation must not authorize cleanup of the staged package",staged.isIntact());
    }

    @Test public void revokedConsentCannotAdvanceConsentedJournalDuringRetryOrRecovery() throws Exception {
        File root=temporary.newFolder("revoked-consent-before-admission");
        PluginPackageStagingStore store=staging(root);
        PluginPackageStagingStore.StagedPackage staged=stage(root);
        PluginInstallReviewCoordinator review=coordinator(root);
        PluginInstallTransactionJournal.Transaction preflighted=review.beginReview(staged,
                new PluginPackageDescriptor(ID,"org.example.plugin",VER,staged.sha256,staged.sizeBytes),
                record(),PUB,"1.0.0","1.0.0-draft",capabilities());
        LocalPluginInstallConsentStore consents=
                new LocalPluginInstallConsentStore(new File(root,"consents"));
        consents.recordExplicitConsent(ID,PUB,VER,staged.sha256,1234L);
        new PluginInstallTransactionJournal(new File(root,"transactions"))
                .recordConsent(preflighted.id,consents);
        assertTrue(consents.revoke(ID,PUB,VER,staged.sha256));

        try {
            review.recordExplicitConsent(preflighted.id,staged,consents);
            fail("Revoked exact-package consent must not advance to admission review");
        } catch(java.io.IOException expected) {
            assertTrue(expected.getMessage().contains("consent"));
        }
        try {
            coordinator(root).reconcileInterruptedReview(staged.stagingId,store,consents);
            fail("Recovery must not advance a journal after consent revocation");
        } catch(java.io.IOException expected) {
            assertTrue(expected.getMessage().contains("consent"));
        }

        assertEquals(PluginInstallTransactionJournal.State.CONSENTED,
                coordinator(root).recoverReview(staged.stagingId,store).state);
        assertFalse(consents.hasConsent(ID,PUB,VER,staged.sha256));
        assertTrue("Revocation must not delete or alter staged package bytes",staged.isIntact());
    }
}
