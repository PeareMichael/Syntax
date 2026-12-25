package com.pearemichael.syntax;

/** Pure rules for recovering verified updates and fencing delayed installer callbacks. */
final class BrowserUpdateHandoffState {
    static final long VERIFIED_UPDATE_MAX_AGE_MS = 30L * 60L * 1000L;

    private BrowserUpdateHandoffState() { }

    static boolean shouldRestoreVerifiedUpdate(long createdAtMillis, long nowMillis) {
        if (createdAtMillis <= 0L || nowMillis < createdAtMillis) return false;
        return nowMillis - createdAtMillis <= VERIFIED_UPDATE_MAX_AGE_MS;
    }

    static boolean hasCompleteVerifiedUpdate(String uri, long versionCode,
            String versionName, long createdAtMillis) {
        return uri != null && !uri.trim().isEmpty() && versionCode > 0L
            && versionName != null && !versionName.trim().isEmpty() && createdAtMillis > 0L;
    }

    static long nextGeneration(long current) {
        return current == Long.MAX_VALUE ? 1L : Math.max(0L, current) + 1L;
    }

    static boolean isCurrentGeneration(long callbackGeneration, long currentGeneration) {
        return callbackGeneration > 0L && callbackGeneration == currentGeneration;
    }
}
