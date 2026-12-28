package com.pearemichael.syntax;

/** Classifies Android installer return state using the package version actually installed. */
public final class BrowserUpdateInstallResult {
    public enum Outcome { INSTALLED, NEWER_VERSION_PRESENT, NOT_INSTALLED, VERSION_NAME_MISMATCH }
    private BrowserUpdateInstallResult() { }
    public static Outcome classify(long expectedVersionCode, String expectedVersionName,
                                   long installedVersionCode, String installedVersionName) {
        if (expectedVersionCode <= 0L || expectedVersionName == null || installedVersionCode < 0L)
            return Outcome.NOT_INSTALLED;
        if (installedVersionCode > expectedVersionCode) return Outcome.NEWER_VERSION_PRESENT;
        if (installedVersionCode < expectedVersionCode) return Outcome.NOT_INSTALLED;
        return expectedVersionName.equals(installedVersionName) ? Outcome.INSTALLED : Outcome.VERSION_NAME_MISMATCH;
    }
}
