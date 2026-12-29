package com.pearemichael.syntax;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import android.app.Activity;
import android.app.Application;
import android.os.Bundle;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import org.junit.Test;
import org.junit.runner.RunWith;

import java.io.IOException;
import java.lang.reflect.Field;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.HashSet;
import java.util.Set;
import java.util.HashMap;
import java.util.Map;

@RunWith(AndroidJUnit4.class)
public final class InstallerActivityTest {
    private static Map<String, ?> snapshotPreferences(SharedPreferences preferences) {
        return new HashMap<>(preferences.getAll());
    }

    private static void restorePreferences(SharedPreferences preferences, Map<String, ?> snapshot) {
        SharedPreferences.Editor editor = preferences.edit().clear();
        for (Map.Entry<String, ?> entry : snapshot.entrySet()) {
            Object value = entry.getValue();
            String key = entry.getKey();
            if (value instanceof String) editor.putString(key, (String) value);
            else if (value instanceof Long) editor.putLong(key, (Long) value);
            else if (value instanceof Integer) editor.putInt(key, (Integer) value);
            else if (value instanceof Boolean) editor.putBoolean(key, (Boolean) value);
            else if (value instanceof Float) editor.putFloat(key, (Float) value);
            else if (value instanceof Set<?>) {
                Set<String> strings = new HashSet<>();
                for (Object item : (Set<?>) value) {
                    if (item instanceof String) strings.add((String) item);
                }
                editor.putStringSet(key, strings);
            }
        }
        editor.commit();
    }


    private static Activity recreateAndAwait(
            android.app.Instrumentation instrumentation, Context context, Activity oldActivity)
            throws Exception {
        Application application = (Application) context.getApplicationContext();
        CountDownLatch resumed = new CountDownLatch(1);
        java.util.concurrent.atomic.AtomicReference<Activity> replacement =
            new java.util.concurrent.atomic.AtomicReference<>();
        Application.ActivityLifecycleCallbacks callback = new Application.ActivityLifecycleCallbacks() {
            @Override public void onActivityCreated(Activity activity, Bundle state) {
                if (activity instanceof InstallerActivity && activity != oldActivity) {
                    replacement.set(activity);
                }
            }
            @Override public void onActivityStarted(Activity activity) { }
            @Override public void onActivityResumed(Activity activity) {
                if (activity == replacement.get()) resumed.countDown();
            }
            @Override public void onActivityPaused(Activity activity) { }
            @Override public void onActivityStopped(Activity activity) { }
            @Override public void onActivitySaveInstanceState(Activity activity, Bundle state) { }
            @Override public void onActivityDestroyed(Activity activity) { }
        };
        application.registerActivityLifecycleCallbacks(callback);
        try {
            instrumentation.runOnMainSync(oldActivity::recreate);
            assertTrue("Installer recreation should resume a replacement Activity",
                resumed.await(30L, TimeUnit.SECONDS));
            return replacement.get();
        } finally {
            application.unregisterActivityLifecycleCallbacks(callback);
        }
    }

