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
        byte[] bytes="validated-package".getBytes(StandardCharsets.UTF_8);
        File source=new File(root,"source.zip");
        try(FileOutputStream out=new FileOutputStream(source)){out.write(bytes);}
        return staging(root).stage(source,new PluginPackageDescriptor(ID,"org.example.plugin",VER,hash(bytes),bytes.length));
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
}
