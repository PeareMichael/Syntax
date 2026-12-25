package com.pearemichael.syntax;

import android.content.Context;
import android.content.SharedPreferences;

/** Small persistent store for user-owned browser preferences. */
public final class BrowserPreferences {
    private static final String STORE = "syntax_browser_preferences";
    private static final String HOME_PAGE = "home_page";

    private BrowserPreferences() {}

    public static String getHomePage(Context context) {
        return preferences(context).getString(HOME_PAGE, BrowserAddressResolver.HOME_URL);
    }

    public static boolean setHomePage(Context context, String input) {
        String normalized = BrowserAddressResolver.resolveWebAddress(input);
        if (normalized == null) return false;
        return preferences(context).edit().putString(HOME_PAGE, normalized).commit();
    }

    private static SharedPreferences preferences(Context context) {
        return context.getSharedPreferences(STORE, Context.MODE_PRIVATE);
    }
}
