package com.pearemichael.syntax;

import static org.junit.Assert.assertEquals;
import org.junit.Test;

public final class BrowserUpdateInstallResultTest {
    @Test public void exactRequestedVersionAndNameConfirmsInstallation() {
        assertEquals(BrowserUpdateInstallResult.Outcome.INSTALLED, BrowserUpdateInstallResult.classify(12L,"1.2.0",12L,"1.2.0"));
    }
    @Test public void higherInstalledVersionSatisfiesPendingUpdate() {
        assertEquals(BrowserUpdateInstallResult.Outcome.NEWER_VERSION_PRESENT, BrowserUpdateInstallResult.classify(12L,"1.2.0",13L,"1.3.0"));
    }
    @Test public void lowerInstalledVersionDoesNotConfirmInstallation() {
        assertEquals(BrowserUpdateInstallResult.Outcome.NOT_INSTALLED, BrowserUpdateInstallResult.classify(12L,"1.2.0",11L,"1.1.0"));
    }
    @Test public void equalVersionCodeWithDifferentNameIsRejected() {
        assertEquals(BrowserUpdateInstallResult.Outcome.VERSION_NAME_MISMATCH, BrowserUpdateInstallResult.classify(12L,"1.2.0",12L,"unexpected"));
    }
    @Test public void invalidOrMissingVersionInformationFailsClosed() {
        assertEquals(BrowserUpdateInstallResult.Outcome.NOT_INSTALLED, BrowserUpdateInstallResult.classify(0L,"1.2.0",12L,"1.2.0"));
        assertEquals(BrowserUpdateInstallResult.Outcome.NOT_INSTALLED, BrowserUpdateInstallResult.classify(12L,null,12L,"1.2.0"));
        assertEquals(BrowserUpdateInstallResult.Outcome.NOT_INSTALLED, BrowserUpdateInstallResult.classify(12L,"1.2.0",-1L,null));
    }
}
