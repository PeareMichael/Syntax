package com.pearemichael.syntax;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import android.app.Activity;
import android.app.ActivityManager;
import android.app.Instrumentation;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageInfo;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.webkit.CookieManager;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.widget.Button;
import android.widget.EditText;

import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

@RunWith(AndroidJUnit4.class)
public final class BrowserEngineSmokeTest {

    private static void awaitTitle(Instrumentation instrumentation,
                                   WebView webView, String expected) throws Exception {
        long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(20);
        AtomicReference<String> observed = new AtomicReference<>();
        while (System.nanoTime() < deadline) {
            instrumentation.runOnMainSync(() -> observed.set(webView.getTitle()));
            if (expected.equals(observed.get())) return;
            Thread.sleep(100);
        }
        assertEquals("WebView should finish rendering the expected page", expected, observed.get());
    }

    @Test
    public void appWebViewUsesRestrictedSettingsAndRendersLocalPage() throws Exception {
        Instrumentation instrumentation = InstrumentationRegistry.getInstrumentation();
        Context context = instrumentation.getTargetContext();
        Intent intent = new Intent(context, MainActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        Activity activity = instrumentation.startActivitySync(intent);
        try {
            AtomicReference<WebView> webViewReference = new AtomicReference<>();
            AtomicReference<Throwable> mainThreadFailure = new AtomicReference<>();
            instrumentation.runOnMainSync(() -> {
                try {
                    if (Build.VERSION.SDK_INT >= 35) {
                        ViewGroup content = activity.findViewById(android.R.id.content);
                        View root = content.getChildAt(0);
                        assertNotNull("Browser root must be present", root);
                        android.view.WindowInsets insets = root.getRootWindowInsets();
                        assertNotNull("Root window insets must be dispatched", insets);
                        float density = activity.getResources().getDisplayMetrics().density;
                        int baseTop = Math.round(8 * density);
                        int baseBottom = Math.round(4 * density);
                        android.graphics.Insets systemBars = insets.getInsets(
                            android.view.WindowInsets.Type.systemBars());
                        assertTrue("Content must be padded below the status bar",
                            root.getPaddingTop() >= baseTop + systemBars.top);
                        assertTrue("Content must be padded above the navigation bar",
                            root.getPaddingBottom() >= baseBottom + systemBars.bottom);
                        assertTrue("Content must respect the left system-bar inset",
                            root.getPaddingLeft() >= Math.round(10 * density) + systemBars.left);
                        assertTrue("Content must respect the right system-bar inset",
                            root.getPaddingRight() >= Math.round(10 * density) + systemBars.right);
                    }

                    WebView webView = activity.findViewById(R.id.browser_view);
                    assertNotNull("Browser WebView must be present", webView);
                    webViewReference.set(webView);

                    instrumentation.waitForIdleSync();
                    int[] navigationHeights = new int[4];
                    navigationHeights[0] = activity.findViewById(R.id.browser_back).getHeight();
                    navigationHeights[1] = activity.findViewById(R.id.browser_forward).getHeight();
                    navigationHeights[2] = activity.findViewById(R.id.browser_reload).getHeight();
                    navigationHeights[3] = activity.findViewById(R.id.browser_home).getHeight();
                    int minimumTouchTarget = Math.round(48 * activity.getResources()
                        .getDisplayMetrics().density);
                    for (int height : navigationHeights) {
                        assertTrue("Browser navigation controls must meet the 48dp touch target",
                            height >= minimumTouchTarget);
                    }

                    // WebView, WebSettings and CookieManager calls must stay on the UI thread.
                    WebSettings settings = webView.getSettings();
                    assertTrue("JavaScript is enabled for normal websites", settings.getJavaScriptEnabled());
                    assertTrue("DOM storage is enabled for normal websites", settings.getDomStorageEnabled());
                    assertFalse("File access must remain disabled", settings.getAllowFileAccess());
                    assertFalse("Content access must remain disabled", settings.getAllowContentAccess());
                    assertFalse("File-to-file access must remain disabled", settings.getAllowFileAccessFromFileURLs());
                    assertFalse("Universal file URL access must remain disabled", settings.getAllowUniversalAccessFromFileURLs());
                    assertEquals("Mixed content must be blocked", WebSettings.MIXED_CONTENT_NEVER_ALLOW, settings.getMixedContentMode());
                    assertTrue("Safe Browsing must be enabled", settings.getSafeBrowsingEnabled());
                    assertFalse("Third-party cookies must be disabled", CookieManager.getInstance().acceptThirdPartyCookies(webView));
                    assertFalse("JavaScript must not open windows automatically",
                        settings.getJavaScriptCanOpenWindowsAutomatically());
                    assertFalse("Multiple WebView windows must remain disabled",
                        settings.supportMultipleWindows());
                    assertFalse("Application must not opt into cleartext traffic",
                        (context.getApplicationInfo().flags
                            & android.content.pm.ApplicationInfo.FLAG_USES_CLEARTEXT_TRAFFIC) != 0);
                } catch (Throwable failure) {
                    mainThreadFailure.set(failure);
                }
            });
            if (mainThreadFailure.get() != null) {
                throw new AssertionError("Main-thread browser checks failed", mainThreadFailure.get());
            }

            WebView webView = webViewReference.get();
            assertNotNull("Browser WebView must be present", webView);

            PackageInfo provider = WebView.getCurrentWebViewPackage();
            assertNotNull("A system WebView provider must be available", provider);

            assertTrue("HTTPS navigation must be allowed",
                BrowserNavigationPolicy.isAllowed("https://example.com/path"));
            assertFalse("HTTP navigation must be rejected",
                BrowserNavigationPolicy.isAllowed("http://example.com/"));
            assertFalse("File navigation must be rejected",
                BrowserNavigationPolicy.isAllowed("file:///sdcard/private.txt"));
            assertFalse("Content navigation must be rejected",
                BrowserNavigationPolicy.isAllowed("content://provider/item"));
            assertFalse("JavaScript navigation must be rejected",
                BrowserNavigationPolicy.isAllowed("javascript:alert(1)"));
            assertFalse("Intent navigation must be rejected",
                BrowserNavigationPolicy.isAllowed("intent://example.com/#Intent;scheme=https;end"));

            instrumentation.runOnMainSync(() -> webView.loadDataWithBaseURL(
                "https://syntax.invalid/first",
                "<!doctype html><html><head><title>SYNTAX first</title></head><body>First page</body></html>",
                "text/html", "UTF-8", null));
            awaitTitle(instrumentation, webView, "SYNTAX first");
            instrumentation.runOnMainSync(() -> webView.loadDataWithBaseURL(
                "https://syntax.invalid/second",
                "<!doctype html><html><head><title>SYNTAX second</title></head><body>"
                    + "<a id='blocked' href='http://syntax.invalid/insecure'>Insecure link</a>"
                    + "Second page</body></html>",
                "text/html", "UTF-8", null));
            awaitTitle(instrumentation, webView, "SYNTAX second");

            instrumentation.runOnMainSync(() ->
                webView.evaluateJavascript("document.getElementById('blocked').click()", null));
            AtomicReference<String> afterBlockedNavigation = new AtomicReference<>();
            for (int attempt = 0; attempt < 10; attempt++) {
                Thread.sleep(100);
                instrumentation.runOnMainSync(() ->
                    afterBlockedNavigation.set(webView.getUrl()));
                if (!"https://syntax.invalid/second".equals(afterBlockedNavigation.get())) {
                    break;
                }
            }
            assertEquals("Production WebViewClient must block clicked cleartext links",
                "https://syntax.invalid/second", afterBlockedNavigation.get());

            Bundle savedState = new Bundle();
            instrumentation.runOnMainSync(() -> {
                webView.saveState(savedState);
                webView.loadDataWithBaseURL(
                    "https://syntax.invalid/third",
                    "<!doctype html><html><head><title>SYNTAX third</title></head><body>Third page</body></html>",
                    "text/html", "UTF-8", null);
            });
            awaitTitle(instrumentation, webView, "SYNTAX third");
            AtomicReference<Boolean> restored = new AtomicReference<>(false);
            instrumentation.runOnMainSync(() ->
                restored.set(((MainActivity) activity).restoreBrowserState(savedState)));
            assertTrue("Saved browser session must restore", restored.get());
            awaitTitle(instrumentation, webView, "SYNTAX second");
            AtomicReference<String> restoredAddress = new AtomicReference<>();
            AtomicReference<Boolean> backEnabled = new AtomicReference<>(false);
            instrumentation.runOnMainSync(() -> {
                EditText address = activity.findViewById(R.id.browser_address);
                Button back = activity.findViewById(R.id.browser_back);
                restoredAddress.set(address.getText().toString());
                backEnabled.set(back.isEnabled());
            });
            assertEquals("Restored address field must match the current page",
                "https://syntax.invalid/second", restoredAddress.get());
            assertTrue("Back navigation must reflect restored history", backEnabled.get());

            ActivityManager manager = (ActivityManager) context.getSystemService(Context.ACTIVITY_SERVICE);
            ActivityManager.MemoryInfo memory = new ActivityManager.MemoryInfo();
            manager.getMemoryInfo(memory);
            long providerVersion = Build.VERSION.SDK_INT >= 28 ? provider.getLongVersionCode() : provider.versionCode;
            Log.i("SYNTAX_ENGINE_PROBE",
                "device=" + Build.MANUFACTURER + " " + Build.MODEL
                + ";api=" + Build.VERSION.SDK_INT
                + ";abi=" + Build.SUPPORTED_ABIS[0]
                + ";totalRamMiB=" + (memory.totalMem / (1024 * 1024))
                + ";webViewProvider=" + provider.packageName
                + ";webViewVersion=" + providerVersion
                + ";localPage=PASS;securitySettings=PASS");
        } finally {
            instrumentation.runOnMainSync(activity::finish);
        }
    }
}
