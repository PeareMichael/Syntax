package com.pearemichael.syntax;

/** Small, Android-independent state rules for the user-confirmed update installer flow. */
final class BrowserUpdateInstallState {
    enum Outcome { WAITING, INSTALLED, CANCELLED, NOT_INSTALLED }

    static final long RESULT_TIMEOUT_MS = 10L * 60L * 1000L;
    static final long CANCEL_SETTLE_MS = 5L * 1000L;

    private BrowserUpdateInstallState() { }

    static Outcome evaluate(long expectedVersion, long installedVersion,
                            boolean installerReturned, int installerResult,
                            long handoffTimeMillis, long nowMillis) {
        if (expectedVersion <= 0L || handoffTimeMillis <= 0L) return Outcome.WAITING;
        if (installedVersion >= expectedVersion) return Outcome.INSTALLED;
        if (!installerReturned) {
            return nowMillis - handoffTimeMillis >= RESULT_TIMEOUT_MS
                ? Outcome.NOT_INSTALLED : Outcome.WAITING;
        }
        if (installerResult == 0) {
            return nowMillis - handoffTimeMillis >= CANCEL_SETTLE_MS
                ? Outcome.CANCELLED : Outcome.WAITING; // Activity.RESULT_CANCELED
        }
        return nowMillis - handoffTimeMillis >= RESULT_TIMEOUT_MS
            ? Outcome.NOT_INSTALLED : Outcome.WAITING;
    }
}
