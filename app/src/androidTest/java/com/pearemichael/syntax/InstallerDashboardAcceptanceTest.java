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

            Activity dashboard = activity;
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

                assertTrue("Update discovery should be available when idle", check.isEnabled());
                assertFalse("Download must remain disabled until a signed update is selected",
                    download.isEnabled());
                assertFalse("Install must remain disabled until a package is verified and retained",
                    install.isEnabled());
                assertFalse("Retry must remain disabled until a verified package is retained",
                    retry.isEnabled());
                assertEquals("Cancel must stay hidden when no download is active",
                    View.GONE, cancel.getVisibility());

                Button back = findButtonByDescription(root, "Back to browser");
                assertNotNull("Dashboard should provide an accessible return-to-browser control", back);
            });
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
        if (view instanceof Button && expected.contentEquals(view.getContentDescription())) {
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
