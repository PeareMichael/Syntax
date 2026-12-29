package com.pearemichael.syntax.plugin;

import android.content.Context;
import android.content.pm.PackageInfo;
import android.webkit.WebView;
import android.util.Log;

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
    private static String webViewProviderDetails(Context context) {
        PackageInfo provider = WebView.getCurrentWebViewPackage();
        if (provider == null) return "WebView provider: unavailable";
        return "WebView provider: " + provider.packageName
                + " version=" + provider.versionName
                + " versionCode=" + provider.versionCode;
    }

    @Test public void runtimeAdmissionRequiresEveryMandatoryFeatureFromCurrentWebViewProvider()
            throws Exception {
        Context context = InstrumentationRegistry.getInstrumentation().getTargetContext();
        String providerDetails = webViewProviderDetails(context);
        assertTrue("AndroidX JavaScriptSandbox is not supported on this device. " + providerDetails,
                JavaScriptSandbox.isSupported());
        JavaScriptSandbox sandbox = JavaScriptSandbox.createConnectedInstanceAsync(
                context)
                .get(15, TimeUnit.SECONDS);
        try {
            Set<String> features = new HashSet<>();
            String[][] required = {
                    {JavaScriptSandbox.JS_FEATURE_ISOLATE_MAX_HEAP_SIZE, PluginRuntimeFeatureGate.HEAP},
                    {JavaScriptSandbox.JS_FEATURE_ISOLATE_TERMINATION, PluginRuntimeFeatureGate.TERMINATION},
                    {JavaScriptSandbox.JS_FEATURE_MESSAGE_PORTS, PluginRuntimeFeatureGate.MESSAGE_PORTS},
                    {JavaScriptSandbox.JS_FEATURE_PROMISE_RETURN, PluginRuntimeFeatureGate.PROMISE_RETURN}
            };
            Set<String> missing = new HashSet<>();
            StringBuilder featureResults = new StringBuilder();
            for (String[] feature : required) {
                boolean supported = sandbox.isFeatureSupported(feature[0]);
                if (supported) features.add(feature[1]);
                else missing.add(feature[1]);
                if (featureResults.length() > 0) featureResults.append(", ");
                featureResults.append(feature[1]).append("=").append(supported);
            }
            missing.removeAll(features);
            String diagnostic = providerDetails + "; requiredFeatures={" + featureResults
                    + "}; missing=" + missing;
            Log.i("SYNTAX_PMS_CAPABILITIES", diagnostic);
            System.out.println("SYNTAX_PMS_CAPABILITIES " + diagnostic);
            assertEquals("Runtime admission must be fail-closed when the current provider lacks mandatory features. Missing: "
                            + missing + ". " + providerDetails,
                    missing.isEmpty(), PluginRuntimeFeatureGate.supportsAll(features));
            assertFalse("A capability probe must never start plugin code",
                    AndroidXPluginRuntime.isRuntimeActive());
        } finally {
            sandbox.close();
        }
    }
}
