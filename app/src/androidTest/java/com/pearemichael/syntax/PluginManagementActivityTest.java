package com.pearemichael.syntax;

import static org.junit.Assert.assertFalse;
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

@RunWith(AndroidJUnit4.class)
public final class PluginManagementActivityTest {
    private static boolean containsText(View view, String expected) {
        if (view instanceof TextView && expected.contentEquals(((TextView) view).getText())) return true;
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                if (containsText(group.getChildAt(i), expected)) return true;
            }
        }
        return false;
    }

    @Test public void builtInManagementScreenLaunchesWithBrandedHeading() throws Exception {
        android.app.Instrumentation instrumentation = InstrumentationRegistry.getInstrumentation();
        Context context = instrumentation.getTargetContext();
        android.app.Instrumentation.ActivityMonitor monitor =
            instrumentation.addMonitor(PluginManagementActivity.class.getName(), null, false);
        Activity activity = null;
        try {
            instrumentation.runOnMainSync(() -> context.startActivity(
                new Intent(context, PluginManagementActivity.class)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)));
            activity = monitor.waitForActivityWithTimeout(30000);
            assertNotNull("Plugin management screen should launch", activity);
            final Activity launched = activity;
            instrumentation.runOnMainSync(() -> {
                View root = launched.findViewById(android.R.id.content);
                assertNotNull("Management screen content should exist", root);
                assertTrue("Black/green management heading should be visible",
                    containsText(root, "PLUGIN MANAGEMENT"));
                assertTrue("Return-to-browser control should be visible",
                    containsText(root, "Back to browser"));
            });
        } finally {
            if (activity != null) {
                Activity toFinish = activity;
                instrumentation.runOnMainSync(toFinish::finish);
            }
            instrumentation.removeMonitor(monitor);
        }
    }

    @Test public void openingManagementScreenNeverStartsPluginWithoutExplicitRun() throws Exception {
        android.app.Instrumentation instrumentation = InstrumentationRegistry.getInstrumentation();
        Context context = instrumentation.getTargetContext();
        assertFalse("No plugin runtime should be active before this isolated UI test",
            com.pearemichael.syntax.plugin.AndroidXPluginRuntime.isRuntimeActive());
        assertFalse("An unrelated plugin identity must not be reported active",
            com.pearemichael.syntax.plugin.AndroidXPluginRuntime.isRuntimeActive("synthetic.plugin.not-running"));
        android.app.Instrumentation.ActivityMonitor monitor =
            instrumentation.addMonitor(PluginManagementActivity.class.getName(), null, false);
        Activity activity = null;
        try {
            instrumentation.runOnMainSync(() -> context.startActivity(
                new Intent(context, PluginManagementActivity.class)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)));
            activity = monitor.waitForActivityWithTimeout(30000);
            assertNotNull("Plugin management screen should launch", activity);
            instrumentation.waitForIdleSync();
            assertFalse("Opening PMS must not execute plugin code or create a runtime session",
                com.pearemichael.syntax.plugin.AndroidXPluginRuntime.isRuntimeActive());
            assertFalse("Opening PMS must not mark an unrelated plugin runtime active",
                com.pearemichael.syntax.plugin.AndroidXPluginRuntime.isRuntimeActive("synthetic.plugin.not-running"));
        } finally {
            if (activity != null) {
                Activity toFinish = activity;
                instrumentation.runOnMainSync(toFinish::finish);
            }
            instrumentation.removeMonitor(monitor);
        }
    }
}
