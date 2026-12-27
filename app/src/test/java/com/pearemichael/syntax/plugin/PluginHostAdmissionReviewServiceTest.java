package com.pearemichael.syntax.plugin;

import org.junit.Test;
import static org.junit.Assert.*;

public final class PluginHostAdmissionReviewServiceTest {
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
}
