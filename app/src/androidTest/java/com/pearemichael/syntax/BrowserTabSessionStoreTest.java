package com.pearemichael.syntax;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@RunWith(AndroidJUnit4.class)
public final class BrowserTabSessionStoreTest {
    private static final String PREFS = "syntax_browser_preferences";
    private Context context;
    private SharedPreferences preferences;
    private BrowserTabSessionStore store;
    private boolean hadTabs;
    private String originalTabs;
    private boolean hadSelectedTab;
    private Object originalSelectedTab;

    @Before
    public void setUp() {
        context = InstrumentationRegistry.getInstrumentation().getTargetContext();
        preferences = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        hadTabs = preferences.contains("open_tabs");
        originalTabs = preferences.getString("open_tabs", null);
        hadSelectedTab = preferences.contains("selected_tab");
        originalSelectedTab = preferences.getAll().get("selected_tab");
        preferences.edit().remove("open_tabs").remove("selected_tab").commit();
        store = new BrowserTabSessionStore(context);
    }

    @After
    public void tearDown() {
        SharedPreferences.Editor editor = preferences.edit();
        if (hadTabs) editor.putString("open_tabs", originalTabs);
        else editor.remove("open_tabs");
        if (hadSelectedTab && originalSelectedTab instanceof Integer) {
            editor.putInt("selected_tab", (Integer) originalSelectedTab);
        } else if (hadSelectedTab && originalSelectedTab instanceof String) {
            editor.putString("selected_tab", (String) originalSelectedTab);
        } else if (hadSelectedTab && originalSelectedTab instanceof Long) {
            editor.putLong("selected_tab", (Long) originalSelectedTab);
        } else if (hadSelectedTab && originalSelectedTab instanceof Float) {
            editor.putFloat("selected_tab", (Float) originalSelectedTab);
        } else if (hadSelectedTab && originalSelectedTab instanceof Boolean) {
            editor.putBoolean("selected_tab", (Boolean) originalSelectedTab);
        } else {
            editor.remove("selected_tab");
        }
        editor.commit();
    }

    @Test
    public void saveAndLoadPreservesUrlsAndSelectedTab() {
        List<String> urls = Arrays.asList(
            "https://example.com/one",
            "https://example.org/two"
        );

        assertTrue(store.save(urls, 1));

        BrowserTabSessionStore.Session restored = store.load("https://fallback.example");
        assertEquals(urls, restored.urls);
        assertEquals(1, restored.selectedIndex);
    }

    @Test
    public void loadDiscardsMalformedSessionAndUsesFallback() {
        preferences.edit().putString("open_tabs", "{not-json")
            .putInt("selected_tab", 7).commit();

        BrowserTabSessionStore.Session restored = store.load("https://fallback.example");

        assertEquals(Arrays.asList("https://fallback.example"), restored.urls);
        assertEquals(0, restored.selectedIndex);
    }

    @Test
    public void loadFiltersNonWebUrlsAndClampsSelectedIndex() {
        preferences.edit()
            .putString("open_tabs",
                "[\"javascript:alert(1)\",\"https://valid.example/page\"]")
            .putInt("selected_tab", 9)
            .commit();

        BrowserTabSessionStore.Session restored = store.load("https://fallback.example");

        assertEquals(Arrays.asList("https://valid.example/page"), restored.urls);
        assertEquals(0, restored.selectedIndex);
    }

    @Test
    public void loadRecoversWhenTabSessionPreferenceHasWrongType() {
        preferences.edit()
            .putInt("open_tabs", 42)
            .putInt("selected_tab", 0)
            .commit();

        BrowserTabSessionStore.Session restored = store.load("https://fallback.example");

        assertEquals(Arrays.asList("https://fallback.example"), restored.urls);
        assertEquals(0, restored.selectedIndex);
    }

    @Test
    public void loadRecoversWhenSelectedTabPreferenceHasWrongType() {
        preferences.edit()
            .putString("open_tabs", "[\"https://valid.example/page\"]")
            .putString("selected_tab", "not-an-integer")
            .commit();

        BrowserTabSessionStore.Session restored = store.load("https://fallback.example");

        assertEquals(Arrays.asList("https://valid.example/page"), restored.urls);
        assertEquals(0, restored.selectedIndex);
    }

    @Test
    public void loadCapsRestoredTabsAtMaximumAndClampsSelection() {
        List<String> urls = new ArrayList<>();
        for (int i = 0; i < BrowserTabSessionStore.MAX_TABS + 2; i++) {
            urls.add("\"https://tab" + i + ".example\"");
        }
        preferences.edit().putString("open_tabs", "[" + join(urls) + "]")
            .putInt("selected_tab", BrowserTabSessionStore.MAX_TABS + 1)
            .commit();

        BrowserTabSessionStore.Session restored = store.load("https://fallback.example");

        assertEquals(BrowserTabSessionStore.MAX_TABS, restored.urls.size());
        assertEquals(BrowserTabSessionStore.MAX_TABS - 1, restored.selectedIndex);
        assertEquals("https://tab7.example", restored.urls.get(7));
    }

    @Test
    public void saveFiltersInvalidUrlsAndRemapsSelectedIndex() {
        List<String> urls = Arrays.asList(
            "javascript:alert(1)",
            "https://first.example",
            "https://selected.example"
        );

        assertTrue(store.save(urls, 2));

        BrowserTabSessionStore.Session restored = store.load("https://fallback.example");
        assertEquals(Arrays.asList(
            "https://first.example",
            "https://selected.example"
        ), restored.urls);
        assertEquals(1, restored.selectedIndex);
    }

    @Test
    public void saveContinuesPastInvalidEntriesUntilMaximumValidTabCount() {
        List<String> urls = new ArrayList<>();
        for (int i = 0; i < BrowserTabSessionStore.MAX_TABS; i++) {
            urls.add("javascript:alert(" + i + ")");
        }
        urls.add("https://valid-after-invalid.example");
        urls.add("https://another-valid.example");

        assertTrue(store.save(urls, BrowserTabSessionStore.MAX_TABS));

        BrowserTabSessionStore.Session restored = store.load("https://fallback.example");
        assertEquals(Arrays.asList("https://valid-after-invalid.example",
            "https://another-valid.example"), restored.urls);
        assertEquals(0, restored.selectedIndex);
    }

    @Test
    public void saveRejectsSessionsWithoutAnyValidWebUrl() {
        assertFalse(store.save(Arrays.asList("javascript:alert(1)", "file:///etc/passwd"), 0));
    }

    private static String join(List<String> quotedValues) {
        StringBuilder result = new StringBuilder();
        for (String value : quotedValues) {
            if (result.length() > 0) result.append(',');
            result.append(value);
        }
        return result.toString();
    }
}
