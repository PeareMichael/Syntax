package com.pearemichael.syntax;

/** Pure selection-index rules shared by browser tab operations and JVM regression tests. */
final class BrowserTabSelection {
    private BrowserTabSelection() {}

    static int normalize(int selectedIndex, int tabCount) {
        if (tabCount <= 0) return -1;
        return Math.max(0, Math.min(selectedIndex, tabCount - 1));
    }

    static int afterClose(int selectedIndex, int closedIndex, int remainingTabCount) {
        if (remainingTabCount <= 0) return -1;
        int next = selectedIndex;
        if (closedIndex < selectedIndex) {
            next--;
        } else if (closedIndex == selectedIndex) {
            next = Math.min(closedIndex, remainingTabCount - 1);
        }
        return normalize(next, remainingTabCount);
    }
}
