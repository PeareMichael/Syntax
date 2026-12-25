package com.pearemichael.syntax;

import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;

import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import org.junit.Test;
import org.junit.runner.RunWith;

@RunWith(AndroidJUnit4.class)
public final class MainActivityTest {
    private static View findByDescription(View view, String expected) {
        if (view == null) return null;
        if (expected.contentEquals(view.getContentDescription())) return view;
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                View found = findByDescription(group.getChildAt(i), expected);
                if (found != null) return found;
            }
        }
        return null;
    }

    @Test public void browserLaunchesWithApprovedAddressBarAndTabControls() throws Exception {
        android.app.Instrumentation instrumentation = InstrumentationRegistry.getInstrumentation();
        Context context = instrumentation.getTargetContext();
        android.app.Instrumentation.ActivityMonitor monitor =
            instrumentation.addMonitor(MainActivity.class.getName(), null, false);
        Activity activity = null;
        try {
            instrumentation.runOnMainSync(() -> context.startActivity(
                new Intent(context, MainActivity.class)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK)));
            activity = monitor.waitForActivityWithTimeout(30000L);
            assertNotNull("Browser activity should launch", activity);

            Activity launched = activity;
            instrumentation.runOnMainSync(() -> {
                View root = launched.findViewById(android.R.id.content);
                assertNotNull("Browser content should exist", root);

                View logo = findByDescription(root, "SYNTAX logo");
                View address = findByDescription(root, "Search or enter website");
                View menu = findByDescription(root, "More browser options");
                View tabs = findByDescription(root, "Show open tabs");
                View newTab = findByDescription(root, "Open a new tab");

                assertNotNull("Purple SYNTAX symbol should be present in the address bar", logo);
                assertTrue("Address/search control should remain editable", address instanceof EditText);
                assertTrue("Three-dot overflow control should remain a button", menu instanceof Button);
                assertTrue("Tab switcher should remain available", tabs instanceof Button);
                assertTrue("New-tab action should remain available", newTab instanceof Button);
            });
        } finally {
            if (activity != null) {
                Activity toFinish = activity;
                instrumentation.runOnMainSync(toFinish::finish);
            }
            instrumentation.removeMonitor(monitor);
        }
    }
}
