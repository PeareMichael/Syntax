package com.pearemichael.syntax;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.HashMap;
import java.util.Map;

/** Focused source-level acceptance for the default installer dashboard controls. */
@RunWith(AndroidJUnit4.class)
public final class InstallerDashboardAcceptanceTest {
    @Test
    public void dashboardExposesSafeInitialActionsAndDisablesUnavailableOperations() throws Exception {
        android.app.Instrumentation instrumentation = InstrumentationRegistry.getInstrumentation();
        Context context = instrumentation.getTargetContext();
        SharedPreferences preferences = context.getSharedPreferences(
            BrowserUpdateInstaller.PENDING_PREFERENCES, Context.MODE_PRIVATE);
        Map<String, ?> original = new HashMap<>(preferences.getAll());
        Activity activity = null;
        android.app.Instrumentation.ActivityMonitor monitor =
            instrumentation.addMonitor(InstallerActivity.class.getName(), null, false);
        try {
            assertTrue("Installer test state should reset", preferences.edit().clear().commit());
            Intent intent = new Intent(context, InstallerActivity.class).addFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            instrumentation.runOnMainSync(() -> context.startActivity(intent));
            activity = monitor.waitForActivityWithTimeout(30000L);
            assertNotNull("Installer dashboard should launch", activity);
            instrumentation.waitForIdleSync();

            Activity dashboard = activity;
            java.util.concurrent.CountDownLatch securityPanelLaidOut =
                new java.util.concurrent.CountDownLatch(1);
            java.util.concurrent.atomic.AtomicReference<Throwable> securityPanelFailure =
                new java.util.concurrent.atomic.AtomicReference<>();
            instrumentation.runOnMainSync(() -> {
                View root = dashboard.findViewById(android.R.id.content);
                Button check = findButton(root, "Check for updates");
                Button download = findButton(root, "Download and verify update");
                Button install = findButton(root, "Install verified update");
                Button retry = findButton(root, "Retry installation");
                Button cancel = findButton(root, "Cancel download");
                assertNotNull("Update discovery action should be present", check);
                assertNotNull("Download action should be present", download);
                assertNotNull("Install action should be present", install);
                assertNotNull("Retry action should be present", retry);
                assertNotNull("Cancellation control should be present in the layout", cancel);
                assertAccessibleInstallerControl(check, "Check for updates", true);
                assertAccessibleInstallerControl(download, "Download and verify update", false);
                assertAccessibleInstallerControl(install, "Install verified update", false);
                assertAccessibleInstallerControl(retry, "Retry installation", false);
                assertMinimumTouchTarget(context, check, "Check for updates");
                assertMinimumTouchTarget(context, download, "Download and verify update");
                assertMinimumTouchTarget(context, install, "Install verified update");
                assertMinimumTouchTarget(context, retry, "Retry installation");
                assertMinimumTouchTarget(context, cancel, "Cancel download");

                assertTrue("Update discovery should be available when idle", check.isEnabled());
                assertFalse("Download must remain disabled until a signed update is selected",
                    download.isEnabled());
                assertFalse("Install must remain disabled until a package is verified and retained",
                    install.isEnabled());
                assertFalse("Retry must remain disabled until a verified package is retained",
                    retry.isEnabled());
                assertTrue("Available update-check action should remain fully emphasized",
                    check.getAlpha() >= 0.99f);
                assertTrue("Unavailable download action should be visibly de-emphasized",
                    download.getAlpha() <= 0.5f);
                assertTrue("Unavailable install action should be visibly de-emphasized",
                    install.getAlpha() <= 0.5f);
                assertTrue("Unavailable retry action should be visibly de-emphasized",
                    retry.getAlpha() <= 0.5f);
                assertEquals("Cancel must stay hidden when no download is active",
                    View.GONE, cancel.getVisibility());

                Button back = findButtonByDescription(root, "Back to browser");
                assertNotNull("Dashboard should provide an accessible return-to-browser control", back);
                assertAccessibleInstallerControl(back, "Back to browser", true);
                assertMinimumTouchTarget(context, back, "Back to browser");

                View progress = findViewByDescription(root, "Update download progress");
                assertNotNull("Download progress should expose an accessible description", progress);
                assertEquals("Idle progress should remain hidden", View.GONE, progress.getVisibility());
                assertNotNull("Download status should announce updates politely to accessibility services",
                    findViewWithLiveRegion(root, View.ACCESSIBILITY_LIVE_REGION_POLITE));

                Button overviewTab = findButtonByDescription(root, "Overview tab, selected");
                Button packageTab = findButtonByDescription(root, "Package tab, not selected");
                Button securityTab = findButtonByDescription(root, "Security tab, not selected");
                assertNotNull("Overview tab should expose its selected state", overviewTab);
                assertNotNull("Package tab should expose its unselected state", packageTab);
                assertNotNull("Security tab should expose its unselected state", securityTab);
                assertMinimumTouchTarget(context, overviewTab, "Overview tab");
                assertMinimumTouchTarget(context, packageTab, "Package tab");
                assertMinimumTouchTarget(context, securityTab, "Security tab");
                assertAccessibleInstallerControl(overviewTab, "Overview tab", true);
                assertAccessibleInstallerControl(packageTab, "Package tab", true);
                assertAccessibleInstallerControl(securityTab, "Security tab", true);
                assertTrue("Overview should be the selected panel initially", overviewTab.isSelected());
                assertFalse("Package should not be selected initially", packageTab.isSelected());
                assertFalse("Security should not be selected initially", securityTab.isSelected());

                assertTrue("Package tab should be actionable", packageTab.performClick());
                Button selectedPackage = findButtonByDescription(
                    dashboard.findViewById(android.R.id.content), "Package tab, selected");
                assertNotNull("Selected tab announcement should update after navigation", selectedPackage);
                assertTrue("Package tab should expose selected state after navigation", selectedPackage.isSelected());

                View packageRoot = dashboard.findViewById(android.R.id.content);
                assertTextPresent(packageRoot, "PACKAGE ID");
                assertTextPresent(packageRoot, "VERIFIED SHA-256");
                assertTextPresent(packageRoot, "DOWNLOAD / VERIFICATION");

                Button unselectedSecurity = findButtonByDescription(
                    packageRoot, "Security tab, not selected");
                assertNotNull("Security tab should remain available from Package", unselectedSecurity);
                assertTrue("Security tab should be actionable", unselectedSecurity.performClick());
                dashboard.getWindow().getDecorView().post(() -> {
                    try {
                View securityRoot = dashboard.findViewById(android.R.id.content);
                Button selectedSecurity = findButtonByDescription(
                    securityRoot, "Security tab, selected");
                assertNotNull("Security tab should announce its selected state", selectedSecurity);
                assertTrue("Security tab should expose selected state", selectedSecurity.isSelected());
                assertTextPresent(securityRoot, "PUBLISHER TRUST");
                assertTextPresent(securityRoot, "APK INTEGRITY");
                assertTextPresent(securityRoot, "PACKAGE IDENTITY");
                assertTextPresent(securityRoot, "SIGNING IDENTITY");
                assertTextPresent(securityRoot, "INSTALL PERMISSION");
                assertTextPresent(securityRoot, "FINAL INSTALLATION");

                Button backToOverview = findButton(securityRoot, "Back to overview");
                assertNotNull("Security panel should provide a return path", backToOverview);
                assertAccessibleInstallerControl(backToOverview, "Back to overview", true);
                assertMinimumTouchTarget(context, backToOverview, "Back to overview");
                assertTrue("Security panel should return to Overview", backToOverview.performClick());
                Button restoredOverview = findButtonByDescription(
                    dashboard.findViewById(android.R.id.content), "Overview tab, selected");
                assertNotNull("Overview selection should be restored after returning", restoredOverview);
                assertTrue("Overview should be selected after returning", restoredOverview.isSelected());
                    } catch (Throwable failure) {
                        securityPanelFailure.set(failure);
                    } finally {
                        securityPanelLaidOut.countDown();
                    }
                });
            });
            assertTrue("Security panel should finish layout before touch-target checks",
                securityPanelLaidOut.await(10L, java.util.concurrent.TimeUnit.SECONDS));
            if (securityPanelFailure.get() != null) {
                throw new AssertionError("Installer security panel acceptance failed",
                    securityPanelFailure.get());
            }
        } finally {
            if (activity != null) {
                Activity closing = activity;
                instrumentation.runOnMainSync(closing::finish);
            }
            instrumentation.removeMonitor(monitor);
            SharedPreferences.Editor restore = preferences.edit().clear();
            for (Map.Entry<String, ?> entry : original.entrySet()) {
                Object value = entry.getValue();
                String key = entry.getKey();
                if (value instanceof String) restore.putString(key, (String) value);
                else if (value instanceof Long) restore.putLong(key, (Long) value);
                else if (value instanceof Integer) restore.putInt(key, (Integer) value);
                else if (value instanceof Boolean) restore.putBoolean(key, (Boolean) value);
                else if (value instanceof Float) restore.putFloat(key, (Float) value);
                else if (value instanceof java.util.Set<?>) {
                    java.util.Set<String> values = new java.util.HashSet<>();
                    for (Object item : (java.util.Set<?>) value) {
                        if (item instanceof String) values.add((String) item);
                    }
                    restore.putStringSet(key, values);
                }
            }
            assertTrue("Original installer preferences should be restored", restore.commit());
        }
    }

