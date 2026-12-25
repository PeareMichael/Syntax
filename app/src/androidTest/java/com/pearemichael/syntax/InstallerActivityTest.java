package com.pearemichael.syntax;

import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.HashSet;
import java.util.Set;

@RunWith(AndroidJUnit4.class)
public final class InstallerActivityTest {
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
        } finally {
            if (activity != null) instrumentation.runOnMainSync(activity::finish);
            instrumentation.removeMonitor(monitor);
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
