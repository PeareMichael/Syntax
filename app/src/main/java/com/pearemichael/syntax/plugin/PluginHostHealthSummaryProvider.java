package com.pearemichael.syntax.plugin;

import android.content.Context;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.content.pm.PackageInfo;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.os.Build;
import android.webkit.WebView;

import com.pearemichael.syntax.R;

import java.io.File;
import java.nio.file.Files;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TimeZone;

/**
 * Read-only, privacy-filtered operational health projection for protocol v1.
 * It never runs an update check, reads browsing data, or exposes account/user information.
 */
public final class PluginHostHealthSummaryProvider
        implements PluginHostOperationRegistry.HealthSummaryProvider {
    private final Context app;

    public PluginHostHealthSummaryProvider(Context context) {
        if (context == null) throw new IllegalArgumentException("context required");
        app = context.getApplicationContext();
    }

    @Override public Map<String, Object> readSummary(String authenticatedPluginId) {
        if (authenticatedPluginId == null || authenticatedPluginId.trim().isEmpty()) {
            throw new IllegalArgumentException("Authenticated plugin identity required");
        }
        List<Map<String, Object>> subsystems = new ArrayList<>();
        subsystems.add(subsystem("browser", browserStatus()));
        subsystems.add(subsystem("update", updateStatus()));
        subsystems.add(subsystem("plugin_runtime", runtimeStatus()));
        subsystems.add(subsystem("plugin_storage", storageStatus()));
        subsystems.add(subsystem("network", networkStatus()));

        String overall = "ok";
        for (Map<String, Object> item : subsystems) {
            String status = (String) item.get("status");
            if ("unavailable".equals(status)) { overall = "unavailable"; break; }
            if ("degraded".equals(status)) overall = "degraded";
            else if ("unknown".equals(status) && "ok".equals(overall)) overall = "unknown";
        }

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("schemaVersion", 1);
        result.put("checkedAt", utcTimestamp());
        result.put("overallStatus", overall);
        result.put("subsystems", subsystems);
        return result;
    }

    private String browserStatus() {
        try {
            ApplicationInfo info = app.getPackageManager().getApplicationInfo(app.getPackageName(), 0);
            if (!info.enabled) return "unavailable";
            // WebView package presence is a read-only engine availability probe; no page is loaded.
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                return WebView.getCurrentWebViewPackage() == null ? "unavailable" : "ok";
            }
            return "unknown";
        } catch (PackageManager.NameNotFoundException | RuntimeException failure) {
            return "unavailable";
        }
    }

    /** Checks local updater configuration only; it deliberately performs no network request. */
    private String updateStatus() {
        try {
            String pinnedKey = app.getString(R.string.browser_update_public_key);
            if (pinnedKey == null || pinnedKey.trim().isEmpty()) return "unavailable";
            PackageInfo info = app.getPackageManager().getPackageInfo(app.getPackageName(), 0);
            long versionCode = Build.VERSION.SDK_INT >= 28
                    ? info.getLongVersionCode() : info.versionCode;
            return versionCode > 0 ? "ok" : "unavailable";
        } catch (PackageManager.NameNotFoundException | RuntimeException failure) {
            return "unavailable";
        }
    }

    private String runtimeStatus() {
        if (AndroidXPluginRuntime.isRuntimeActive()) return "ok";
        try {
            return AndroidXPluginRuntime.isRuntimeSupported() ? "unknown" : "unavailable";
        } catch (RuntimeException failure) {
            return "unavailable";
        }
    }

    private String storageStatus() {
        try {
            File files = app.getFilesDir();
            if (files == null || Files.isSymbolicLink(files.toPath())
                    || !Files.isDirectory(files.toPath()) || !files.canRead() || !files.canWrite()) {
                return "unavailable";
            }
            File root = new File(files, "plugin-private-data");
            if (Files.isSymbolicLink(root.toPath())) return "unavailable";
            if (root.exists() && (!Files.isDirectory(root.toPath()) || !root.canRead() || !root.canWrite())) {
                return "unavailable";
            }
            return "ok";
        } catch (Exception failure) {
            return "unavailable";
        }
    }

    private String networkStatus() {
        try {
            ConnectivityManager manager = (ConnectivityManager)
                    app.getSystemService(Context.CONNECTIVITY_SERVICE);
            if (manager == null || Build.VERSION.SDK_INT < Build.VERSION_CODES.M) return "unknown";
            Network active = manager.getActiveNetwork();
            if (active == null) return "degraded";
            NetworkCapabilities capabilities = manager.getNetworkCapabilities(active);
            if (capabilities == null || !capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)) {
                return "degraded";
            }
            return capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
                    ? "ok" : "degraded";
        } catch (RuntimeException failure) {
            return "unknown";
        }
    }

    private static Map<String, Object> subsystem(String id, String status) {
        Map<String, Object> item = new LinkedHashMap<>();
        item.put("id", id);
        item.put("status", status);
        return item;
    }

    private static String utcTimestamp() {
        SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US);
        format.setTimeZone(TimeZone.getTimeZone("UTC"));
        return format.format(new Date());
    }
}