    @Test
    public void dedicatedInstallerDashboardLaunchesWithThemedPanels() throws Exception {
        android.app.Instrumentation instrumentation = InstrumentationRegistry.getInstrumentation();
        Context context = instrumentation.getTargetContext();
        Intent intent = new Intent(context, InstallerActivity.class).addFlags(
            Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        android.app.Instrumentation.ActivityMonitor monitor =
            instrumentation.addMonitor(InstallerActivity.class.getName(), null, false);
        Activity activity = null;
        try {
            instrumentation.runOnMainSync(() -> context.startActivity(intent));
            activity = monitor.waitForActivityWithTimeout(30000L);
            assertNotNull("Installer dashboard should launch", activity);
            Activity launched = activity;
            Set<String> visibleText = new HashSet<>();
            instrumentation.runOnMainSync(() -> collectText(
                launched.findViewById(android.R.id.content), visibleText));
            assertTrue("Dashboard title should be visible", visibleText.contains("INSTALLER & UPDATES"));
            assertTrue("Overview tab should be visible", visibleText.contains("Overview"));
            assertTrue("Package tab should be available", visibleText.contains("Package"));
            assertTrue("Security tab should be available", visibleText.contains("Security"));
            assertTrue("Update check action should be available", visibleText.contains("Check for updates"));

            instrumentation.runOnMainSync(() -> {
                TextView packageTab = findText(launched.findViewById(android.R.id.content), "Package");
                assertNotNull("Package tab should be interactive", packageTab);
                packageTab.performClick();
            });
            visibleText.clear();
            instrumentation.runOnMainSync(() -> collectText(
                launched.findViewById(android.R.id.content), visibleText));
            assertTrue("Package panel should show package identity", visibleText.contains("PACKAGE ID"));
            assertTrue("Package panel should show retained package digest state", visibleText.contains("VERIFIED SHA-256"));
            assertTrue("Package panel should explain final pre-install rechecks",
                visibleText.contains("Final digest, package identity and signer are rechecked before Android confirmation"));

            instrumentation.runOnMainSync(() -> {
                TextView securityTab = findText(launched.findViewById(android.R.id.content), "Security");
                assertNotNull("Security tab should be interactive", securityTab);
                securityTab.performClick();
            });
            visibleText.clear();
            instrumentation.runOnMainSync(() -> collectText(
                launched.findViewById(android.R.id.content), visibleText));
            assertTrue("Security panel should show publisher trust state", visibleText.contains("PUBLISHER TRUST"));
            assertTrue("Security panel should show Android install permission state", visibleText.contains("INSTALL PERMISSION"));
            assertTrue("Security panel should explain that the downloaded APK signer is checked before hand-off",
                visibleText.stream().anyMatch(text ->
                    text.contains("downloaded APK signer is compared with the installed app before hand-off")));
        } finally {
            if (activity != null) instrumentation.runOnMainSync(activity::finish);
            instrumentation.removeMonitor(monitor);
        }
    }

    @Test
    public void verifiedUpdateMetadataIsPersistedBeforeActivityCallback() throws Exception {
        Context context = InstrumentationRegistry.getInstrumentation().getTargetContext();
        java.io.File directory = new java.io.File(context.getCacheDir(), "verified-updates");
        assertTrue("Private verified-update cache should exist", directory.isDirectory() || directory.mkdirs());
        java.io.File archive = new java.io.File(directory, "syntax-update-987654-activitytest.apk");
        try (java.io.FileOutputStream output = new java.io.FileOutputStream(archive)) {
            output.write(new byte[] { 1, 2, 3, 4 });
            output.getFD().sync();
        }
        android.content.SharedPreferences prefs =
            context.getSharedPreferences("syntax.installer.panel", Context.MODE_PRIVATE);
        Map<String, ?> originalPreferences = snapshotPreferences(prefs);
        String digest = "0123456789abcdef0123456789abcdef0123456789abcdef0123456789abcdef";
        try {
            assertTrue("Test preferences should reset", prefs.edit().clear().commit());
            android.net.Uri uri = androidx.core.content.FileProvider.getUriForFile(
                context, context.getPackageName() + ".updates", archive);
            String releaseNotes = "Security fixes\n• Faster updates";
            assertTrue("Verified package metadata should persist synchronously",
                InstallerActivity.persistPendingUpdate(
                    context, uri, 987654L, "0.2.3", digest, releaseNotes));
            assertEquals("URI should be immediately recoverable", uri.toString(),
                prefs.getString("pending.uri", null));
            assertEquals("Sanitized release notes should be retained with the verified package",
                releaseNotes, prefs.getString("pending.releaseNotes", null));
            assertEquals("Version code should be immediately recoverable", 987654L,
                prefs.getLong("pending.versionCode", 0L));
            assertEquals("Version name should be immediately recoverable", "0.2.3",
                prefs.getString("pending.versionName", null));
            assertEquals("Digest should be immediately recoverable", digest,
                prefs.getString("pending.sha256", null));

            android.app.Instrumentation instrumentation = InstrumentationRegistry.getInstrumentation();
            Intent launchIntent = new Intent(context, InstallerActivity.class).addFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            android.app.Instrumentation.ActivityMonitor monitor =
                instrumentation.addMonitor(InstallerActivity.class.getName(), null, false);
            Activity restored = null;
            try {
                instrumentation.runOnMainSync(() -> context.startActivity(launchIntent));
                restored = monitor.waitForActivityWithTimeout(30000L);
                assertNotNull("Installer should reopen with the retained update", restored);
                Activity restoredActivity = restored;
                Set<String> overviewText = new HashSet<>();
                instrumentation.runOnMainSync(() -> collectText(
                    restoredActivity.findViewById(android.R.id.content), overviewText));
                assertTrue("Release notes should survive Activity recreation",
                    overviewText.toString().contains("Security fixes"));
                assertTrue("Release note details should remain visible after reopening",
                    overviewText.toString().contains("Faster updates"));
                instrumentation.runOnMainSync(() -> {
                    TextView packageTab = findText(
                        restoredActivity.findViewById(android.R.id.content), "Package");
                    assertNotNull("Package tab should be available after reopening", packageTab);
                    packageTab.performClick();
                });
                Set<String> restoredText = new HashSet<>();
                instrumentation.runOnMainSync(() -> collectText(
                    restoredActivity.findViewById(android.R.id.content), restoredText));
                assertTrue("Retained version should survive Activity recreation",
                    restoredText.contains("0.2.3 (version code 987654)"));
                assertTrue("Retained digest should survive Activity recreation",
                    restoredText.contains(digest));
            } finally {
                if (restored != null) instrumentation.runOnMainSync(restored::finish);
                instrumentation.removeMonitor(monitor);
            }

            assertFalse("Invalid version must not overwrite recoverable state",
                InstallerActivity.persistPendingUpdate(context, uri, 0L, "0.2.3", digest));
            android.net.Uri untrustedUri = new android.net.Uri.Builder()
                .scheme("content").authority("untrusted.example").appendPath(archive.getName()).build();
            assertFalse("Untrusted FileProvider authority must be rejected",
                InstallerActivity.persistPendingUpdate(context, untrustedUri, 987654L, "0.2.3", digest));
            assertFalse("Malformed digest must be rejected",
                InstallerActivity.persistPendingUpdate(context, uri, 987654L, "0.2.3", "bad-digest"));
            assertEquals("Valid saved URI must survive rejected metadata", uri.toString(),
                prefs.getString("pending.uri", null));
        } finally {
            restorePreferences(prefs, originalPreferences);
            //noinspection ResultOfMethodCallIgnored
            archive.delete();
        }
    }

    @Test
    public void installerRecoversFromWrongTypedRetainedMetadata() throws Exception {
        android.app.Instrumentation instrumentation = InstrumentationRegistry.getInstrumentation();
        Context context = instrumentation.getTargetContext();
        SharedPreferences preferences = context.getSharedPreferences(
            BrowserUpdateInstaller.PENDING_PREFERENCES, Context.MODE_PRIVATE);
        Map<String, ?> original = snapshotPreferences(preferences);
        java.io.File directory = new java.io.File(context.getCacheDir(), "verified-updates");
        assertTrue("Private verified-update cache should exist", directory.isDirectory() || directory.mkdirs());
        java.io.File archive = new java.io.File(directory, "syntax-update-987657-type-recovery.apk");
        try (java.io.FileOutputStream output = new java.io.FileOutputStream(archive)) {
            output.write(new byte[] { 5, 6, 7, 8 });
            output.getFD().sync();
        }

        Activity activity = null;
        android.app.Instrumentation.ActivityMonitor monitor =
            instrumentation.addMonitor(InstallerActivity.class.getName(), null, false);
        String digest = "abcdef0123456789abcdef0123456789abcdef0123456789abcdef0123456789";
        try {
            assertTrue("Corrupt retained metadata should be installed for recovery test",
                preferences.edit().clear()
                    .putInt("pending.uri", 42)
                    .putString("pending.versionCode", "not-a-long")
                    .putBoolean("pending.versionName", true)
                    .putLong("pending.sha256", 123L)
                    .commit());

            Intent intent = new Intent(context, InstallerActivity.class).addFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            instrumentation.runOnMainSync(() -> context.startActivity(intent));
            activity = monitor.waitForActivityWithTimeout(30000L);
            assertNotNull("Installer should launch despite wrong-typed retained metadata", activity);
            assertTrue("Invalid retained metadata should be safely cleared",
                preferences.getAll().isEmpty());

            android.net.Uri uri = androidx.core.content.FileProvider.getUriForFile(
                context, context.getPackageName() + ".updates", archive);
            assertTrue("A new verified package should replace wrong-typed prior values",
                preferences.edit().putInt("pending.uri", 42)
                    .putString("pending.versionCode", "bad")
                    .putBoolean("pending.versionName", false)
                    .putFloat("pending.sha256", 1.5f).commit());
            assertTrue("Persisting valid metadata should not crash on wrong-typed prior values",
                InstallerActivity.persistPendingUpdate(context, uri, 987657L, "0.2.5", digest));
            assertEquals(uri.toString(), preferences.getString("pending.uri", null));
            assertEquals(987657L, preferences.getLong("pending.versionCode", 0L));
            assertEquals("0.2.5", preferences.getString("pending.versionName", null));
            assertEquals(digest, preferences.getString("pending.sha256", null));
        } finally {
            if (activity != null) instrumentation.runOnMainSync(activity::finish);
            instrumentation.removeMonitor(monitor);
            restorePreferences(preferences, original);
            //noinspection ResultOfMethodCallIgnored
            archive.delete();
        }
    }

    @Test
    public void activeDownloadWorkerSurvivesActivityConfigurationRecreation() throws Exception {
        android.app.Instrumentation instrumentation = InstrumentationRegistry.getInstrumentation();
        Context context = instrumentation.getTargetContext();
        java.io.File directory = new java.io.File(context.getCacheDir(), "verified-updates");
        assertTrue("Private verified-update cache should exist", directory.isDirectory() || directory.mkdirs());
        java.io.File previousArchive = new java.io.File(directory, "syntax-update-987655-previous.apk");
        writeTestArchive(previousArchive, new byte[] { 1, 3, 5, 7 });
        SharedPreferences preferences = context.getSharedPreferences(
            BrowserUpdateInstaller.PENDING_PREFERENCES, Context.MODE_PRIVATE);
        Map<String, ?> originalPreferences = snapshotPreferences(preferences);
        String previousDigest = "0123456789abcdef0123456789abcdef0123456789abcdef0123456789abcdef";
        android.net.Uri previousUri = androidx.core.content.FileProvider.getUriForFile(
            context, context.getPackageName() + ".updates", previousArchive);
        android.app.Instrumentation.ActivityMonitor initialMonitor =
            instrumentation.addMonitor(InstallerActivity.class.getName(), null, false);
        Activity initial = null;
        Activity recreated = null;
        CountDownLatch workerEntered = new CountDownLatch(1);
        CountDownLatch allowWorkerToFinish = new CountDownLatch(1);
        try {
            assertTrue("Previous verified package should be available before the replacement download",
                preferences.edit().clear().commit()
                    && InstallerActivity.persistPendingUpdate(
                        context, previousUri, 987655L, "0.2.3", previousDigest));
            Intent intent = new Intent(context, InstallerActivity.class).addFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            instrumentation.runOnMainSync(() -> context.startActivity(intent));
            initial = initialMonitor.waitForActivityWithTimeout(30000L);
            assertNotNull("Installer should launch before lifecycle test", initial);

            BrowserUpdateManifest manifest = new BrowserUpdateManifest(
                BrowserUpdateManifest.EXPECTED_PACKAGE, 987656L, "0.2.4",
                "https://github.com/PeareMichael/Syntax/releases/download/v0.2.4/syntax.apk",
                "0123456789abcdef0123456789abcdef0123456789abcdef0123456789abcdef");
            InstallerActivity.DownloadSession session = new InstallerActivity.DownloadSession(
                context, manifest, (app, update, listener) -> {
                    workerEntered.countDown();
                    listener.onProgress("Lifecycle test download", 37, 37L, 100L);
                    if (!allowWorkerToFinish.await(20L, TimeUnit.SECONDS)) {
                        throw new IOException("Timed out waiting for lifecycle test release.");
                    }
                    throw new IOException("Synthetic lifecycle test completed.");
                });

            Field sessionField = InstallerActivity.class.getDeclaredField("downloadSession");
            sessionField.setAccessible(true);
            sessionField.set(initial, session);
            session.attach((InstallerActivity) initial);
            session.start();
            assertTrue("Download worker should enter its operation",
                workerEntered.await(10L, TimeUnit.SECONDS));

            recreated = recreateAndAwait(instrumentation, context, initial);
            assertNotNull("Installer should be recreated", recreated);
            assertNotSame("Configuration change should create a new Activity", initial, recreated);
            assertSame("Retained download session should be attached to the new Activity",
                session, sessionField.get(recreated));
            assertFalse("Configuration recreation must not cancel the worker",
                session.isCancelRequested());
            assertTrue("The same download worker must remain active after recreation",
                session.isWorkerAlive());

            Set<String> progressText = new HashSet<>();
            Activity progressActivity = recreated;
            instrumentation.runOnMainSync(() -> collectText(
                progressActivity.findViewById(android.R.id.content), progressText));
            assertTrue("Recreated Activity must render the retained worker's current progress",
                progressText.stream().anyMatch(value -> value.contains("Lifecycle test download: 37%")));

            allowWorkerToFinish.countDown();
            long deadline = System.currentTimeMillis() + 10000L;
            while (!session.isFinished() && System.currentTimeMillis() < deadline) {
                Thread.sleep(10L);
            }
            assertTrue("Retained worker should report its completion", session.isFinished());
            assertTrue("Synthetic operation should reach the retained session",
                session.getFailure() instanceof IOException);

            boolean completionRendered = false;
            long renderDeadline = System.currentTimeMillis() + 10000L;
            while (!completionRendered && System.currentTimeMillis() < renderDeadline) {
                Set<String> renderedText = new HashSet<>();
                Activity visibleActivity = recreated;
                instrumentation.runOnMainSync(() -> collectText(
                    visibleActivity.findViewById(android.R.id.content), renderedText));
                for (String value : renderedText) {
                    if (value.contains("Synthetic lifecycle test completed.")) {
                        completionRendered = true;
                        break;
                    }
                }
                if (!completionRendered) Thread.sleep(25L);
            }
            assertTrue("Recreated Activity must render the retained worker's final failure status",
                completionRendered);
            assertTrue("Previous verified package must survive a failed replacement after recreation",
                previousArchive.isFile());
            assertEquals("Previous package URI must remain recoverable after recreation",
                previousUri.toString(), preferences.getString("pending.uri", null));
            assertEquals("Previous package version code must remain recoverable",
                987655L, preferences.getLong("pending.versionCode", 0L));
            assertEquals("Previous package version name must remain recoverable",
                "0.2.3", preferences.getString("pending.versionName", null));
            assertEquals("Previous package digest must remain recoverable",
                previousDigest, preferences.getString("pending.sha256", null));
        } finally {
            allowWorkerToFinish.countDown();
            if (recreated != null) instrumentation.runOnMainSync(recreated::finish);
            if (initial != null && initial != recreated && !initial.isFinishing()) {
                instrumentation.runOnMainSync(initial::finish);
            }
            instrumentation.removeMonitor(initialMonitor);
            restorePreferences(preferences, originalPreferences);
            //noinspection ResultOfMethodCallIgnored
            previousArchive.delete();
        }
    }

    @Test
    public void successfulDownloadSurvivesActivityRecreationAndRendersRetainedPackage() throws Exception {
        android.app.Instrumentation instrumentation = InstrumentationRegistry.getInstrumentation();
        Context context = instrumentation.getTargetContext();
        java.io.File directory = new java.io.File(context.getCacheDir(), "verified-updates");
        assertTrue("Private verified-update cache should exist", directory.isDirectory() || directory.mkdirs());
        java.io.File archive = new java.io.File(directory, "syntax-update-987659-success.apk");
        writeTestArchive(archive, new byte[] { 2, 4, 6, 8 });
        SharedPreferences preferences = context.getSharedPreferences(
            "syntax.installer.panel", Context.MODE_PRIVATE);
        Map<String, ?> originalPreferences = snapshotPreferences(preferences);
        android.net.Uri retainedUri = androidx.core.content.FileProvider.getUriForFile(
            context, context.getPackageName() + ".updates", archive);
        android.app.Instrumentation.ActivityMonitor initialMonitor =
            instrumentation.addMonitor(InstallerActivity.class.getName(), null, false);
        Activity initial = null;
        Activity recreated = null;
        CountDownLatch workerEntered = new CountDownLatch(1);
        CountDownLatch allowWorkerToFinish = new CountDownLatch(1);
        try {
            assertTrue("Test preferences should reset", preferences.edit().clear().commit());
            Intent intent = new Intent(context, InstallerActivity.class).addFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            instrumentation.runOnMainSync(() -> context.startActivity(intent));
            initial = initialMonitor.waitForActivityWithTimeout(30000L);
            assertNotNull("Installer should launch before success lifecycle test", initial);

            BrowserUpdateManifest manifest = new BrowserUpdateManifest(
                BrowserUpdateManifest.EXPECTED_PACKAGE, 987659L, "0.2.5",
                "https://github.com/PeareMichael/Syntax/releases/download/v0.2.5/syntax.apk",
                "0123456789abcdef0123456789abcdef0123456789abcdef0123456789abcdef",
                "## What's new\n- Faster startup\nImproved update recovery.");
            InstallerActivity.DownloadSession session = new InstallerActivity.DownloadSession(
                context, manifest, (app, update, listener) -> {
                    workerEntered.countDown();
                    listener.onProgress("Lifecycle success test", 64, 64L, 100L);
                    if (!allowWorkerToFinish.await(20L, TimeUnit.SECONDS)) {
                        throw new IOException("Timed out waiting for successful lifecycle test release.");
                    }
                    return retainedUri;
                });
            Field sessionField = InstallerActivity.class.getDeclaredField("downloadSession");
            sessionField.setAccessible(true);
            sessionField.set(initial, session);
            session.attach((InstallerActivity) initial);
            session.start();
            assertTrue("Synthetic successful worker should enter its operation",
                workerEntered.await(10L, TimeUnit.SECONDS));

            recreated = recreateAndAwait(instrumentation, context, initial);
            assertNotNull("Installer should be recreated during successful download", recreated);
            assertNotSame("Configuration change should create a new Activity", initial, recreated);
            assertSame("Successful download session should attach to recreated Activity",
                session, sessionField.get(recreated));
            assertFalse("Configuration recreation must not cancel successful worker",
                session.isCancelRequested());
            assertTrue("Successful worker should remain active after recreation", session.isWorkerAlive());

            allowWorkerToFinish.countDown();
            long deadline = System.currentTimeMillis() + 10000L;
            while (!session.isFinished() && System.currentTimeMillis() < deadline) {
                Thread.sleep(10L);
            }
            assertTrue("Successful retained worker should finish", session.isFinished());
            assertTrue("Successful retained worker should not report a failure", session.getFailure() == null);
            assertEquals("Successful worker should retain its verified URI", retainedUri, session.getVerifiedUri());
            assertEquals("Retained URI should be durably persisted", retainedUri.toString(),
                preferences.getString("pending.uri", null));
            assertEquals("Retained version code should be persisted", 987659L,
                preferences.getLong("pending.versionCode", 0L));
            assertEquals("Retained version name should be persisted", "0.2.5",
                preferences.getString("pending.versionName", null));
            assertEquals("Publisher release notes should survive retained-download persistence",
                "What's new\n• Faster startup\nImproved update recovery.",
                preferences.getString("pending.releaseNotes", null));

            boolean completionRendered = false;
            boolean releaseNotesRendered = false;
            long renderDeadline = System.currentTimeMillis() + 10000L;
            while ((!completionRendered || !releaseNotesRendered)
                    && System.currentTimeMillis() < renderDeadline) {
                Set<String> renderedText = new HashSet<>();
                Activity visibleActivity = recreated;
                instrumentation.runOnMainSync(() -> collectText(
                    visibleActivity.findViewById(android.R.id.content), renderedText));
                for (String value : renderedText) {
                    if (value.contains("Update 0.2.5 verified and retained. Ready for Android installation.")) {
                        completionRendered = true;
                    }
                    if (value.contains("What's new\n• Faster startup\nImproved update recovery.")) {
                        releaseNotesRendered = true;
                    }
                }
                if (!completionRendered || !releaseNotesRendered) Thread.sleep(25L);
            }
            assertTrue("Recreated Activity must render successful retained-package status",
                completionRendered);
            assertTrue("Recreated Activity must render release notes after download completion",
                releaseNotesRendered);
        } finally {
            allowWorkerToFinish.countDown();
            if (recreated != null) instrumentation.runOnMainSync(recreated::finish);
            if (initial != null && initial != recreated && !initial.isFinishing()) {
                instrumentation.runOnMainSync(initial::finish);
            }
            instrumentation.removeMonitor(initialMonitor);
            restorePreferences(preferences, originalPreferences);
            //noinspection ResultOfMethodCallIgnored
            archive.delete();
        }
    }

    @Test
    public void cancellationAfterActivityRecreationKeepsPreviousPendingUpdate() throws Exception {
        android.app.Instrumentation instrumentation = InstrumentationRegistry.getInstrumentation();
        Context context = instrumentation.getTargetContext();
        java.io.File directory = new java.io.File(context.getCacheDir(), "verified-updates");
        assertTrue("Private verified-update cache should exist", directory.isDirectory() || directory.mkdirs());
        java.io.File previousArchive = new java.io.File(directory, "syntax-update-987660-previous.apk");
        java.io.File newArchive = new java.io.File(directory, "syntax-update-987661-cancel-recreated.apk");
        writeTestArchive(previousArchive, new byte[] { 1, 3, 5, 7 });
        writeTestArchive(newArchive, new byte[] { 2, 4, 6, 8 });
        SharedPreferences preferences = context.getSharedPreferences(
            "syntax.installer.panel", Context.MODE_PRIVATE);
        Map<String, ?> originalPreferences = snapshotPreferences(preferences);
        String digest = "0123456789abcdef0123456789abcdef0123456789abcdef0123456789abcdef";
        android.net.Uri previousUri = androidx.core.content.FileProvider.getUriForFile(
            context, context.getPackageName() + ".updates", previousArchive);
        android.net.Uri newUri = androidx.core.content.FileProvider.getUriForFile(
            context, context.getPackageName() + ".updates", newArchive);
        android.app.Instrumentation.ActivityMonitor initialMonitor =
            instrumentation.addMonitor(InstallerActivity.class.getName(), null, false);
        Activity initial = null;
        Activity recreated = null;
        CountDownLatch operationEntered = new CountDownLatch(1);
        CountDownLatch allowOperationToReturn = new CountDownLatch(1);
        try {
            assertTrue("Previous verified package should be committed before launch",
                preferences.edit().clear().commit()
                    && InstallerActivity.persistPendingUpdate(
                        context, previousUri, 987660L, "0.2.2", digest));
            Intent intent = new Intent(context, InstallerActivity.class).addFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            instrumentation.runOnMainSync(() -> context.startActivity(intent));
            initial = initialMonitor.waitForActivityWithTimeout(30000L);
            assertNotNull("Installer should launch with the previous retained package", initial);

            BrowserUpdateManifest manifest = new BrowserUpdateManifest(
                BrowserUpdateManifest.EXPECTED_PACKAGE, 987661L, "0.2.3",
                "https://github.com/PeareMichael/Syntax/releases/download/v0.2.3/syntax.apk", digest);
            InstallerActivity.DownloadSession session = new InstallerActivity.DownloadSession(
                context, manifest, (app, update, listener) -> {
                    operationEntered.countDown();
                    listener.onProgress("Cancellation lifecycle test", 52, 52L, 100L);
                    if (!allowOperationToReturn.await(20L, TimeUnit.SECONDS)) {
                        throw new IOException("Timed out waiting to release recreated cancellation test.");
                    }
                    return newUri;
                });
            Field sessionField = InstallerActivity.class.getDeclaredField("downloadSession");
            sessionField.setAccessible(true);
            sessionField.set(initial, session);
            session.attach((InstallerActivity) initial);
            session.start();
            assertTrue("Synthetic worker should reach its pre-persistence gate",
                operationEntered.await(10L, TimeUnit.SECONDS));

            recreated = recreateAndAwait(instrumentation, context, initial);
            assertNotNull("Installer should be recreated while the download is active", recreated);
            assertSame("The active download session should remain attached after recreation",
                session, sessionField.get(recreated));
            assertTrue("The recreated Activity should still expose an active worker", session.isWorkerAlive());
            assertFalse("The worker should not be cancelled before the user cancellation action",
                session.isCancelRequested());

            TextView[] cancelControlReference = new TextView[1];
            Activity cancellationActivity = recreated;
            instrumentation.runOnMainSync(() -> cancelControlReference[0] = findText(
                cancellationActivity.findViewById(android.R.id.content), "Cancel download"));
            TextView cancelControl = cancelControlReference[0];
            assertNotNull("Recreated dashboard should expose its active cancel control", cancelControl);
            int[] cancelControlSize = new int[2];
            long layoutDeadline = System.currentTimeMillis() + 5000L;
            do {
                instrumentation.runOnMainSync(() -> {
                    cancelControlSize[0] = cancelControl.getWidth();
                    cancelControlSize[1] = cancelControl.getHeight();
                });
                if (cancelControlSize[0] > 0 && cancelControlSize[1] > 0) break;
                instrumentation.waitForIdleSync();
                Thread.sleep(25L);
            } while (System.currentTimeMillis() < layoutDeadline);
            instrumentation.runOnMainSync(() -> {
                int minimumTouchTarget = Math.round(
                    48f * context.getResources().getDisplayMetrics().density);
                assertTrue("Active cancel control should be laid out before size acceptance",
                    cancelControlSize[0] > 0 && cancelControlSize[1] > 0);
                assertTrue("Active cancel control should be visible", cancelControl.isShown());
                assertTrue("Active cancel control should be enabled", cancelControl.isEnabled());
                assertTrue("Active cancel control should be clickable", cancelControl.isClickable());
                assertTrue("Active cancel control should be keyboard/accessibility focusable",
                    cancelControl.isFocusable());
                assertTrue("Active cancel control should expose a non-empty accessible name",
                    cancelControl.getText() != null
                        && cancelControl.getText().toString().trim().length() > 0);
                assertTrue("Rendered cancel control should meet the 48dp touch-target height",
                    cancelControl.getHeight() >= minimumTouchTarget);
                assertTrue("Rendered cancel control should meet the 48dp touch-target width",
                    cancelControl.getWidth() >= minimumTouchTarget);
                assertTrue("Cancel control should dispatch its click", cancelControl.performClick());
            });
            assertTrue("Cancellation should be accepted through the recreated dashboard control",
                session.isCancelRequested());
            instrumentation.waitForIdleSync();
            instrumentation.runOnMainSync(() -> {
                View recreatedRoot = cancellationActivity.findViewById(android.R.id.content);
                TextView updatedCancelControl = findText(recreatedRoot, "Cancel download");
                assertNotNull("Recreated dashboard should retain its cancellation control", updatedCancelControl);
                assertFalse("Cancel control should disable after cancellation is accepted",
                    updatedCancelControl.isEnabled());
                TextView cancellationStatus = findText(recreatedRoot, "Cancelling download safely…");
                assertNotNull("Dashboard should announce that cancellation is in progress",
                    cancellationStatus);
            });
            allowOperationToReturn.countDown();
            long deadline = System.currentTimeMillis() + 10000L;
            while (!session.isFinished() && System.currentTimeMillis() < deadline) {
                Thread.sleep(10L);
            }
            assertTrue("Cancelled retained worker should finish", session.isFinished());
            assertTrue("Cancellation before persistence should win", 
                session.getFailure() instanceof InterruptedException);
            assertEquals("Cancelled download must not publish its new URI", null, session.getVerifiedUri());
            assertFalse("Uncommitted new archive should be discarded", newArchive.exists());
            assertTrue("Previous verified package must remain available", previousArchive.isFile());
            assertEquals("Previous URI must remain recoverable", previousUri.toString(),
                preferences.getString("pending.uri", null));
            assertEquals("Previous version code must remain", 987660L,
                preferences.getLong("pending.versionCode", 0L));
            assertEquals("Previous version name must remain", "0.2.2",
                preferences.getString("pending.versionName", null));
            assertEquals("Previous digest must remain", digest,
                preferences.getString("pending.sha256", null));

            boolean cancellationRendered = false;
            long renderDeadline = System.currentTimeMillis() + 10000L;
            while (!cancellationRendered && System.currentTimeMillis() < renderDeadline) {
                Set<String> renderedText = new HashSet<>();
                Activity visibleActivity = recreated;
                instrumentation.runOnMainSync(() -> collectText(
                    visibleActivity.findViewById(android.R.id.content), renderedText));
                for (String value : renderedText) {
                    if (value.contains("Download cancelled. Your previously verified package remains available.")) {
                        cancellationRendered = true;
                        break;
                    }
                }
                if (!cancellationRendered) Thread.sleep(25L);
            }
            assertTrue("Recreated Activity must render cancellation and previous-package recovery status",
                cancellationRendered);
        } finally {
            allowOperationToReturn.countDown();
            if (recreated != null) instrumentation.runOnMainSync(recreated::finish);
            if (initial != null && initial != recreated && !initial.isFinishing()) {
                instrumentation.runOnMainSync(initial::finish);
            }
            instrumentation.removeMonitor(initialMonitor);
            restorePreferences(preferences, originalPreferences);
            //noinspection ResultOfMethodCallIgnored
            previousArchive.delete();
            //noinspection ResultOfMethodCallIgnored
            newArchive.delete();
        }
    }

    @Test
    public void cancellationBeforePersistenceKeepsPreviousPendingUpdate() throws Exception {
        Context context = InstrumentationRegistry.getInstrumentation().getTargetContext();
        java.io.File directory = new java.io.File(context.getCacheDir(), "verified-updates");
        assertTrue("Private verified-update cache should exist", directory.isDirectory() || directory.mkdirs());
        java.io.File previousArchive = new java.io.File(directory, "syntax-update-987650-previous.apk");
        java.io.File newArchive = new java.io.File(directory, "syntax-update-987651-cancel.apk");
        writeTestArchive(previousArchive, new byte[] { 1, 2, 3, 4 });
        writeTestArchive(newArchive, new byte[] { 5, 6, 7, 8 });
        android.content.SharedPreferences prefs =
            context.getSharedPreferences("syntax.installer.panel", Context.MODE_PRIVATE);
        Map<String, ?> originalPreferences = snapshotPreferences(prefs);
        String digest = "0123456789abcdef0123456789abcdef0123456789abcdef0123456789abcdef";
        android.net.Uri previousUri = androidx.core.content.FileProvider.getUriForFile(
            context, context.getPackageName() + ".updates", previousArchive);
        android.net.Uri newUri = androidx.core.content.FileProvider.getUriForFile(
            context, context.getPackageName() + ".updates", newArchive);
        CountDownLatch operationEntered = new CountDownLatch(1);
        CountDownLatch allowOperationToReturn = new CountDownLatch(1);
        try {
            assertTrue("Previous pending state should be established",
                prefs.edit().clear().commit()
                    && InstallerActivity.persistPendingUpdate(context, previousUri, 987650L, "0.2.2", digest));
            BrowserUpdateManifest manifest = new BrowserUpdateManifest(
                BrowserUpdateManifest.EXPECTED_PACKAGE, 987651L, "0.2.3",
                "https://github.com/PeareMichael/Syntax/releases/download/v0.2.3/syntax.apk", digest);
            InstallerActivity.DownloadSession session = new InstallerActivity.DownloadSession(
                context, manifest, (app, update, listener) -> {
                    operationEntered.countDown();
                    if (!allowOperationToReturn.await(10L, TimeUnit.SECONDS)) {
                        throw new IOException("Timed out waiting to release cancellation test.");
                    }
                    return newUri;
                });
            session.start();
            assertTrue("Synthetic verification should reach the pre-persistence gate",
                operationEntered.await(10L, TimeUnit.SECONDS));

            session.requestCancel();
            allowOperationToReturn.countDown();
            long deadline = System.currentTimeMillis() + 10000L;
            while (!session.isFinished() && System.currentTimeMillis() < deadline) {
                Thread.sleep(10L);
            }

            assertTrue("Cancelled worker should finish", session.isFinished());
            assertTrue("Cancellation should win before persistence", session.getFailure() instanceof InterruptedException);
            assertEquals("No new URI should be published", null, session.getVerifiedUri());
            assertFalse("Newly retained package should be discarded", newArchive.exists());
            assertTrue("Previous verified package must remain", previousArchive.isFile());
            assertEquals("Previous URI must remain recoverable", previousUri.toString(),
                prefs.getString("pending.uri", null));
            assertEquals("Previous version code must remain", 987650L,
                prefs.getLong("pending.versionCode", 0L));
            assertEquals("Previous version name must remain", "0.2.2",
                prefs.getString("pending.versionName", null));
            assertEquals("Previous digest must remain", digest,
                prefs.getString("pending.sha256", null));
        } finally {
            allowOperationToReturn.countDown();
            restorePreferences(prefs, originalPreferences);
            //noinspection ResultOfMethodCallIgnored
            previousArchive.delete();
            //noinspection ResultOfMethodCallIgnored
            newArchive.delete();
        }
    }

    @Test
    public void downloadFailureBeforePersistenceKeepsPreviousPendingUpdate() throws Exception {
        Context context = InstrumentationRegistry.getInstrumentation().getTargetContext();
        java.io.File directory = new java.io.File(context.getCacheDir(), "verified-updates");
        assertTrue("Private verified-update cache should exist", directory.isDirectory() || directory.mkdirs());
        java.io.File previousArchive = new java.io.File(directory, "syntax-update-987653-previous.apk");
        writeTestArchive(previousArchive, new byte[] { 2, 4, 6, 8 });
        android.content.SharedPreferences prefs =
            context.getSharedPreferences("syntax.installer.panel", Context.MODE_PRIVATE);
        Map<String, ?> originalPreferences = snapshotPreferences(prefs);
        String digest = "0123456789abcdef0123456789abcdef0123456789abcdef0123456789abcdef";
        android.net.Uri previousUri = androidx.core.content.FileProvider.getUriForFile(
            context, context.getPackageName() + ".updates", previousArchive);
        try {
            assertTrue("Previous pending update should be established",
                prefs.edit().clear().commit()
                    && InstallerActivity.persistPendingUpdate(
                        context, previousUri, 987653L, "0.2.5", digest));
            BrowserUpdateManifest manifest = new BrowserUpdateManifest(
                BrowserUpdateManifest.EXPECTED_PACKAGE, 987654L, "0.2.6",
                "https://github.com/PeareMichael/Syntax/releases/download/v0.2.6/syntax.apk", digest);
            InstallerActivity.DownloadSession session = new InstallerActivity.DownloadSession(
                context, manifest, (app, update, listener) -> {
                    throw new IOException("Synthetic network failure before package verification.");
                });
            session.start();
            long deadline = System.currentTimeMillis() + 10000L;
            while (!session.isFinished() && System.currentTimeMillis() < deadline) {
                Thread.sleep(10L);
            }

            assertTrue("Failed download worker should finish", session.isFinished());
            assertTrue("Download failure should be retained for UI reporting",
                session.getFailure() instanceof IOException);
            assertEquals("Failed operation must not publish a new verified URI",
                null, session.getVerifiedUri());
            assertTrue("Previously verified archive must remain available", previousArchive.isFile());
            assertEquals("Previous URI must remain recoverable", previousUri.toString(),
                prefs.getString("pending.uri", null));
            assertEquals("Previous version code must remain", 987653L,
                prefs.getLong("pending.versionCode", 0L));
            assertEquals("Previous version name must remain", "0.2.5",
                prefs.getString("pending.versionName", null));
            assertEquals("Previous digest must remain", digest,
                prefs.getString("pending.sha256", null));
        } finally {
            restorePreferences(prefs, originalPreferences);
            //noinspection ResultOfMethodCallIgnored
            previousArchive.delete();
        }
    }

    @Test
    public void cancellationAfterPersistenceCommitIsRejected() throws Exception {
        Context context = InstrumentationRegistry.getInstrumentation().getTargetContext();
        java.io.File directory = new java.io.File(context.getCacheDir(), "verified-updates");
        assertTrue("Private verified-update cache should exist", directory.isDirectory() || directory.mkdirs());
        java.io.File archive = new java.io.File(directory, "syntax-update-987652-committed.apk");
        writeTestArchive(archive, new byte[] { 9, 8, 7, 6 });
        android.content.SharedPreferences prefs =
            context.getSharedPreferences("syntax.installer.panel", Context.MODE_PRIVATE);
        Map<String, ?> originalPreferences = snapshotPreferences(prefs);
        String digest = "0123456789abcdef0123456789abcdef0123456789abcdef0123456789abcdef";
        android.net.Uri uri = androidx.core.content.FileProvider.getUriForFile(
            context, context.getPackageName() + ".updates", archive);
        try {
            assertTrue("Test preferences should reset", prefs.edit().clear().commit());
            BrowserUpdateManifest manifest = new BrowserUpdateManifest(
                BrowserUpdateManifest.EXPECTED_PACKAGE, 987652L, "0.2.4",
                "https://github.com/PeareMichael/Syntax/releases/download/v0.2.4/syntax.apk", digest);
            InstallerActivity.DownloadSession session = new InstallerActivity.DownloadSession(
                context, manifest, (app, update, listener) -> uri);
            session.start();
            long deadline = System.currentTimeMillis() + 10000L;
            while (!session.isFinished() && System.currentTimeMillis() < deadline) {
                Thread.sleep(10L);
            }
            assertTrue("Verified worker should finish", session.isFinished());
            assertEquals("Committed URI should be retained", uri, session.getVerifiedUri());
            session.requestCancel();
            assertFalse("A completed commit cannot be retroactively cancelled", session.isCancelRequested());
            assertTrue("Committed package must remain", archive.isFile());
            assertEquals("Committed metadata must remain recoverable", uri.toString(),
                prefs.getString("pending.uri", null));
        } finally {
            restorePreferences(prefs, originalPreferences);
            //noinspection ResultOfMethodCallIgnored
            archive.delete();
        }
    }

    private static void writeTestArchive(java.io.File archive, byte[] bytes) throws IOException {
        try (java.io.FileOutputStream output = new java.io.FileOutputStream(archive)) {
            output.write(bytes);
            output.getFD().sync();
        }
    }

    @Test
    public void retainedPackageFinalVerificationRejectsDigestMismatchAndUntrustedUri() throws Exception {
        Context context = InstrumentationRegistry.getInstrumentation().getTargetContext();
        java.io.File directory = new java.io.File(context.getCacheDir(), "verified-updates");
        assertTrue("Private verified-update cache should exist", directory.isDirectory() || directory.mkdirs());
        java.io.File archive = new java.io.File(directory, "syntax-update-987659-final-check.apk");
        writeTestArchive(archive, new byte[] { 9, 8, 7, 6, 5, 4 });

        try {
            android.net.Uri trusted = androidx.core.content.FileProvider.getUriForFile(
                context, context.getPackageName() + ".updates", archive);
            boolean digestRejected = false;
            try {
                BrowserUpdateInstaller.verifyRetainedUpdate(
                    context, trusted, 987659L, "0.2.6",
                    "0000000000000000000000000000000000000000000000000000000000000000");
            } catch (java.security.GeneralSecurityException expected) {
                digestRejected = true;
            }
            assertTrue("Final installer verification must reject a retained APK whose digest changed",
                digestRejected);
            assertTrue("A rejected retained APK must remain available for explicit recovery or cleanup",
                archive.isFile());

            android.net.Uri untrusted = new android.net.Uri.Builder()
                .scheme("content").authority("untrusted.example")
                .appendPath(archive.getName()).build();
            boolean authorityRejected = false;
            try {
                BrowserUpdateInstaller.verifyRetainedUpdate(
                    context, untrusted, 987659L, "0.2.6",
                    "0000000000000000000000000000000000000000000000000000000000000000");
            } catch (java.security.GeneralSecurityException expected) {
                authorityRejected = true;
            }
            assertTrue("Final installer verification must reject an untrusted FileProvider authority",
                authorityRejected);
        } finally {
            //noinspection ResultOfMethodCallIgnored
            archive.delete();
        }
    }

    @Test
    public void retainedPackageCleanupDeletesOnlyTheExactTrustedPrivateFile() throws Exception {
        Context context = InstrumentationRegistry.getInstrumentation().getTargetContext();
        java.io.File directory = new java.io.File(context.getCacheDir(), "verified-updates");
        assertTrue("Private verified-update cache should exist", directory.isDirectory() || directory.mkdirs());
        java.io.File archive = new java.io.File(directory, "syntax-update-987655-cleanup.apk");
        try (java.io.FileOutputStream output = new java.io.FileOutputStream(archive)) {
            output.write(new byte[] { 5, 6, 7, 8 });
            output.getFD().sync();
        }
        try {
            android.net.Uri trusted = androidx.core.content.FileProvider.getUriForFile(
                context, context.getPackageName() + ".updates", archive);
            android.net.Uri untrusted = new android.net.Uri.Builder()
                .scheme("content").authority("untrusted.example")
                .appendPath(archive.getName()).build();

            BrowserUpdateInstaller.discardRetainedUpdate(context, untrusted);
            assertTrue("Untrusted URI must not delete a private cache file", archive.isFile());

            BrowserUpdateInstaller.discardRetainedUpdate(context, trusted);
            assertFalse("Exact trusted URI should delete its retained package", archive.exists());
        } finally {
            //noinspection ResultOfMethodCallIgnored
            archive.delete();
        }
    }

    @Test
    public void expiredCacheCleanupFailsClosedWhenPendingMetadataIsInvalid() throws Exception {
        Context context = InstrumentationRegistry.getInstrumentation().getTargetContext();
        SharedPreferences preferences = context.getSharedPreferences(
            "syntax.installer.panel", Context.MODE_PRIVATE);
        Map<String, ?> originalPreferences = snapshotPreferences(preferences);
        java.io.File directory = new java.io.File(context.getCacheDir(), "verified-updates");
        assertTrue("Private verified-update cache should exist", directory.isDirectory() || directory.mkdirs());
        java.io.File expired = new java.io.File(directory, "syntax-update-987658-invalid-metadata.apk");
        long expiredAt = System.currentTimeMillis() - 8L * 24L * 60L * 60L * 1000L;
        writeTestArchive(expired, new byte[] { 3, 1, 4, 1 });
        expired.setLastModified(expiredAt);
        try {
            assertTrue("Invalid pending metadata should be stored",
                preferences.edit().putString("pending.uri",
                    "content://untrusted.example/" + expired.getName()).commit());

            BrowserUpdateInstaller.removeExpiredVerifiedUpdates(context, directory);

            assertTrue("Cleanup must preserve candidates when pending metadata exists but cannot be trusted",
                expired.isFile());

            assertTrue("Wrong-typed pending metadata should also be stored",
                preferences.edit().putInt("pending.uri", 42).commit());

            BrowserUpdateInstaller.removeExpiredVerifiedUpdates(context, directory);

            assertTrue("A wrong-typed pending URI must fail closed without deleting candidate archives",
                expired.isFile());
        } finally {
            restorePreferences(preferences, originalPreferences);
            //noinspection ResultOfMethodCallIgnored
            expired.delete();
        }
    }

    @Test
    public void expiredCacheCleanupPreservesCurrentPendingPackage() throws Exception {
        Context context = InstrumentationRegistry.getInstrumentation().getTargetContext();
        SharedPreferences preferences = context.getSharedPreferences(
            "syntax.installer.panel", Context.MODE_PRIVATE);
        Map<String, ?> originalPreferences = snapshotPreferences(preferences);
        java.io.File directory = new java.io.File(context.getCacheDir(), "verified-updates");
        assertTrue("Private verified-update cache should exist", directory.isDirectory() || directory.mkdirs());
        java.io.File pending = new java.io.File(directory, "syntax-update-987656-pending.apk");
        java.io.File expired = new java.io.File(directory, "syntax-update-987657-expired.apk");
        java.io.File unrelated = new java.io.File(directory, "unrelated-cache-note.txt");
        long expiredAt = System.currentTimeMillis() - 8L * 24L * 60L * 60L * 1000L;
        writeTestArchive(pending, new byte[] { 1, 2, 3, 4 });
        writeTestArchive(expired, new byte[] { 5, 6, 7, 8 });
        writeTestArchive(unrelated, new byte[] { 9, 10 });
        pending.setLastModified(expiredAt);
        expired.setLastModified(expiredAt);
        unrelated.setLastModified(expiredAt);
        try {
            android.net.Uri pendingUri = androidx.core.content.FileProvider.getUriForFile(
                context, context.getPackageName() + ".updates", pending);
            assertTrue("Pending package metadata should be saved",
                preferences.edit().putString("pending.uri", pendingUri.toString()).commit());

            BrowserUpdateInstaller.removeExpiredVerifiedUpdates(context, directory);

            assertTrue("Age cleanup must preserve the package referenced by pending metadata",
                pending.isFile());
            assertFalse("Age cleanup should remove unrelated expired update archives",
                expired.exists());
            assertTrue("Cleanup must leave unrelated cache files untouched", unrelated.isFile());
        } finally {
            restorePreferences(preferences, originalPreferences);
            //noinspection ResultOfMethodCallIgnored
            pending.delete();
            //noinspection ResultOfMethodCallIgnored
            expired.delete();
            //noinspection ResultOfMethodCallIgnored
            unrelated.delete();
        }
    }

    private static TextView findText(View view, String expected) {
        if (view == null) return null;
        if (view instanceof TextView && expected.contentEquals(((TextView) view).getText())) {
            return (TextView) view;
        }
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                TextView found = findText(group.getChildAt(i), expected);
                if (found != null) return found;
            }
        }
        return null;
    }

    private static void collectText(View view, Set<String> output) {
        if (view == null) return;
        if (view instanceof TextView) output.add(String.valueOf(((TextView) view).getText()));
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) collectText(group.getChildAt(i), output);
        }
    }
}
