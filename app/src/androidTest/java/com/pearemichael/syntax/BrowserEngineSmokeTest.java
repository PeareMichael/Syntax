package com.pearemichael.syntax;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.assertThrows;

import android.app.Activity;
import android.graphics.Color;
import android.app.ActivityManager;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageInfo;
import android.os.Build;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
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
import java.io.ByteArrayInputStream;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.MessageDigest;
import java.security.Signature;
import java.util.Base64;
import org.json.JSONObject;

@RunWith(AndroidJUnit4.class)
public final class BrowserEngineSmokeTest {
    private static void loadAndAwaitVisualState(
        android.app.Instrumentation instrumentation,
        Activity activity,
        WebView webView,
        String expectedTitle,
        String body,
        long requestId,
        AtomicReference<String> renderedTitle,
        AtomicReference<String> reloadDescription
    ) throws Exception {
        CountDownLatch rendered = new CountDownLatch(1);
        AtomicReference<String> failure = new AtomicReference<>();
        instrumentation.runOnMainSync(() -> {
            webView.loadDataWithBaseURL(
                "about:blank",
                "<!doctype html><html><head><title>" + expectedTitle
                    + "</title></head><body><h1>" + body + "</h1></body></html>",
                "text/html",
                "UTF-8",
                null
            );
            android.os.Handler mainHandler =
                new android.os.Handler(android.os.Looper.getMainLooper());
            long pageDeadline = android.os.SystemClock.elapsedRealtime() + 60000L;
            Runnable[] poll = new Runnable[1];
            poll[0] = () -> {
                boolean attachedAndMeasured = webView.isAttachedToWindow()
                    && webView.getWidth() > 0 && webView.getHeight() > 0;
                String currentTitle = webView.getTitle();
                int progress = webView.getProgress();
                if (attachedAndMeasured && progress >= 100
                    && expectedTitle.equals(currentTitle)) {
                    webView.postVisualStateCallback(requestId, new WebView.VisualStateCallback() {
                        @Override
                        public void onComplete(long completedRequestId) {
                            renderedTitle.set(webView.getTitle());
                            View reload = activity.findViewById(R.id.browser_reload);
                            reloadDescription.set(reload == null ? null
                                : String.valueOf(reload.getContentDescription()));
                            rendered.countDown();
                        }
                    });
                    mainHandler.postDelayed(() -> {
                        if (rendered.getCount() > 0) {
                            failure.set("Visual state callback timed out after page completion"
                                + ";progress=" + webView.getProgress()
                                + ";title=" + webView.getTitle()
                                + ";attached=" + webView.isAttachedToWindow()
                                + ";size=" + webView.getWidth() + "x" + webView.getHeight());
                            rendered.countDown();
                        }
                    }, 15000L);
                } else if (android.os.SystemClock.elapsedRealtime() >= pageDeadline) {
                    failure.set("Local page did not reach a complete, measurable state"
                        + ";progress=" + progress
                        + ";title=" + currentTitle
                        + ";attached=" + webView.isAttachedToWindow()
                        + ";size=" + webView.getWidth() + "x" + webView.getHeight());
                    rendered.countDown();
                } else {
                    mainHandler.postDelayed(poll[0], 100L);
                }
            };
            mainHandler.post(poll[0]);
        });
        assertTrue("WebView should finish rendering a local page: " + failure.get(),
            rendered.await(80, TimeUnit.SECONDS));
        assertTrue("WebView local-page rendering failed: " + failure.get(), failure.get() == null);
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

    private static View findViewByDescriptionPrefix(View view, String prefix) {
        if (view == null) return null;
        CharSequence description = view.getContentDescription();
        if (description != null && description.toString().startsWith(prefix)) return view;
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                View found = findViewByDescriptionPrefix(group.getChildAt(i), prefix);
                if (found != null) return found;
            }
        }
        return null;
    }

    private static void assertMinimumTouchTarget(Context context, View view, String label) {
        assertNotNull(label + " should be present", view);
        assertNotNull(label + " should have layout parameters", view.getLayoutParams());
        int minimum = Math.round(48f * context.getResources().getDisplayMetrics().density);
        int configuredHeight = view.getLayoutParams().height;
        int actualWidth = view.getLayoutParams().width > 0
            ? view.getLayoutParams().width : view.getMeasuredWidth();
        assertTrue(label + " should provide at least a 48dp touch-target height",
            configuredHeight >= minimum);
        assertTrue(label + " should provide at least a 48dp touch-target width",
            actualWidth >= minimum);
    }

    private static void assertAccessibleBrowserControl(View view, String label) {
        assertNotNull(label + " should expose a control view", view);
        assertTrue(label + " should be visible", view.isShown());
        assertTrue(label + " should be enabled", view.isEnabled());
        assertTrue(label + " should be clickable", view.isClickable());
        assertTrue(label + " should be keyboard/accessibility focusable", view.isFocusable());
        CharSequence description = view.getContentDescription();
        assertNotNull(label + " should expose an accessibility description", description);
        assertTrue(label + " accessibility description should not be blank",
            description.toString().trim().length() > 0);
    }

    @Test
    public void appWebViewUsesRestrictedSettingsAndRendersLocalPage() throws Exception {
        android.app.Instrumentation instrumentation = InstrumentationRegistry.getInstrumentation();
        Context context = instrumentation.getTargetContext();
        Intent intent = new Intent(context, MainActivity.class).addFlags(
            Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        android.app.Instrumentation.ActivityMonitor monitor =
            instrumentation.addMonitor(MainActivity.class.getName(), null, false);
        Activity activity = null;
        try {
            long launchStartedAt = android.os.SystemClock.elapsedRealtime();
            Log.i("SYNTAX_ENGINE_PROBE", "main-activity-launch-request;api=" + Build.VERSION.SDK_INT);
            instrumentation.runOnMainSync(() -> context.startActivity(intent));
            activity = monitor.waitForActivityWithTimeout(60000);
            Log.i("SYNTAX_ENGINE_PROBE", "main-activity-launch-observed=" + (activity != null)
                + ";elapsedMs=" + (android.os.SystemClock.elapsedRealtime() - launchStartedAt));
            assertNotNull("SYNTAX MainActivity should launch on the API 35 emulator", activity);
            final Activity launchedActivity = activity;
            AtomicReference<View> browserRootReference = new AtomicReference<>();
            AtomicReference<android.view.WindowInsets> rootInsetsReference = new AtomicReference<>();
            if (Build.VERSION.SDK_INT >= 35) {
                instrumentation.runOnMainSync(() -> {
                    ViewGroup content = launchedActivity.findViewById(android.R.id.content);
                    browserRootReference.set(content == null ? null : content.getChildAt(0));
                });
                View browserRoot = browserRootReference.get();
                assertNotNull("Browser root must be present", browserRoot);
                long insetsDeadline = android.os.SystemClock.elapsedRealtime() + 10000;
                do {
                    instrumentation.runOnMainSync(
                        () -> rootInsetsReference.set(browserRoot.getRootWindowInsets()));
                    if (rootInsetsReference.get() == null) Thread.sleep(100);
                } while (rootInsetsReference.get() == null
                    && android.os.SystemClock.elapsedRealtime() < insetsDeadline);
                assertNotNull("Root window insets must be dispatched", rootInsetsReference.get());
            }
            AtomicReference<WebView> webViewReference = new AtomicReference<>();
            AtomicReference<Throwable> uiFailure = new AtomicReference<>();
            instrumentation.runOnMainSync(() -> {
                try {
                    if (Build.VERSION.SDK_INT >= 35) {
                        View root = browserRootReference.get();
                        android.view.WindowInsets insets = rootInsetsReference.get();
                        float density = launchedActivity.getResources().getDisplayMetrics().density;
                        int baseTop = Math.round(8 * density);
                        int baseBottom = Math.round(4 * density);
                        assertTrue("Content must be padded below the status bar",
                            root.getPaddingTop() >= baseTop + insets.getSystemWindowInsetTop());
                        assertTrue("Content must be padded above the navigation bar",
                            root.getPaddingBottom() >= baseBottom + insets.getSystemWindowInsetBottom());
                    }
                    WebView webView = launchedActivity.findViewById(R.id.browser_view);
                    assertNotNull("Browser WebView must be present", webView);
                    assertTrue("A general-purpose browser must permit explicit HTTP pages",
                        (launchedActivity.getApplicationInfo().flags
                            & android.content.pm.ApplicationInfo.FLAG_USES_CLEARTEXT_TRAFFIC) != 0);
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
                    webViewReference.set(webView);
                } catch (Throwable failure) {
                    uiFailure.set(failure);
                }
            });
            if (uiFailure.get() != null) throw new AssertionError("UI-thread browser inspection failed", uiFailure.get());
            WebView webView = webViewReference.get();

            PackageInfo provider = WebView.getCurrentWebViewPackage();
            assertNotNull("A system WebView provider must be available", provider);

            AtomicReference<String> title = new AtomicReference<>();
            AtomicReference<String> reloadDescription = new AtomicReference<>();
            loadAndAwaitVisualState(instrumentation, launchedActivity, webView,
                "SYNTAX engine smoke", "Engine ready", 1L, title, reloadDescription);
            assertEquals("SYNTAX engine smoke", title.get());
            assertEquals("A completed page should expose the Reload action", "Reload",
                reloadDescription.get());

            AtomicReference<String> resumedTitle = new AtomicReference<>();
            AtomicReference<String> resumedReloadDescription = new AtomicReference<>();
            instrumentation.runOnMainSync(() -> {
                instrumentation.callActivityOnPause(launchedActivity);
                instrumentation.callActivityOnResume(launchedActivity);
            });
            loadAndAwaitVisualState(instrumentation, launchedActivity, webView,
                "SYNTAX lifecycle resume", "Resumed", 2L, resumedTitle,
                resumedReloadDescription);
            assertEquals("SYNTAX lifecycle resume", resumedTitle.get());
            assertEquals("Reload", resumedReloadDescription.get());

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
            if (activity != null) {
                Activity launchedActivity = activity;
                instrumentation.runOnMainSync(launchedActivity::finish);
            }
            instrumentation.removeMonitor(monitor);
        }
    }
    @Test
    public void browserPrimaryControlsMeetMinimumTouchTarget() throws Exception {
        android.app.Instrumentation instrumentation = InstrumentationRegistry.getInstrumentation();
        Context context = instrumentation.getTargetContext();
        android.app.Instrumentation.ActivityMonitor monitor =
            instrumentation.addMonitor(MainActivity.class.getName(), null, false);
        Activity activity = null;
        AtomicReference<Throwable> uiFailure = new AtomicReference<>();
        try {
            instrumentation.runOnMainSync(() -> context.startActivity(
                new Intent(context, MainActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)));
            activity = monitor.waitForActivityWithTimeout(60000L);
            assertNotNull("Browser activity should launch", activity);
            instrumentation.waitForIdleSync();
            Activity launched = activity;
            instrumentation.runOnMainSync(() -> {
                try {
                    View root = launched.findViewById(android.R.id.content);
                    View menu = findViewByDescription(root, "More browser options");
                    View tabs = findViewByDescriptionPrefix(root, "Show ");
                    View newTab = findViewByDescription(root, "Open a new tab");
                    View address = findViewByDescription(root, "Search or enter website");
                    assertMinimumTouchTarget(context, menu, "Browser menu");
                    assertMinimumTouchTarget(context, tabs, "Open tabs");
                    assertMinimumTouchTarget(context, newTab, "New tab");
                    assertMinimumTouchTarget(context, address, "Address/search field");
                    assertAccessibleBrowserControl(menu, "Browser menu");
                    assertAccessibleBrowserControl(tabs, "Open tabs");
                    assertTrue("Open-tabs accessibility label should include the current tab count",
                        tabs.getContentDescription().toString().matches("Show [1-8] open tabs?"));
                    assertAccessibleBrowserControl(newTab, "New tab");
                    assertAccessibleBrowserControl(address, "Address/search field");
                } catch (Throwable failure) {
                    uiFailure.set(failure);
                }
            });
            if (uiFailure.get() != null) {
                throw new AssertionError("Browser touch-target acceptance failed", uiFailure.get());
            }
        } finally {
            if (activity != null) {
                Activity closing = activity;
                instrumentation.runOnMainSync(closing::finish);
            }
            instrumentation.removeMonitor(monitor);
        }
    }

    @Test
    public void greenBlackThemeTokensMeetTextAndControlContrastBaselines() throws Exception {
        Context context = InstrumentationRegistry.getInstrumentation().getTargetContext();
        int surface = context.getResources().getColor(R.color.syntax_surface);
        int background = context.getResources().getColor(R.color.syntax_background);
        int outline = context.getResources().getColor(R.color.syntax_green_dark);
        int muted = context.getResources().getColor(R.color.syntax_muted);
        int text = context.getResources().getColor(R.color.syntax_text);
        int green = context.getResources().getColor(R.color.syntax_green);

        assertThemeConstant(MainActivity.class, "BG", background);
        assertThemeConstant(MainActivity.class, "SURFACE", surface);
        assertThemeConstant(MainActivity.class, "GREEN", green);
        assertThemeConstant(MainActivity.class, "GREEN_DARK", outline);
        assertThemeConstant(MainActivity.class, "TEXT", text);
        assertThemeConstant(InstallerActivity.class, "BG", background);
        assertThemeConstant(InstallerActivity.class, "SURFACE", surface);
        assertThemeConstant(InstallerActivity.class, "GREEN", green);
        assertThemeConstant(InstallerActivity.class, "GREEN_DARK", outline);
        assertThemeConstant(InstallerActivity.class, "TEXT", text);
        assertThemeConstant(InstallerActivity.class, "MUTED", muted);

        assertTrue("Outlined controls should meet the 3:1 non-text contrast baseline",
            contrastRatio(outline, surface) >= 3.0);
        assertTrue("Muted text should meet the 4.5:1 text contrast baseline",
            contrastRatio(muted, surface) >= 4.5);
        assertTrue("Primary text should meet the 4.5:1 text contrast baseline",
            contrastRatio(text, background) >= 4.5);
        assertTrue("Green accent controls should meet the 3:1 non-text contrast baseline",
            contrastRatio(green, surface) >= 3.0);
    }

    private static void assertThemeConstant(Class<?> owner, String name, int expected)
            throws Exception {
        java.lang.reflect.Field field = owner.getDeclaredField(name);
        field.setAccessible(true);
        assertEquals(owner.getSimpleName() + "." + name + " should match the shared theme token",
            expected, field.getInt(null));
    }

    private static double contrastRatio(int foreground, int background) {
        double first = relativeLuminance(foreground);
        double second = relativeLuminance(background);
        double lighter = Math.max(first, second);
        double darker = Math.min(first, second);
        return (lighter + 0.05) / (darker + 0.05);
    }

    private static double relativeLuminance(int color) {
        double red = linearChannel(Color.red(color) / 255.0);
        double green = linearChannel(Color.green(color) / 255.0);
        double blue = linearChannel(Color.blue(color) / 255.0);
        return 0.2126 * red + 0.7152 * green + 0.0722 * blue;
    }

    private static double linearChannel(double channel) {
        return channel <= 0.04045 ? channel / 12.92
            : Math.pow((channel + 0.055) / 1.055, 2.4);
    }

    @Test
    public void homepagePreferenceDefaultsPersistsAcrossContextsAndRejectsUnsafeSchemes() {
        Context context = InstrumentationRegistry.getInstrumentation().getTargetContext();
        Context secondContext = context.getApplicationContext();
        android.content.SharedPreferences preferences = context.getSharedPreferences(
            "syntax_browser_preferences", Context.MODE_PRIVATE);
        String original = BrowserPreferences.getHomePage(context);
        try {
            assertTrue("Test preference should be cleared",
                preferences.edit().remove("home_page").commit());
            assertEquals("A fresh preference store must use the default home page",
                BrowserAddressResolver.HOME_URL, BrowserPreferences.getHomePage(context));

            assertFalse("Non-web schemes must not be saved as the home page",
                BrowserPreferences.setHomePage(context, "javascript:alert(1)"));
            assertEquals("Rejected input must not replace the default",
                BrowserAddressResolver.HOME_URL, BrowserPreferences.getHomePage(context));

            assertTrue("A valid HTTP home page should be saved",
                BrowserPreferences.setHomePage(context, "http://syntax.example/start"));
            assertEquals("The explicit HTTP scheme and path should be preserved",
                "http://syntax.example/start", BrowserPreferences.getHomePage(context));
            assertEquals("A separate application context must read the persisted value",
                "http://syntax.example/start", BrowserPreferences.getHomePage(secondContext));

            assertFalse("File URLs must not be saved as the home page",
                BrowserPreferences.setHomePage(context, "file:///etc/passwd"));
            assertEquals("Rejected updates must leave the previous value intact",
                "http://syntax.example/start", BrowserPreferences.getHomePage(context));
        } finally {
            if (BrowserAddressResolver.HOME_URL.equals(original)) {
                preferences.edit().remove("home_page").commit();
            } else {
                BrowserPreferences.setHomePage(context, original);
            }
        }
    }

    @Test
    public void bookmarkStoreCreatesListsRejectsDuplicatesAndDeletes() {
        Context context = InstrumentationRegistry.getInstrumentation().getTargetContext();
        BookmarkStore store = new BookmarkStore(context);
        String url = "https://bookmark-" + java.util.UUID.randomUUID() + ".example/page";
        long bookmarkId = -1L;
        long secondBookmarkId = -1L;
        String secondUrl = "https://bookmark-second-" + java.util.UUID.randomUUID() + ".example/page";
        try {
            bookmarkId = store.addBookmark("SYNTAX test bookmark", url);
            assertTrue("A valid bookmark should be inserted", bookmarkId > 0L);

            boolean found = false;
            for (BookmarkStore.Bookmark bookmark : store.getBookmarks()) {
                if (bookmark.id == bookmarkId) {
                    found = true;
                    assertEquals("SYNTAX test bookmark", bookmark.title);
                    assertEquals(url, bookmark.url);
                    assertTrue("Bookmark creation time should be recorded", bookmark.createdAt > 0L);
                    break;
                }
            }
            assertTrue("Inserted bookmark should be returned by the store", found);
            assertEquals("Duplicate normalized URLs must not create duplicate rows",
                -1L, store.addBookmark("Duplicate", url));
            assertEquals("Unsupported schemes must be rejected",
                -1L, store.addBookmark("Unsafe", "javascript:alert(1)"));
            assertTrue("A bookmark title should be editable",
                store.updateBookmark(bookmarkId, "Renamed bookmark", url));
            boolean renamed = false;
            for (BookmarkStore.Bookmark bookmark : store.getBookmarks()) {
                if (bookmark.id == bookmarkId) {
                    renamed = true;
                    assertEquals("Renamed bookmark", bookmark.title);
                    assertEquals(url, bookmark.url);
                    break;
                }
            }
            assertTrue("Edited bookmark should be returned by the store", renamed);
            assertFalse("Unsupported schemes must not be accepted when editing",
                store.updateBookmark(bookmarkId, "Unsafe edit", "javascript:alert(2)"));
            secondBookmarkId = store.addBookmark("Second bookmark", secondUrl);
            assertTrue("Second bookmark should be inserted", secondBookmarkId > 0L);
            assertFalse("Editing to another bookmark's URL must be rejected",
                store.updateBookmark(bookmarkId, "Duplicate URL", secondUrl));
            assertTrue("Existing bookmark should be deleted", store.deleteBookmark(bookmarkId));
            assertFalse("Deleting the same bookmark twice should report no change",
                store.deleteBookmark(bookmarkId));
        } finally {
            if (bookmarkId > 0L) store.deleteBookmark(bookmarkId);
            if (secondBookmarkId > 0L) store.deleteBookmark(secondBookmarkId);
            store.close();
        }
    }

    @Test
    public void sitePermissionStoreRemembersAndRevokesPerOriginDecisions() {
        Context context = InstrumentationRegistry.getInstrumentation().getTargetContext();
        SitePermissionStore store = new SitePermissionStore(context);
        android.content.SharedPreferences preferences = context.getSharedPreferences(
            "syntax_browser_preferences", Context.MODE_PRIVATE);
        String original = preferences.getString("site_permission_decisions", null);
        try {
            assertTrue("Site decisions should be cleared before the test", store.clearAll());
            assertTrue("Valid origin decision should be stored",
                store.setDecision("https://EXAMPLE.com/page?private=1",
                    SitePermissionStore.CAMERA, true));
            assertEquals("Origin should be normalized without its path or query",
                Boolean.TRUE, store.getDecision("https://example.com/another", SitePermissionStore.CAMERA));
            assertEquals("The default HTTPS port should map to the same origin",
                Boolean.TRUE, store.getDecision("https://example.com:443/another", SitePermissionStore.CAMERA));
            assertEquals("Malformed ports must not collapse onto the valid host origin",
                null, store.getDecision("https://example.com:bad/another", SitePermissionStore.CAMERA));
            assertEquals("Port zero must not match a remembered default-port decision",
                null, store.getDecision("https://example.com:0/another", SitePermissionStore.CAMERA));
            assertEquals("An empty explicit port must not collapse onto the default origin",
                null, store.getDecision("https://example.com:/another", SitePermissionStore.CAMERA));
            assertFalse("Malformed port origins must not receive remembered decisions",
                store.setDecision("https://example.com:bad", SitePermissionStore.CAMERA, true));
            assertFalse("An empty explicit port must not receive remembered decisions",
                store.setDecision("https://example.com:", SitePermissionStore.CAMERA, true));
            assertEquals("Malformed origin text must not be converted into a search-provider permission",
                null, store.getDecision("https://duckduckgo.com", SitePermissionStore.CAMERA));
            assertFalse("A search query is not a valid permission origin",
                store.setDecision("not a URL", SitePermissionStore.CAMERA, true));
            assertEquals("Only one remembered decision should exist", 1, store.getAll().size());
            assertTrue("A site decision should be revocable",
                store.clearDecision("https://example.com", SitePermissionStore.CAMERA));
            assertEquals("Forgotten decisions should return to ask-every-time",
                null, store.getDecision("https://example.com", SitePermissionStore.CAMERA));
            assertFalse("Unsupported schemes must not be remembered",
                store.setDecision("file:///tmp/page", SitePermissionStore.LOCATION, true));
            assertFalse("Sensitive site permissions must not be remembered for insecure HTTP origins",
                store.setDecision("http://example.com/page", SitePermissionStore.CAMERA, true));
            assertEquals("An insecure HTTP origin must never receive a remembered allow decision",
                null, store.getDecision("http://example.com", SitePermissionStore.CAMERA));
        } finally {
            store.clearAll();
            android.content.SharedPreferences.Editor editor = preferences.edit();
            if (original == null) editor.remove("site_permission_decisions");
            else editor.putString("site_permission_decisions", original);
            editor.commit();
        }
    }

    @Test
    public void updateManifestRequiresTrustedSignatureAndVerifiesApkDigest() throws Exception {
        byte[] apkBytes = "SYNTAX test APK payload".getBytes(java.nio.charset.StandardCharsets.UTF_8);
        StringBuilder digest = new StringBuilder();
        for (byte value : MessageDigest.getInstance("SHA-256").digest(apkBytes)) {
            digest.append(String.format(java.util.Locale.US, "%02x", value & 0xff));
        }
        String apkUrl = "https://github.com/PeareMichael/Syntax/releases/download/v0.2.0/syntax.apk";
        String payload = BrowserUpdateManifest.canonicalPayload(
            BrowserUpdateManifest.EXPECTED_PACKAGE, 2L, "0.2.0", apkUrl, digest.toString());
        KeyPairGenerator generator = KeyPairGenerator.getInstance("RSA");
        generator.initialize(2048);
        KeyPair pair = generator.generateKeyPair();
        Signature signer = Signature.getInstance("SHA256withRSA");
        signer.initSign(pair.getPrivate());
        signer.update(payload.getBytes(java.nio.charset.StandardCharsets.UTF_8));
        String signature = Base64.getEncoder().encodeToString(signer.sign());

        JSONObject json = new JSONObject();
        json.put("packageName", BrowserUpdateManifest.EXPECTED_PACKAGE);
        json.put("versionCode", 2L);
        json.put("versionName", "0.2.0");
        json.put("apkUrl", apkUrl);
        json.put("sha256", digest.toString());
        json.put("signature", signature);

        String publicKey = Base64.getEncoder().encodeToString(pair.getPublic().getEncoded());
        BrowserUpdateManifest manifest = BrowserUpdateManifest.parseAndVerify(json.toString(), publicKey);
        assertTrue("Newer signed release should be detected", manifest.isNewerThan(1L));
        assertFalse("Same version should not be offered as an update", manifest.isNewerThan(2L));
        assertTrue("APK digest should match the signed manifest",
            manifest.verifyApkDigest(new ByteArrayInputStream(apkBytes)));
        assertFalse("Changed APK bytes must fail digest verification",
            manifest.verifyApkDigest(new ByteArrayInputStream("tampered".getBytes(
                java.nio.charset.StandardCharsets.UTF_8))));
        assertThrows("An absent publisher key must fail closed",
            java.security.GeneralSecurityException.class,
            () -> BrowserUpdateManifest.parseAndVerify(json.toString(), ""));
        json.put("versionName", "tampered");
        assertThrows("A changed manifest payload must fail signature verification",
            java.security.GeneralSecurityException.class,
            () -> BrowserUpdateManifest.parseAndVerify(json.toString(), publicKey));

        json.put("versionCode", 2.5d);
        assertThrows("Fractional version codes must be rejected rather than truncated",
            java.security.GeneralSecurityException.class,
            () -> BrowserUpdateManifest.parseAndVerify(json.toString(), publicKey));
        json.put("versionCode", "2");
        assertThrows("Version codes must be JSON numbers, not numeric strings",
            java.security.GeneralSecurityException.class,
            () -> BrowserUpdateManifest.parseAndVerify(json.toString(), publicKey));
        json.put("versionCode", 0);
        assertThrows("Zero is not a valid release version code",
            java.security.GeneralSecurityException.class,
            () -> BrowserUpdateManifest.parseAndVerify(json.toString(), publicKey));
        json.put("versionCode", -1);
        assertThrows("Negative release version codes must be rejected",
            java.security.GeneralSecurityException.class,
            () -> BrowserUpdateManifest.parseAndVerify(json.toString(), publicKey));
        json.put("versionCode", 2.0d);
        assertThrows("Decimal-form whole numbers must be rejected as non-integer JSON values",
            java.security.GeneralSecurityException.class,
            () -> BrowserUpdateManifest.parseAndVerify(json.toString(), publicKey));
        json.put("versionCode", new java.math.BigInteger("9223372036854775808"));
        assertThrows("Out-of-range release versions must not overflow",
            java.security.GeneralSecurityException.class,
            () -> BrowserUpdateManifest.parseAndVerify(json.toString(), publicKey));
        json.put("versionCode", 2L);
        json.put("apkUrl", "https://github.com:bad/PeareMichael/Syntax/releases/download/v0.2.0/syntax.apk");
        assertThrows("Malformed explicit ports must be rejected in signed APK URLs",
            java.security.GeneralSecurityException.class,
            () -> BrowserUpdateManifest.parseAndVerify(json.toString(), publicKey));
        json.put("apkUrl", "https://github.com:444/PeareMichael/Syntax/releases/download/v0.2.0/syntax.apk");
        assertThrows("Non-default ports must be rejected in signed APK URLs",
            java.security.GeneralSecurityException.class,
            () -> BrowserUpdateManifest.parseAndVerify(json.toString(), publicKey));
        json.put("apkUrl", "https://github.com:/PeareMichael/Syntax/releases/download/v0.2.0/syntax.apk");
        assertThrows("Empty explicit ports must be rejected in signed APK URLs",
            java.security.GeneralSecurityException.class,
            () -> BrowserUpdateManifest.parseAndVerify(json.toString(), publicKey));
    }

    @Test
    public void browserDownloadStoreRecoversFromWrongTypedDownloadIdsPreference() throws Exception {
        Context context = InstrumentationRegistry.getInstrumentation().getTargetContext();
        android.content.SharedPreferences preferences = context.getSharedPreferences(
            "syntax_browser_preferences", Context.MODE_PRIVATE);
        String key = "browser_download_ids";
        boolean hadOriginal = preferences.contains(key);
        Object original = preferences.getAll().get(key);
        try {
            assertTrue("Wrong-typed download metadata should be written for the recovery test",
                preferences.edit().putInt(key, 42).commit());
            BrowserDownloadStore store = new BrowserDownloadStore(context);
            java.lang.reflect.Method readIds = BrowserDownloadStore.class.getDeclaredMethod("readIds");
            readIds.setAccessible(true);
            java.util.List<?> ids = (java.util.List<?>) readIds.invoke(store);
            assertTrue("Wrong-typed download tracking metadata should fail closed",
                ids.isEmpty());
        } finally {
            android.content.SharedPreferences.Editor restore = preferences.edit();
            if (!hadOriginal) {
                restore.remove(key);
            } else if (original instanceof String) {
                restore.putString(key, (String) original);
            } else if (original instanceof Integer) {
                restore.putInt(key, (Integer) original);
            } else if (original instanceof Long) {
                restore.putLong(key, (Long) original);
            } else if (original instanceof Float) {
                restore.putFloat(key, (Float) original);
            } else if (original instanceof Boolean) {
                restore.putBoolean(key, (Boolean) original);
            } else if (original instanceof java.util.Set<?>) {
                java.util.Set<String> values = new java.util.HashSet<>();
                for (Object value : (java.util.Set<?>) original) {
                    if (value instanceof String) values.add((String) value);
                }
                restore.putStringSet(key, values);
            } else {
                restore.remove(key);
            }
            assertTrue("Original download tracking metadata should be restored",
                restore.commit());
        }
    }

    @Test
    public void downloadFileNamesAreSanitizedAndBounded() {
        assertEquals("_report_.pdf", BrowserDownloadStore.sanitizeFileName("../report?.pdf"));
        assertEquals("folder_file.txt", BrowserDownloadStore.sanitizeFileName("folder\\file.txt"));
        assertEquals("download", BrowserDownloadStore.sanitizeFileName("..."));
        StringBuilder longName = new StringBuilder();
        for (int i = 0; i < 140; i++) longName.append('a');
        assertEquals(120, BrowserDownloadStore.sanitizeFileName(longName.toString()).length());
        assertEquals("report-123456789abc.pdf",
            BrowserDownloadStore.uniqueFileName("report.pdf", "123456789abc"));
        assertFalse("Repeated downloads must receive different destination names",
            BrowserDownloadStore.uniqueFileName("report.pdf", "12345678").equals(
                BrowserDownloadStore.uniqueFileName("report.pdf", "cba987654321")));
        assertTrue("Unique suffixes must preserve the filename size limit",
            BrowserDownloadStore.uniqueFileName(longName.toString(), "123456789abc").length() <= 120);
    }

    @Test
    public void tabSessionStorePersistsValidUrlsAndSelectedTab() {
        Context context = InstrumentationRegistry.getInstrumentation().getTargetContext();
        BrowserTabSessionStore store = new BrowserTabSessionStore(context);
        android.content.SharedPreferences preferences = context.getSharedPreferences(
            "syntax_browser_preferences", Context.MODE_PRIVATE);
        String originalTabs = preferences.getString("open_tabs", null);
        int originalSelected = preferences.getInt("selected_tab", 0);
        try {
            assertTrue("A clean tab session should be prepared",
                store.clear());
            java.util.List<String> urls = java.util.Arrays.asList(
                "https://first.example/", "javascript:alert(1)", null, "https://",
                "https://second.example/path", "https://user:pass@example.com");
            assertTrue("Valid tabs should be persisted while null and unsafe URLs are ignored",
                store.save(urls, 4));
            BrowserTabSessionStore.Session session = store.load("https://fallback.example/");
            assertEquals("Invalid URLs should not be restored as tabs", 2, session.urls.size());
            assertEquals("The first valid tab should retain its URL",
                "https://first.example/", session.urls.get(0));
            assertEquals("The second valid tab should retain its URL",
                "https://second.example/path", session.urls.get(1));
            assertEquals("Selected index should follow filtering of invalid tabs",
                1, session.selectedIndex);
            assertFalse("An empty tab list cannot replace the current session",
                store.save(java.util.Collections.<String>emptyList(), 0));
            assertFalse("A session containing only invalid URLs cannot replace the current session",
                store.save(java.util.Arrays.asList(null, "javascript:alert(1)", "https://",
                    "https://user:pass@example.com"), 0));
            BrowserTabSessionStore.Session preserved = store.load("https://fallback.example/");
            assertEquals("Rejected replacement must preserve the last valid tabs",
                2, preserved.urls.size());
            assertEquals("Rejected replacement must preserve the selected valid tab",
                1, preserved.selectedIndex);
            java.util.List<String> manyTabs = new java.util.ArrayList<>();
            for (int i = 0; i < 10; i++) manyTabs.add("https://tab-" + i + ".example/");
            assertTrue("A larger session should be safely capped",
                store.save(manyTabs, 7));
            BrowserTabSessionStore.Session capped = store.load("https://fallback.example/");
            assertEquals("Session restore must respect the mobile tab limit",
                BrowserTabSessionStore.MAX_TABS, capped.urls.size());
            assertEquals("Selected tab should be preserved within the capped session",
                7, capped.selectedIndex);
        } finally {
            store.clear();
            android.content.SharedPreferences.Editor editor = preferences.edit();
            if (originalTabs == null) editor.remove("open_tabs");
            else editor.putString("open_tabs", originalTabs);
            editor.putInt("selected_tab", originalSelected).commit();
        }
    }

    @Test
    public void tabSessionStoreRecoversFromCorruptAndMistypedPreferences() {
        Context context = InstrumentationRegistry.getInstrumentation().getTargetContext();
        BrowserTabSessionStore store = new BrowserTabSessionStore(context);
        android.content.SharedPreferences preferences = context.getSharedPreferences(
            "syntax_browser_preferences", Context.MODE_PRIVATE);
        java.util.Map<String, ?> original = preferences.getAll();
        try {
            assertTrue("Corrupt session fixture should be stored",
                preferences.edit().putString("open_tabs", "{not-json")
                    .putString("selected_tab", "wrong-type").commit());
            BrowserTabSessionStore.Session corrupt = store.load("https://fallback.example/");
            assertEquals("Corrupt JSON should recover one safe fallback tab", 1,
                corrupt.urls.size());
            assertEquals("Corrupt JSON should not prevent fallback recovery",
                "https://fallback.example/", corrupt.urls.get(0));
            assertEquals("A wrong-typed selected index should normalize to zero",
                0, corrupt.selectedIndex);

            assertTrue("Wrong-typed tab-list fixture should be stored",
                preferences.edit().putInt("open_tabs", 7).putInt("selected_tab", 2).commit());
            BrowserTabSessionStore.Session mistyped = store.load("https://fallback.example/");
            assertEquals("A wrong-typed tab list should recover the fallback", 1,
                mistyped.urls.size());
            assertEquals("Fallback selection should be valid", 0, mistyped.selectedIndex);

            assertTrue("Mixed-type JSON entries should be stored for recovery",
                preferences.edit().putString("open_tabs",
                    "[\"https://first.example/\",123,null,{},\"https://second.example/\"]")
                    .putInt("selected_tab", 4).commit());
            BrowserTabSessionStore.Session mixedTypes = store.load("https://fallback.example/");
            assertEquals("Only string URL entries should be restored", 2, mixedTypes.urls.size());
            assertEquals("First string URL should be retained",
                "https://first.example/", mixedTypes.urls.get(0));
            assertEquals("Second string URL should be retained",
                "https://second.example/", mixedTypes.urls.get(1));
            assertEquals("Selection should clamp after non-string entries are discarded",
                1, mixedTypes.selectedIndex);

            assertTrue("Valid tab list with invalid selection should be stored",
                preferences.edit().putString("open_tabs",
                    "[\"https://first.example/\",\"https://second.example/\"]")
                    .putInt("selected_tab", 99).commit());
            BrowserTabSessionStore.Session outOfRange = store.load("https://fallback.example/");
            assertEquals("Both valid tabs should be recovered", 2, outOfRange.urls.size());
            assertEquals("Out-of-range selection should clamp to the final tab",
                1, outOfRange.selectedIndex);

            assertTrue("Negative selection fixture should be stored",
                preferences.edit().putInt("selected_tab", -3).commit());
            BrowserTabSessionStore.Session negative = store.load("https://fallback.example/");
            assertEquals("Negative selection should clamp to the first tab",
                0, negative.selectedIndex);
        } finally {
            android.content.SharedPreferences.Editor editor = preferences.edit().clear();
            for (java.util.Map.Entry<String, ?> entry : original.entrySet()) {
                Object value = entry.getValue();
                if (value instanceof String) editor.putString(entry.getKey(), (String) value);
                else if (value instanceof Integer) editor.putInt(entry.getKey(), (Integer) value);
                else if (value instanceof Long) editor.putLong(entry.getKey(), (Long) value);
                else if (value instanceof Boolean) editor.putBoolean(entry.getKey(), (Boolean) value);
                else if (value instanceof Float) editor.putFloat(entry.getKey(), (Float) value);
                else if (value instanceof java.util.Set) {
                    @SuppressWarnings("unchecked")
                    java.util.Set<String> strings = (java.util.Set<String>) value;
                    editor.putStringSet(entry.getKey(), strings);
                }
            }
            assertTrue("Original browser preferences should be restored", editor.commit());
        }
    }

    @Test
    public void historyStoreRecordsListsRejectsUnsafeUrlsAndClears() {
        Context context = InstrumentationRegistry.getInstrumentation().getTargetContext();
        HistoryStore store = new HistoryStore(context);
        String url = "https://history-" + java.util.UUID.randomUUID() + ".example/page";
        try {
            assertTrue("A successful HTTP(S) visit should be recorded",
                store.recordVisit("SYNTAX history test", url));
            assertFalse("Unsupported schemes must not enter history",
                store.recordVisit("Unsafe", "javascript:alert(1)"));
            assertFalse("Duplicate page-finished callbacks should be suppressed",
                store.recordVisit("SYNTAX history test", url));

            java.util.List<HistoryStore.Visit> visits = store.getRecentVisits(10);
            assertFalse("Recorded visit should be listed", visits.isEmpty());
            assertEquals("SYNTAX history test", visits.get(0).title);
            assertEquals(url, visits.get(0).url);
            assertTrue("Visit timestamp should be recorded", visits.get(0).visitedAt > 0L);

            assertTrue("Clear history should remove stored visits", store.clearHistory() >= 1);
            assertTrue("History should be empty after clearing", store.getRecentVisits(10).isEmpty());
        } finally {
            store.clearHistory();
            store.close();
        }
    }

    @Test
    public void sitePermissionCancellationIsScopedToOwningTab() throws Exception {
        android.app.Instrumentation instrumentation = InstrumentationRegistry.getInstrumentation();
        Context context = instrumentation.getTargetContext();
        android.app.Instrumentation.ActivityMonitor monitor =
            instrumentation.addMonitor(MainActivity.class.getName(), null, false);
        MainActivity activity = null;
        AtomicReference<Throwable> uiFailure = new AtomicReference<>();
        try {
            instrumentation.runOnMainSync(() -> context.startActivity(
                new Intent(context, MainActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)));
            activity = (MainActivity) monitor.waitForActivityWithTimeout(60000);
            assertNotNull("Browser activity should launch", activity);
            final MainActivity launched = activity;
            instrumentation.runOnMainSync(() -> {
                WebView otherTab = null;
                try {
                    WebView owner = launched.findViewById(R.id.browser_view);
                    assertNotNull("Initial browser tab should exist", owner);
                    otherTab = new WebView(launched);
                    java.util.concurrent.atomic.AtomicBoolean callbackAllowed =
                        new java.util.concurrent.atomic.AtomicBoolean(true);
                    android.webkit.GeolocationPermissions.Callback callback =
                        (origin, allow, retain) -> callbackAllowed.set(allow);

                    java.lang.reflect.Field callbackField =
                        MainActivity.class.getDeclaredField("pendingLocationCallback");
                    java.lang.reflect.Field originField =
                        MainActivity.class.getDeclaredField("pendingLocationOrigin");
                    java.lang.reflect.Field ownerField =
                        MainActivity.class.getDeclaredField("pendingLocationWebView");
                    callbackField.setAccessible(true);
                    originField.setAccessible(true);
                    ownerField.setAccessible(true);
                    callbackField.set(launched, callback);
                    originField.set(launched, "https://permission-owner.example");
                    ownerField.set(launched, owner);

                    java.lang.reflect.Method cancel =
                        MainActivity.class.getDeclaredMethod(
                            "cancelPendingLocationPromptFor", WebView.class);
                    cancel.setAccessible(true);
                    cancel.invoke(launched, otherTab);

                    assertTrue("A different tab must not cancel this tab's geolocation callback",
                        callbackField.get(launched) == callback);
                    assertTrue("A different tab must not resolve the callback",
                        callbackAllowed.get());

                    cancel.invoke(launched, owner);
                    assertFalse("Closing the owning tab must deny the pending callback",
                        callbackAllowed.get());
                    assertEquals("Cancelled callback must be cleared", null,
                        callbackField.get(launched));
                    assertEquals("Cancelled origin must be cleared", null,
                        originField.get(launched));
                    assertEquals("Cancelled tab owner must be cleared", null,
                        ownerField.get(launched));
                } catch (Throwable failure) {
                    uiFailure.set(failure);
                } finally {
                    if (otherTab != null) otherTab.destroy();
                }
            });
            if (uiFailure.get() != null) {
                throw new AssertionError("Site permission ownership check failed", uiFailure.get());
            }
        } finally {
            if (activity != null) {
                MainActivity toFinish = activity;
                instrumentation.runOnMainSync(toFinish::finish);
            }
            instrumentation.removeMonitor(monitor);
        }
    }
}
