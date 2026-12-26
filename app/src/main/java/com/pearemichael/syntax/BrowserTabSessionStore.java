package com.pearemichael.syntax;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONException;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Persists the lightweight URL session for the browser's open tabs. */
public final class BrowserTabSessionStore {
    private static final String PREFS = "syntax_browser_preferences";
    private static final String KEY_TABS = "open_tabs";
    private static final String KEY_SELECTED = "selected_tab";
    public static final int MAX_TABS = 8;

    public static final class Session {
        public final List<String> urls;
        public final int selectedIndex;

        private Session(List<String> urls, int selectedIndex) {
            this.urls = Collections.unmodifiableList(new ArrayList<>(urls));
            this.selectedIndex = selectedIndex;
        }
    }

    private final SharedPreferences preferences;

    public BrowserTabSessionStore(Context context) {
        preferences = context.getApplicationContext()
            .getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    public Session load(String fallbackUrl) {
        String fallback = BrowserAddressResolver.resolveWebAddress(fallbackUrl);
        if (fallback == null) fallback = BrowserAddressResolver.HOME_URL;
        List<String> urls = new ArrayList<>();
        try {
            JSONArray stored = new JSONArray(preferences.getString(KEY_TABS, "[]"));
            for (int i = 0; i < stored.length() && urls.size() < MAX_TABS; i++) {
                Object entry = stored.opt(i);
                if (!(entry instanceof String)) continue;
                String url = BrowserAddressResolver.resolveWebAddress((String) entry);
                if (url != null) urls.add(url);
            }
        } catch (JSONException | ClassCastException ignored) {
            // Damaged or mistyped session data is discarded safely; bookmarks and history are unaffected.
        }
        if (urls.isEmpty()) urls.add(fallback);
        int selected = 0;
        try {
            selected = preferences.getInt(KEY_SELECTED, 0);
        } catch (ClassCastException ignored) {
            // A damaged selection value must not prevent safe URL-session recovery.
        }
        selected = Math.max(0, Math.min(selected, urls.size() - 1));
        return new Session(urls, selected);
    }

    /** Saves up to MAX_TABS valid HTTP(S) tab URLs. Returns false if nothing could be saved. */
    public boolean save(List<String> inputUrls, int selectedIndex) {
        if (inputUrls == null || inputUrls.isEmpty()) return false;
        JSONArray urls = new JSONArray();
        int count = 0;
        int normalizedSelected = -1;
        for (int i = 0; i < inputUrls.size(); i++) {
            if (count >= MAX_TABS) break;
            String normalized = BrowserAddressResolver.resolveWebAddress(inputUrls.get(i));
            if (normalized == null) continue;
            urls.put(normalized);
            if (i == selectedIndex) normalizedSelected = count;
            count++;
        }
        if (count == 0) return false;
        if (normalizedSelected < 0) normalizedSelected = 0;
        return preferences.edit()
            .putString(KEY_TABS, urls.toString())
            .putInt(KEY_SELECTED, normalizedSelected)
            .commit();
    }

    public boolean clear() {
        return preferences.edit().remove(KEY_TABS).remove(KEY_SELECTED).commit();
    }
}
