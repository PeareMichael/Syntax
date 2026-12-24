package com.pearemichael.syntax;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import android.app.Activity;
import android.app.ActivityManager;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageInfo;
import android.os.Build;
import android.util.Log;
import android.webkit.CookieManager;
import android.webkit.WebResourceRequest;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.webkit.WebSettings;

import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

@RunWith(AndroidJUnit4.class)
public final class BrowserEngineSmokeTest {
    @Test
    public void appWebViewUsesRestrictedSettingsAndRendersLocalPage() throws Exception {
        android.app.Instrumentation instrumentation = InstrumentationRegistry.getInstrumentation();
        Context context = instrumentation.getTargetContext();
        Intent intent = new Intent(context, MainActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        Activity activity = instrumentation.startActivitySync(intent);
        try {
            WebView webView = activity.findViewById(R.id.browser_view);
            assertNotNull("Browser WebView must be present", webView);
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

            PackageInfo provider = WebView.getCurrentWebViewPackage();
            assertNotNull("A system WebView provider must be available", provider);

            CountDownLatch loaded = new CountDownLatch(1);
            AtomicReference<String> title = new AtomicReference<>();
            instrumentation.runOnMainSync(() -> {
                webView.setWebViewClient(new WebViewClient() {
                    @Override
                    public void onPageFinished(WebView view, String url) {
                        title.set(view.getTitle());
                        loaded.countDown();
                    }

                    @Override
                    public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                        return false;
                    }
                });
                webView.loadDataWithBaseURL(
                    "https://syntax.invalid/",
                    "<!doctype html><html><head><title>SYNTAX engine smoke</title></head><body><h1>Engine ready</h1></body></html>",
                    "text/html",
                    "UTF-8",
                    null
                );
            });
            assertTrue("WebView should finish rendering a local page", loaded.await(20, TimeUnit.SECONDS));
            assertEquals("SYNTAX engine smoke", title.get());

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
