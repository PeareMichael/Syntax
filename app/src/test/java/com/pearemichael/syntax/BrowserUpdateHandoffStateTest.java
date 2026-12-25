package com.pearemichael.syntax;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class BrowserUpdateHandoffStateTest {
    @Test public void verifiedUpdateCanBeRestoredWithinRecoveryWindow() {
        long created = 10_000L;
        assertTrue(BrowserUpdateHandoffState.shouldRestoreVerifiedUpdate(created, created));
        assertTrue(BrowserUpdateHandoffState.shouldRestoreVerifiedUpdate(created,
            created + BrowserUpdateHandoffState.VERIFIED_UPDATE_MAX_AGE_MS));
    }

    @Test public void staleOrInvalidVerifiedUpdateIsNotRestored() {
        long created = 10_000L;
        assertFalse(BrowserUpdateHandoffState.shouldRestoreVerifiedUpdate(created,
            created + BrowserUpdateHandoffState.VERIFIED_UPDATE_MAX_AGE_MS + 1L));
        assertFalse(BrowserUpdateHandoffState.shouldRestoreVerifiedUpdate(0L, created));
        assertFalse(BrowserUpdateHandoffState.shouldRestoreVerifiedUpdate(created, created - 1L));
    }

    @Test public void incompleteVerifiedUpdateMetadataIsRejected() {
        assertTrue(BrowserUpdateHandoffState.hasCompleteVerifiedUpdate("content://updates/1", 4L, "4.0", 100L));
        assertFalse(BrowserUpdateHandoffState.hasCompleteVerifiedUpdate(null, 4L, "4.0", 100L));
        assertFalse(BrowserUpdateHandoffState.hasCompleteVerifiedUpdate("content://updates/1", 0L, "4.0", 100L));
        assertFalse(BrowserUpdateHandoffState.hasCompleteVerifiedUpdate("content://updates/1", 4L, " ", 100L));
        assertFalse(BrowserUpdateHandoffState.hasCompleteVerifiedUpdate("content://updates/1", 4L, "4.0", 0L));
    }

    @Test public void handoffGenerationAdvancesAndWrapsSafely() {
        assertEquals(8L, BrowserUpdateHandoffState.nextGeneration(7L));
        assertEquals(1L, BrowserUpdateHandoffState.nextGeneration(Long.MAX_VALUE));
    }

    @Test public void staleDelayedCallbackCannotMatchNewHandoff() {
        long oldGeneration = 12L;
        long newGeneration = BrowserUpdateHandoffState.nextGeneration(oldGeneration);
        assertTrue(BrowserUpdateHandoffState.isCurrentGeneration(newGeneration, newGeneration));
        assertFalse(BrowserUpdateHandoffState.isCurrentGeneration(oldGeneration, newGeneration));
        assertFalse(BrowserUpdateHandoffState.isCurrentGeneration(0L, 0L));
    }
}
