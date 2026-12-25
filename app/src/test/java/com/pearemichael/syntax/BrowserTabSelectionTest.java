package com.pearemichael.syntax;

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
}
