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

}
