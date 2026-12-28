package com.pearemichael.syntax;

import android.app.DownloadManager;
import android.content.Context;
import android.database.Cursor;
import android.net.Uri;
import android.os.Environment;
import android.webkit.URLUtil;

import org.json.JSONArray;
import org.json.JSONException;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Host-owned DownloadManager integration; files stay in the app's external-files Downloads directory. */
public final class BrowserDownloadStore {
    private static final String PREFS = "syntax_browser_preferences";
    private static final String KEY_IDS = "browser_download_ids";

    public static final class Download {
        public final long id;
        public final String title;
        public final int status;
        public final long receivedBytes;
        public final long totalBytes;
        public final String mimeType;
        public final int reason;

        private Download(long id, String title, int status, long receivedBytes,
                         long totalBytes, String mimeType, int reason) {
            this.id = id;
            this.title = title;
            this.status = status;
            this.receivedBytes = receivedBytes;
            this.totalBytes = totalBytes;
            this.mimeType = mimeType;
            this.reason = reason;
        }

        public boolean isComplete() {
            return status == DownloadManager.STATUS_SUCCESSFUL;
        }

        public boolean isActive() {
            return status == DownloadManager.STATUS_PENDING
                || status == DownloadManager.STATUS_RUNNING
                || status == DownloadManager.STATUS_PAUSED;
        }
    }

    private final Context context;
    private final DownloadManager manager;

    public BrowserDownloadStore(Context context) {
        this.context = context.getApplicationContext();
        this.manager = (DownloadManager) this.context.getSystemService(Context.DOWNLOAD_SERVICE);
    }

    static String normalizeDownloadUrl(String inputUrl) {
        if (inputUrl == null || inputUrl.trim().isEmpty()) return null;
        try {
            java.net.URI original = new java.net.URI(inputUrl.trim());
            String originalScheme = original.getScheme();
            if (!"http".equalsIgnoreCase(originalScheme)
                && !"https".equalsIgnoreCase(originalScheme)) {
                return null;
            }
            // Reuse the browser's strict IDN/authority parser, but only after
            // confirming the download callback supplied an explicit web scheme.
            String normalized = BrowserAddressResolver.resolveWebAddress(inputUrl.trim());
            if (normalized == null) return null;
            java.net.URI uri = new java.net.URI(normalized);
            String scheme = uri.getScheme();
            int port = uri.getPort();
            if (uri.getHost() == null || uri.getRawAuthority() == null
                || uri.getRawAuthority().endsWith(":") || uri.getUserInfo() != null
                || (!"http".equalsIgnoreCase(scheme) && !"https".equalsIgnoreCase(scheme))
                || (port != -1 && (port < 1 || port > 65535))) {
                return null;
            }
            return uri.toASCIIString();
        } catch (java.net.URISyntaxException ignored) {
            return null;
        }
    }

    public long enqueue(String inputUrl, String userAgent, String mimeType, String contentDisposition) {
        String url = normalizeDownloadUrl(inputUrl);
        if (url == null || manager == null) return -1L;

        String fileName = URLUtil.guessFileName(url, contentDisposition, mimeType);
        fileName = uniqueFileName(fileName, java.util.UUID.randomUUID().toString().replace("-", "").substring(0, 12));
        DownloadManager.Request request = new DownloadManager.Request(Uri.parse(url));
        request.setTitle(fileName);
        request.setDescription("Downloading with SYNTAX");
        if (mimeType != null && !mimeType.trim().isEmpty()) request.setMimeType(mimeType);
        request.setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED);
        request.setDestinationInExternalFilesDir(context, Environment.DIRECTORY_DOWNLOADS, fileName);
        if (userAgent != null && !userAgent.trim().isEmpty()) {
            request.addRequestHeader("User-Agent", userAgent);
        }
        // Do not forward WebView session cookies through DownloadManager redirects.
        // DownloadManager does not expose per-redirect origin checks; forwarding a
        // Cookie header here could disclose credentials to a different redirect host.

