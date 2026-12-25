package com.pearemichael.syntax;

/** Deterministic bounds guard shared by tab UI and regression tests. */
final class BrowserTabSelection {
    private BrowserTabSelection() { }
    static boolean isValidIndex(int index, int tabCount) {
        return tabCount > 0 && index >= 0 && index < tabCount;
    }
}
