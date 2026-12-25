package com.pearemichael.syntax;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public final class BrowserUpdateInstallerPolicyTest {
    @Test
    public void acceptsGeneratedPrivateCacheFilenames() {
        assertTrue(BrowserUpdateInstaller.isSafeRetainedFilename("syntax-update-42-a1b2c.apk"));
        assertTrue(BrowserUpdateInstaller.isSafeRetainedFilename("syntax-update-42-ABCDE.apk"));
        assertTrue(BrowserUpdateInstaller.isSafeRetainedFilename("syntax-update-42-a_b-c.apk"));
    }

    @Test
    public void rejectsUnsafeOrUnexpectedCacheFilenames() {
        assertFalse(BrowserUpdateInstaller.isSafeRetainedFilename(null));
        assertFalse(BrowserUpdateInstaller.isSafeRetainedFilename("../syntax-update-42-a1b2c.apk"));
        assertFalse(BrowserUpdateInstaller.isSafeRetainedFilename("syntax-update-42-../escape.apk"));
        assertFalse(BrowserUpdateInstaller.isSafeRetainedFilename("syntax-update-x-a1b2c.apk"));
        assertFalse(BrowserUpdateInstaller.isSafeRetainedFilename("other-update-42-a1b2c.apk"));
        assertFalse(BrowserUpdateInstaller.isSafeRetainedFilename("syntax-update-42-a1b2c.apk/extra"));
        assertFalse(BrowserUpdateInstaller.isSafeRetainedFilename("syntax-update-42-a1b2c .apk"));
    }
}
