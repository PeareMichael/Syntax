package com.pearemichael.syntax;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class SyntaxAutoUpdateWorkerTest {
    private static BrowserUpdateManifest update() {
        return new BrowserUpdateManifest(
            BrowserUpdateManifest.EXPECTED_PACKAGE,
            9L,
            "0.2.7",
            "https://github.com/PeareMichael/Syntax/releases/download/v0.2.7/syntax.apk",
            "a".repeat(64));
    }

    @Test
    public void retainedUpdateMustMatchVersionCodeNameAndSignedDigest() {
        BrowserUpdateManifest update = update();

        assertTrue(SyntaxAutoUpdateWorker.matchesPendingUpdate(
            9L, "0.2.7", "a".repeat(64), update));
        assertTrue(SyntaxAutoUpdateWorker.matchesPendingUpdate(
            9L, "0.2.7", "A".repeat(64), update));

        assertFalse(SyntaxAutoUpdateWorker.matchesPendingUpdate(
            8L, "0.2.7", "a".repeat(64), update));
        assertFalse(SyntaxAutoUpdateWorker.matchesPendingUpdate(
            9L, "0.2.6", "a".repeat(64), update));
        assertFalse(SyntaxAutoUpdateWorker.matchesPendingUpdate(
            9L, "0.2.7", "b".repeat(64), update));
        assertFalse(SyntaxAutoUpdateWorker.matchesPendingUpdate(
            9L, "0.2.7", null, update));
        assertFalse(SyntaxAutoUpdateWorker.matchesPendingUpdate(
            9L, "0.2.7", "a".repeat(64), null));
    }
}
