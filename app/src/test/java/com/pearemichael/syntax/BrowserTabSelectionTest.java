package com.pearemichael.syntax;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class BrowserTabSelectionTest {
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

    @Test public void invalidSelectionIsClampedToAvailableTabs() {
        assertEquals(1, BrowserTabSelection.normalize(8, 2));
        assertEquals(0, BrowserTabSelection.normalize(-4, 2));
    }

    @Test public void noRemainingTabsHasNoSelection() {
        assertEquals(-1, BrowserTabSelection.afterClose(0, 0, 0));
        assertEquals(-1, BrowserTabSelection.normalize(0, 0));
    }
}
