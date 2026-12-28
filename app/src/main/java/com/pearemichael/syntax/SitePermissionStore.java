package com.pearemichael.syntax;

import android.content.Context;
import android.content.SharedPreferences;
import java.net.URI;
import java.net.URISyntaxException;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/** Stores only explicit, user-remembered per-origin browser permission decisions. */
public final class SitePermissionStore {
    public static final String CAMERA = "camera";
    public static final String MICROPHONE = "microphone";
    public static final String LOCATION = "location";
    private static final String PREFS = "syntax_browser_preferences";
    private static final String KEY = "site_permission_decisions";

    public static final class Decision {
        public final String origin;
        public final String permission;
        public final boolean allowed;

        private Decision(String origin, String permission, boolean allowed) {
            this.origin = origin;
            this.permission = permission;
            this.allowed = allowed;
        }
    }

    private final SharedPreferences preferences;

    public SitePermissionStore(Context context) {
        preferences = context.getApplicationContext()
            .getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    public Boolean getDecision(String inputOrigin, String permission) {
        String origin = normalizeOrigin(inputOrigin);
        if (origin == null || !isSupportedPermission(permission)) return null;
        for (Decision decision : getAll()) {
            if (origin.equals(decision.origin) && permission.equals(decision.permission)) {
                return decision.allowed;
            }
        }
        return null;
    }

    public boolean setDecision(String inputOrigin, String permission, boolean allowed) {
        String origin = normalizeOrigin(inputOrigin);
        if (origin == null || !isSupportedPermission(permission)) return false;
        List<Decision> decisions = new ArrayList<>();
        for (Decision decision : getAll()) {
            if (!origin.equals(decision.origin) || !permission.equals(decision.permission)) {
                decisions.add(decision);
            }
        }
        decisions.add(new Decision(origin, permission, allowed));
        return write(decisions);
    }

    public boolean clearDecision(String inputOrigin, String permission) {
        String origin = normalizeOrigin(inputOrigin);
        if (origin == null || !isSupportedPermission(permission)) return false;
        List<Decision> decisions = new ArrayList<>();
        for (Decision decision : getAll()) {
            if (!origin.equals(decision.origin) || !permission.equals(decision.permission)) {
                decisions.add(decision);
            }
        }
        return write(decisions);
    }

    public List<Decision> getAll() {
        List<Decision> decisions = new ArrayList<>();
        try {
            JSONArray array = new JSONArray(preferences.getString(KEY, "[]"));
            for (int i = 0; i < array.length(); i++) {
                JSONObject item = array.optJSONObject(i);
                if (item == null) continue;
                String origin = normalizeOrigin(item.optString("origin", ""));
                String permission = item.optString("permission", "");
                if (origin == null || !isSupportedPermission(permission)
                    || !item.has("allowed")) continue;
                decisions.add(new Decision(origin, permission, item.optBoolean("allowed")));
            }
        } catch (JSONException ignored) {
            // Invalid preference data is ignored; no permission is implicitly granted.
        }
        return Collections.unmodifiableList(decisions);
    }

    public boolean clearAll() {
        return preferences.edit().remove(KEY).commit();
    }

    private boolean write(List<Decision> decisions) {
        JSONArray array = new JSONArray();
        for (Decision decision : decisions) {
            JSONObject item = new JSONObject();
            try {
                item.put("origin", decision.origin);
                item.put("permission", decision.permission);
                item.put("allowed", decision.allowed);
                array.put(item);
            } catch (JSONException impossible) {
                return false;
            }
        }
        return preferences.edit().putString(KEY, array.toString()).commit();
    }

    private static boolean isSupportedPermission(String permission) {
        return CAMERA.equals(permission) || MICROPHONE.equals(permission)
            || LOCATION.equals(permission);
    }

    private static String normalizeOrigin(String input) {
        if (input == null) return null;
        // Parse the supplied origin itself. Never pass malformed origin text through
        // the address-bar resolver: that resolver intentionally turns invalid input
        // into a search URL, which must never become a remembered permission origin.
        try {
            URI uri = new URI(input.trim());
            String scheme = uri.getScheme();
            String host = uri.getHost();
            int port = uri.getPort();
            if (scheme == null || host == null
                || !"https".equalsIgnoreCase(scheme)
                || uri.getRawAuthority() == null
                || uri.getRawAuthority().endsWith(":")
                || uri.getUserInfo() != null
                || (port != -1 && (port < 1 || port > 65535))) {
                return null;
            }
            boolean defaultPort = port == -1 || port == 443;
            return "https://" + host.toLowerCase(Locale.US)
                + (defaultPort ? "" : ":" + port);
        } catch (URISyntaxException ignored) {
            return null;
        }
    }
}