    private static void assertTextPresent(View view, String expected) {
        assertTrue("Expected installer panel text: " + expected, containsText(view, expected));
    }

    private static boolean containsText(View view, String expected) {
        if (view == null) return false;
        if (view instanceof TextView
            && expected.contentEquals(((TextView) view).getText())) return true;
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                if (containsText(group.getChildAt(i), expected)) return true;
            }
        }
        return false;
    }

    private static void assertAccessibleInstallerControl(View view, String label, boolean enabled) {
        assertNotNull(label + " should expose a view", view);
        assertTrue(label + " should be visible", view.isShown());
        assertEquals(label + " enabled state should match the expected dashboard state",
            enabled, view.isEnabled());
        assertTrue(label + " should be focusable", view.isFocusable());
        if (enabled) assertTrue(label + " should be clickable", view.isClickable());
        CharSequence description = view.getContentDescription();
        CharSequence visibleText = view instanceof TextView
            ? ((TextView) view).getText() : null;
        boolean hasAccessibleName = description != null && description.toString().trim().length() > 0;
        hasAccessibleName |= visibleText != null && visibleText.toString().trim().length() > 0;
        assertTrue(label + " should expose a non-empty accessible name", hasAccessibleName);
    }

    private static void assertMinimumTouchTarget(Context context, View view, String label) {
        assertNotNull(label + " should have layout parameters", view.getLayoutParams());
        int minimum = Math.round(48f * context.getResources().getDisplayMetrics().density);
        int configuredHeight = view.getLayoutParams().height;
        int configuredWidth = view.getLayoutParams().width;
        int actualWidth = configuredWidth > 0 ? configuredWidth
            : configuredWidth == ViewGroup.LayoutParams.MATCH_PARENT && view.getParent() instanceof View
                ? ((View) view.getParent()).getMeasuredWidth() : view.getMeasuredWidth();
        assertTrue(label + " should provide at least a 48dp touch-target height",
            configuredHeight >= minimum);
        assertTrue(label + " should provide at least a 48dp touch-target width",
            actualWidth >= minimum);
    }

    private static View findViewByDescription(View view, String expected) {
        if (view == null) return null;
        CharSequence description = view.getContentDescription();
        if (description != null && expected.contentEquals(description)) return view;
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                View found = findViewByDescription(group.getChildAt(i), expected);
                if (found != null) return found;
            }
        }
        return null;
    }

    private static View findViewWithLiveRegion(View view, int liveRegion) {
        if (view == null) return null;
        if (view.getAccessibilityLiveRegion() == liveRegion) return view;
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                View found = findViewWithLiveRegion(group.getChildAt(i), liveRegion);
                if (found != null) return found;
            }
        }
        return null;
    }

    private static Button findButton(View view, String expected) {
        if (view == null) return null;
        if (view instanceof Button && expected.contentEquals(((Button) view).getText())) {
            return (Button) view;
        }
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                Button found = findButton(group.getChildAt(i), expected);
                if (found != null) return found;
            }
        }
        return null;
    }

    private static Button findButtonByDescription(View view, String expected) {
        if (view == null) return null;
        CharSequence description = view.getContentDescription();
        if (view instanceof Button && description != null && expected.contentEquals(description)) {
            return (Button) view;
        }
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                Button found = findButtonByDescription(group.getChildAt(i), expected);
                if (found != null) return found;
            }
        }
        return null;
    }
}
