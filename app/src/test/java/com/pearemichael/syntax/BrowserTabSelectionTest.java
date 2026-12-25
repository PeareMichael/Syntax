package com.pearemichael.syntax;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class BrowserTabSelectionTest {
    @Test public void firstAndLastExistingTabsAreSelectable() {
        assertTrue(BrowserTabSelection.isValidIndex(0, 3));
        assertTrue(BrowserTabSelection.isValidIndex(2, 3));
    }

    @Test public void outOfRangeOrEmptyTabSelectionIsRejected() {
        assertFalse(BrowserTabSelection.isValidIndex(-1, 3));
        assertFalse(BrowserTabSelection.isValidIndex(3, 3));
        assertFalse(BrowserTabSelection.isValidIndex(0, 0));
    }

    @Test public void closingTabBeforeSelectionMovesSelectionLeft() {
        assertEquals(1, BrowserTabSelection.afterClose(2, 0, 2));
    }

    @Test public void closingSelectedMiddleTabSelectsNextTabAtSameIndex() {
        assertEquals(1, BrowserTabSelection.afterClose(1, 1, 2));
    }

    @Test public void closingSelectedLastTabSelectsNewLastTab() {
        assertEquals(1, BrowserTabSelection.afterClose(2, 2, 2));
    }

    @Test public void closingTabAfterSelectionKeepsSelection() {
        assertEquals(0, BrowserTabSelection.afterClose(0, 2, 2));
    }

    @Test public void noRemainingTabsHasNoSelection() {
        assertEquals(-1, BrowserTabSelection.afterClose(0, 0, 0));
        assertEquals(-1, BrowserTabSelection.normalize(0, 0));
    }

    @Test public void restoredSelectionIsClampedToAvailableTabs() {
        assertEquals(1, BrowserTabSelection.normalize(8, 2));
        assertEquals(0, BrowserTabSelection.normalize(-4, 2));
    }
}
