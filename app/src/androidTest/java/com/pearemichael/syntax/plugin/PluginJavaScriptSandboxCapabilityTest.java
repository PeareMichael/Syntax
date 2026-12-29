package com.pearemichael.syntax.plugin;

import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import androidx.javascriptengine.JavaScriptSandbox;

import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.TimeUnit;

import static org.junit.Assert.*;

@RunWith(AndroidJUnit4.class)
public final class PluginJavaScriptSandboxCapabilityTest {
    @Test public void deviceMustExposeEveryMandatoryRuntimeFeatureBeforePluginsCanRun()
            throws Exception {
        assertTrue("AndroidX JavaScriptSandbox is not supported on this device",
                JavaScriptSandbox.isSupported());
        JavaScriptSandbox sandbox = JavaScriptSandbox.createConnectedInstanceAsync(
                InstrumentationRegistry.getInstrumentation().getTargetContext())
                .get(15, TimeUnit.SECONDS);
        try {
            Set<String> features = new HashSet<>();
            String[] required = {
                    JavaScriptSandbox.JS_FEATURE_ISOLATE_MAX_HEAP_SIZE,
                    JavaScriptSandbox.JS_FEATURE_ISOLATE_TERMINATION,
                    JavaScriptSandbox.JS_FEATURE_MESSAGE_PORTS,
                    JavaScriptSandbox.JS_FEATURE_PROMISE_RETURN
            };
            for (String feature : required) {
                if (sandbox.isFeatureSupported(feature)) features.add(feature);
            }
            Set<String> missing = new HashSet<>(Arrays.asList(required));
            missing.removeAll(features);
            assertTrue("Device lacks required memory, termination, message-port or promise feature. Missing: "
                            + missing,
                    PluginRuntimeFeatureGate.supportsAll(features));
        } finally {
            sandbox.close();
        }
    }
}