        try {
            long id = manager.enqueue(request);
            remember(id);
            return id;
        } catch (IllegalArgumentException | SecurityException error) {
            return -1L;
        }
    }

    public List<Download> getDownloads() {
        if (manager == null) return Collections.emptyList();
        List<Download> results = new ArrayList<>();
        for (long id : readIds()) {
            DownloadManager.Query query = new DownloadManager.Query().setFilterById(id);
            try (Cursor cursor = manager.query(query)) {
                if (cursor == null || !cursor.moveToFirst()) continue;
                results.add(new Download(
                    id,
                    cursor.getString(cursor.getColumnIndexOrThrow(DownloadManager.COLUMN_TITLE)),
                    cursor.getInt(cursor.getColumnIndexOrThrow(DownloadManager.COLUMN_STATUS)),
                    cursor.getLong(cursor.getColumnIndexOrThrow(DownloadManager.COLUMN_BYTES_DOWNLOADED_SO_FAR)),
                    cursor.getLong(cursor.getColumnIndexOrThrow(DownloadManager.COLUMN_TOTAL_SIZE_BYTES)),
                    cursor.getString(cursor.getColumnIndexOrThrow(DownloadManager.COLUMN_MEDIA_TYPE)),
                    cursor.getInt(cursor.getColumnIndexOrThrow(DownloadManager.COLUMN_REASON))));
            }
        }
        return Collections.unmodifiableList(results);
    }

    public boolean cancel(long id) {
        if (manager == null) return false;
        int removed = manager.remove(id);
        forget(id);
        return removed > 0;
    }

    public Uri getCompletedUri(long id) {
        if (manager == null) return null;
        return manager.getUriForDownloadedFile(id);
    }

    public static String sanitizeFileName(String input) {
        String value = input == null ? "" : input.trim();
        StringBuilder safe = new StringBuilder();
        for (int i = 0; i < value.length(); i++) {
            char character = value.charAt(i);
            boolean unsafe = character == '/' || character == '\\'
                || character == ':' || character == '*' || character == '?'
                || character == '"' || character == '<' || character == '>'
                || character == '|' || Character.isISOControl(character);
            safe.append(unsafe ? '_' : character);
        }
        while (safe.length() > 0 && safe.charAt(0) == '.') safe.deleteCharAt(0);
        if (safe.length() == 0) safe.append("download");
        if (safe.length() > 120) safe.setLength(120);
        return safe.toString();
    }

    static String uniqueFileName(String input, String token) {
        String safeName = sanitizeFileName(input);
        String safeToken = token == null ? "" : token.replaceAll("[^A-Za-z0-9]", "");
        if (safeToken.isEmpty()) safeToken = "download";
        if (safeToken.length() > 12) safeToken = safeToken.substring(0, 12);
        String suffix = "-" + safeToken;
        int extensionStart = safeName.lastIndexOf('.');
        if (extensionStart <= 0) extensionStart = safeName.length();
        String base = safeName.substring(0, extensionStart);
        String extension = safeName.substring(extensionStart);
        int maximumBaseLength = 120 - suffix.length() - extension.length();
        if (maximumBaseLength < 1) {
            extension = "";
            maximumBaseLength = 120 - suffix.length();
        }
        if (base.length() > maximumBaseLength) {
            base = base.substring(0, maximumBaseLength);
        }
        return base + suffix + extension;
    }

    private void remember(long id) {
        List<Long> ids = readIds();
        ids.add(id);
        JSONArray array = new JSONArray();
        for (Long value : ids) array.put(value);
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit().putString(KEY_IDS, array.toString()).apply();
    }

    private void forget(long id) {
        List<Long> ids = readIds();
        ids.remove(id);
        JSONArray array = new JSONArray();
        for (Long value : ids) array.put(value);
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit().putString(KEY_IDS, array.toString()).apply();
    }

    private List<Long> readIds() {
        List<Long> ids = new ArrayList<>();
        String raw;
        try {
            raw = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                .getString(KEY_IDS, "[]");
        } catch (ClassCastException ignored) {
            // Wrong-typed tracking metadata is discarded without disrupting browser actions.
            return ids;
        }
        try {
            JSONArray array = new JSONArray(raw);
            for (int i = 0; i < array.length(); i++) {
                long id = array.optLong(i, -1L);
                if (id > 0L && !ids.contains(id)) ids.add(id);
            }
        } catch (JSONException ignored) {
            // Corrupt tracking metadata is ignored; system-managed files are not removed.
        }
        return ids;
    }
}
