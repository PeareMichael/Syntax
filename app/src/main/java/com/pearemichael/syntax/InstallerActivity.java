package com.pearemichael.syntax;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.pm.PackageInfo;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.TextView;

import java.lang.ref.WeakReference;
import android.widget.Toast;

/**
 * Dedicated, native SYNTAX host-app installer dashboard.
 * The host updater remains separate from the Plugin Management System.
 */
public final class InstallerActivity extends Activity {
    private static final int BG = Color.rgb(0, 0, 0);
    private static final int SURFACE = Color.rgb(8, 14, 9);
    private static final int GREEN = Color.rgb(57, 255, 20);
    private static final int GREEN_DARK = Color.rgb(25, 117, 43);
    private static final int TEXT = Color.rgb(220, 255, 214);
    private static final int MUTED = Color.rgb(112, 154, 105);
    private static final int REQUEST_INSTALL_PERMISSION = 8101;
    private static final int REQUEST_INSTALL_RESULT = 8102;
    private static final String PREFS = BrowserUpdateInstaller.PENDING_PREFERENCES;
    private static final String KEY_URI = BrowserUpdateInstaller.PENDING_URI_KEY;
    private static final String KEY_VERSION_CODE = "pending.versionCode";
    private static final String KEY_VERSION_NAME = "pending.versionName";
    private static final String KEY_DIGEST = "pending.sha256";
    private static final String KEY_RELEASE_NOTES = "pending.releaseNotes";

    private LinearLayout root;
    private LinearLayout content;
    private ProgressBar activityProgress;
    private TextView statusValue;
    private TextView versionValue;
    private TextView packageValue;
    private TextView detailValue;
    private TextView progressText;
    private int progressPercent = -1;
    private Button cancelButton;
    private volatile boolean cancelRequested;
    private boolean downloadInProgress;
    private DownloadSession downloadSession;
    private Button checkButton;
    private Button downloadButton;
    private Button installButton;
    private Button retryButton;
    private Uri pendingUri;
    private long pendingVersionCode;
    private String pendingVersionName;
    private String pendingDigest;
    private String pendingReleaseNotes = "";
    private BrowserUpdateManifest availableUpdate;
    private boolean busy;
    private String activePanel = "Overview";
    private String lastStatus = "Ready to check for updates.";

    /**
     * Retained across Activity configuration changes. The worker owns only application
     * context and immutable manifest data; it never captures an Activity or its Views.
     */
    static final class DownloadSession implements BrowserUpdateInstaller.ProgressListener {
        private static final Handler MAIN = new Handler(Looper.getMainLooper());
        private final android.content.Context appContext;
        private final BrowserUpdateManifest update;
        private final DownloadOperation operation;
        private volatile boolean cancelRequested;
        private volatile boolean finished;
        private volatile int percent = -1;
        private volatile String status = "Preparing update download…";
        private volatile Uri verifiedUri;
        private volatile Exception failure;
        private WeakReference<InstallerActivity> activity = new WeakReference<>(null);
        private Thread worker;

        interface DownloadOperation {
            Uri execute(android.content.Context context, BrowserUpdateManifest manifest,
                        BrowserUpdateInstaller.ProgressListener listener) throws Exception;
        }

        DownloadSession(android.content.Context context, BrowserUpdateManifest manifest) {
            this(context, manifest, BrowserUpdateInstaller::downloadAndVerify);
        }

        DownloadSession(android.content.Context context, BrowserUpdateManifest manifest,
                        DownloadOperation operation) {
            android.content.Context app = context.getApplicationContext();
            appContext = app == null ? context : app;
            update = manifest;
            this.operation = operation;
            if (operation == null) throw new IllegalArgumentException("Download operation is required.");
        }

        synchronized void attach(InstallerActivity owner) {
            activity = new WeakReference<>(owner);
            publish();
        }

        synchronized void detach(InstallerActivity owner) {
            if (activity.get() == owner) activity.clear();
        }

        void start() {
            synchronized (this) {
                if (worker != null) throw new IllegalStateException("Download session already started.");
                worker = new Thread(this::run, "syntax-installer-download");
                worker.start();
            }
        }

        private final Object stateLock = new Object();

        void requestCancel() {
            boolean accepted;
            synchronized (stateLock) {
                accepted = !finished && !cancelRequested;
                if (accepted) {
                    cancelRequested = true;
                    status = "Cancelling download safely…";
                }
            }
            if (accepted) publish();
        }

        boolean isFinished() { return finished; }
        boolean isCancelRequested() { return cancelRequested; }
        synchronized boolean isWorkerAlive() { return worker != null && worker.isAlive(); }
        int getPercent() { return percent; }
        String getStatus() { return status; }
        Uri getVerifiedUri() { return verifiedUri; }
        Exception getFailure() { return failure; }
        BrowserUpdateManifest getUpdate() { return update; }

        @Override public void onProgress(String stage, int value, long completed, long total) {
            percent = value;
            status = value >= 0
                ? stage + ": " + value + "% (" + completed + " / " + total + " bytes)"
                : stage + "…";
            publish();
        }

        @Override public boolean isCancelled() { return cancelRequested; }

        private void run() {
            Uri result = null;
            Exception problem = null;
            try {
                result = operation.execute(appContext, update, this);
            } catch (Exception error) {
                problem = error;
            }

            // Cancellation and the durable preference commit share one lock. Exactly one
            // transition wins: cancellation discards the new file, or persistence commits
            // and marks the session finished before a later cancel request can be accepted.
            synchronized (stateLock) {
                if (cancelRequested) {
                    if (result != null) {
                        BrowserUpdateInstaller.discardRetainedUpdate(appContext, result);
                    }
                    result = null;
                    problem = new InterruptedException("Update verification cancelled.");
                } else if (problem == null
                        && !persistPendingUpdate(appContext, result, update.versionCode,
                                update.versionName, update.sha256, update.releaseNotes)) {
                    if (result != null) {
                        BrowserUpdateInstaller.discardRetainedUpdate(appContext, result);
                    }
                    result = null;
                    problem = new java.io.IOException("Verified update could not be saved for recovery.");
                }

                verifiedUri = result;
                failure = problem;
                finished = true;
                if (problem instanceof InterruptedException) status = "Download cancelled safely.";
                else if (problem != null) status = "Download or verification failed: " + safeFailureMessage(problem);
                else status = "Update " + update.versionName + " verified and retained.";
            }
            publish();
        }

        private void publish() {
            MAIN.post(() -> {
                InstallerActivity owner;
                synchronized (DownloadSession.this) { owner = activity.get(); }
                if (owner != null && !owner.isFinishing() && !owner.isDestroyed()) {
                    owner.onDownloadSessionChanged(this);
                }
            });
        }

        private static String safeFailureMessage(Exception error) {
            return error.getMessage() == null ? error.getClass().getSimpleName() : error.getMessage();
        }
    }

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(BG);
        getWindow().setNavigationBarColor(BG);
        loadPending();
        if (state != null) {
            activePanel = state.getString("panel", activePanel);
            lastStatus = state.getString("status", lastStatus);
        }
        Object retained = getLastNonConfigurationInstance();
        if (retained instanceof DownloadSession) {
            downloadSession = (DownloadSession) retained;
            downloadInProgress = !downloadSession.isFinished();
            cancelRequested = downloadSession.isCancelRequested();
            busy = downloadInProgress;
            progressPercent = downloadSession.getPercent();
            lastStatus = downloadSession.getStatus();
            downloadSession.attach(this);
        }
        render();
        if (getIntent() != null && getIntent().getBooleanExtra(
                SyntaxAutoUpdateWorker.EXTRA_INSTALL_FROM_UPDATE, false) && pendingUri != null) {
            getIntent().removeExtra(SyntaxAutoUpdateWorker.EXTRA_INSTALL_FROM_UPDATE);
            new Handler(Looper.getMainLooper()).post(this::prepareInstall);
        }
    }

    @Override public Object onRetainNonConfigurationInstance() {
        return downloadSession != null && !downloadSession.isFinished() ? downloadSession : null;
    }

    private void onDownloadSessionChanged(DownloadSession session) {
        if (downloadSession != session) return;
        cancelRequested = session.isCancelRequested();
        progressPercent = session.getPercent();
        lastStatus = session.getStatus();
        if (session.isFinished()) {
            downloadSession = null;
            downloadInProgress = false;
            cancelRequested = false;
            busy = false;
            Exception problem = session.getFailure();
            if (problem instanceof InterruptedException) {
                lastStatus = pendingUri == null
                    ? "Download cancelled. No new package was retained."
                    : "Download cancelled. Your previously verified package remains available.";
            } else if (problem != null) {
                lastStatus = "Download or verification failed: " + safeMessage(problem);
            } else {
                BrowserUpdateManifest update = session.getUpdate();
                pendingUri = session.getVerifiedUri();
                pendingVersionCode = update.versionCode;
                pendingVersionName = update.versionName;
                pendingDigest = update.sha256;
                lastStatus = "Update " + update.versionName + " verified and retained. Ready for Android installation.";
            }
            activePanel = "Overview";
            render();
            return;
        }
        downloadInProgress = true;
        busy = true;
        if (activityProgress != null) {
            activityProgress.setVisibility(View.VISIBLE);
            activityProgress.setIndeterminate(progressPercent < 0);
            if (progressPercent >= 0) activityProgress.setProgress(progressPercent);
        }
        if (progressText != null) {
            progressText.setVisibility(View.VISIBLE);
            progressText.setText(lastStatus);
        }
        if (cancelButton != null) {
            cancelButton.setVisibility(View.VISIBLE);
            setButtonEnabled(cancelButton, !cancelRequested);
        }
    }

    private void loadPending() {
        android.content.SharedPreferences prefs = getSharedPreferences(PREFS, MODE_PRIVATE);
        java.util.Map<String, ?> stored = prefs.getAll();
        Object uriValue = stored.get(KEY_URI);
        Object versionCodeValue = stored.get(KEY_VERSION_CODE);
        Object versionNameValue = stored.get(KEY_VERSION_NAME);
        Object digestValue = stored.get(KEY_DIGEST);
        pendingUri = uriValue instanceof String ? Uri.parse((String) uriValue) : null;
        pendingVersionCode = versionCodeValue instanceof Long ? (Long) versionCodeValue : 0L;
        pendingVersionName = versionNameValue instanceof String ? (String) versionNameValue : null;
        pendingDigest = digestValue instanceof String ? (String) digestValue : null;
        Object notesValue = stored.get(KEY_RELEASE_NOTES);
        pendingReleaseNotes = notesValue instanceof String
            ? BrowserUpdateManifest.sanitizeReleaseNotes((String) notesValue) : "";
        boolean validDigest = pendingDigest != null
            && pendingDigest.matches("(?i)[0-9a-f]{64}");
        boolean validUri = pendingUri != null
            && "content".equals(pendingUri.getScheme())
            && (getPackageName() + ".updates").equals(pendingUri.getAuthority());
        if (!validUri || pendingVersionCode <= 0L || pendingVersionName == null || !validDigest) {
            clearPending();
            return;
        }
        try {
            PackageInfo installed;
            if (Build.VERSION.SDK_INT >= 33) {
                installed = getPackageManager().getPackageInfo(getPackageName(),
                    android.content.pm.PackageManager.PackageInfoFlags.of(0));
            } else {
                //noinspection deprecation
                installed = getPackageManager().getPackageInfo(getPackageName(), 0);
            }
            long installedCode = Build.VERSION.SDK_INT >= 28
                ? installed.getLongVersionCode() : installed.versionCode;
            BrowserUpdateInstallResult.Outcome outcome = BrowserUpdateInstallResult.classify(
                pendingVersionCode, pendingVersionName, installedCode, installed.versionName);
            if (outcome == BrowserUpdateInstallResult.Outcome.INSTALLED
                || outcome == BrowserUpdateInstallResult.Outcome.NEWER_VERSION_PRESENT) {
                clearPending();
                lastStatus = "The retained update is already installed; no retry is needed.";
                return;
            }
        } catch (android.content.pm.PackageManager.NameNotFoundException error) {
            clearPending();
            lastStatus = "The installed SYNTAX package could not be verified. The retained update was discarded.";
            return;
        }
        java.io.File retained = new java.io.File(getCacheDir(), "verified-updates");
        // A persisted content URI is useful only while its private cached package still exists.
        String fileName = pendingUri.getLastPathSegment();
        boolean safeFileName = BrowserUpdateInstaller.isSafeRetainedFilename(fileName);
        java.io.File packageFile = safeFileName ? new java.io.File(retained, fileName) : null;
        if (packageFile == null || !packageFile.isFile() || !packageFile.canRead()) {
            clearPending();
            lastStatus = "The retained update package is no longer available. Check for updates to download it again.";
        } else {
            lastStatus = "A verified update is retained and ready for installation.";
        }
    }

    /**
     * Persists a verified update using application-scoped state, not Activity callback timing.
     * The synchronous commit ensures a recreated Activity can recover the package immediately.
     */
    static boolean persistPendingUpdate(android.content.Context context, Uri uri,
                                        long versionCode, String versionName, String digest) {
        return persistPendingUpdate(context, uri, versionCode, versionName, digest, "");
    }

    static boolean persistPendingUpdate(android.content.Context context, Uri uri,
                                        long versionCode, String versionName, String digest,
                                        String releaseNotes) {
        if (context == null || uri == null || !"content".equals(uri.getScheme())
                || versionCode <= 0L || versionName == null
                || !versionName.matches("[A-Za-z0-9][A-Za-z0-9._+-]{0,63}")
                || digest == null || !digest.matches("(?i)[0-9a-f]{64}")) {
            return false;
        }
        android.content.Context app = context.getApplicationContext();
        if (app == null) app = context;
        String authority = app.getPackageName() + ".updates";
        if (!authority.equals(uri.getAuthority())
                || !BrowserUpdateInstaller.isSafeRetainedFilename(uri.getLastPathSegment())) {
            return false;
        }
        try {
            java.io.File directory = new java.io.File(app.getCacheDir(), "verified-updates").getCanonicalFile();
            java.io.File archive = new java.io.File(directory, uri.getLastPathSegment()).getCanonicalFile();
            if (!directory.equals(archive.getParentFile()) || !archive.isFile()
                    || !archive.canRead() || archive.length() <= 0L
                    || !BrowserUpdateManifest.isWithinApkSizeLimit(archive.length())) {
                return false;
            }
            Uri expected = androidx.core.content.FileProvider.getUriForFile(app, authority, archive);
            if (!expected.equals(uri)) return false;
            android.content.SharedPreferences prefs = app.getSharedPreferences(PREFS, MODE_PRIVATE);
            java.util.Map<String, ?> previousValues = prefs.getAll();
            String safeNotes = BrowserUpdateManifest.sanitizeReleaseNotes(releaseNotes);
            boolean committed = prefs.edit()
                .putString(KEY_URI, uri.toString())
                .putLong(KEY_VERSION_CODE, versionCode)
                .putString(KEY_VERSION_NAME, versionName)
                .putString(KEY_DIGEST, digest)
                .putString(KEY_RELEASE_NOTES, safeNotes)
                .commit();
            if (committed) return true;

            // SharedPreferences updates its in-memory map even when the disk commit fails.
            // Restore the previous pending package immediately so this process cannot expose
            // metadata for the new archive after the caller discards that archive.
            android.content.SharedPreferences.Editor rollback = prefs.edit()
                .remove(KEY_URI)
                .remove(KEY_VERSION_CODE)
                .remove(KEY_VERSION_NAME)
                .remove(KEY_DIGEST);
            restorePreferenceValue(rollback, KEY_URI, previousValues.get(KEY_URI));
            restorePreferenceValue(rollback, KEY_VERSION_CODE, previousValues.get(KEY_VERSION_CODE));
            restorePreferenceValue(rollback, KEY_VERSION_NAME, previousValues.get(KEY_VERSION_NAME));
            restorePreferenceValue(rollback, KEY_DIGEST, previousValues.get(KEY_DIGEST));
            rollback.commit();
            return false;
        } catch (java.io.IOException | IllegalArgumentException error) {
            return false;
        }
    }

    private static void restorePreferenceValue(android.content.SharedPreferences.Editor editor,
                                                String key, Object value) {
        if (value instanceof String) editor.putString(key, (String) value);
        else if (value instanceof Long) editor.putLong(key, (Long) value);
        else if (value instanceof Integer) editor.putInt(key, (Integer) value);
        else if (value instanceof Boolean) editor.putBoolean(key, (Boolean) value);
        else if (value instanceof Float) editor.putFloat(key, (Float) value);
        else if (value instanceof java.util.Set<?>) {
            java.util.Set<String> strings = new java.util.HashSet<>();
            for (Object item : (java.util.Set<?>) value) {
                if (item instanceof String) strings.add((String) item);
            }
            editor.putStringSet(key, strings);
        }
    }

    private void clearPending() {
        // Remove only the exact app-private retained package before dropping its metadata.
        BrowserUpdateInstaller.discardRetainedUpdate(getApplicationContext(), pendingUri);
        pendingUri = null;
        pendingVersionCode = 0L;
        pendingVersionName = null;
        pendingDigest = null;
        pendingReleaseNotes = "";
        getSharedPreferences(PREFS, MODE_PRIVATE).edit().clear().apply();
    }

    private void render() {
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(BG);
        root.setPadding(dp(16), dp(10), dp(16), dp(12));
        if (Build.VERSION.SDK_INT >= 30) {
            getWindow().setDecorFitsSystemWindows(false);
            getWindow().setStatusBarContrastEnforced(false);
            getWindow().setNavigationBarContrastEnforced(false);
            root.setOnApplyWindowInsetsListener((view, insets) -> {
                android.graphics.Insets safe = insets.getInsets(
                    android.view.WindowInsets.Type.systemBars()
                        | android.view.WindowInsets.Type.displayCutout());
                view.setPadding(dp(16) + safe.left, dp(10) + safe.top,
                    dp(16) + safe.right, dp(12) + safe.bottom);
                return insets;
            });
        }

        LinearLayout header = new LinearLayout(this);
        header.setGravity(Gravity.CENTER_VERTICAL);
        Button back = button("‹", false);
        back.setTextSize(30);
        back.setContentDescription("Back to browser");
        header.addView(back, new LinearLayout.LayoutParams(dp(48), dp(48)));
        back.setOnClickListener(v -> finish());
        LinearLayout heading = new LinearLayout(this);
        heading.setOrientation(LinearLayout.VERTICAL);
        heading.setPadding(dp(12), 0, 0, 0);
        TextView title = text("INSTALLER & UPDATES", 18, GREEN, true);
        TextView subtitle = text("SYNTAX SYSTEM CONTROL", 10, MUTED, true);
        heading.addView(title);
        heading.addView(subtitle);
        header.addView(heading, new LinearLayout.LayoutParams(0, -2, 1f));
        root.addView(header);

        LinearLayout tabs = new LinearLayout(this);
        tabs.setPadding(0, dp(12), 0, dp(12));
        addTab(tabs, "Overview");
        addTab(tabs, "Package");
        addTab(tabs, "Security");
        root.addView(tabs);

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(0, 0, 0, dp(12));
        scroll.addView(content);
        root.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1f));

        activityProgress = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
        activityProgress.setMax(100);
        activityProgress.setContentDescription("Update download progress");
        activityProgress.setProgressTintList(android.content.res.ColorStateList.valueOf(GREEN));
        activityProgress.setIndeterminateTintList(android.content.res.ColorStateList.valueOf(GREEN));
        activityProgress.setIndeterminate(busy && progressPercent < 0);
        if (progressPercent >= 0) activityProgress.setProgress(progressPercent);
        activityProgress.setVisibility(busy ? View.VISIBLE : View.GONE);
        root.addView(activityProgress, new LinearLayout.LayoutParams(-1, dp(4)));
        progressText = text(busy ? lastStatus : "", 10, MUTED, false);
        progressText.setPadding(dp(2), dp(5), dp(2), 0);
        progressText.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
        progressText.setVisibility(busy ? View.VISIBLE : View.GONE);
        root.addView(progressText);
        cancelButton = button("Cancel download", false);
        cancelButton.setVisibility(downloadInProgress ? View.VISIBLE : View.GONE);
        setButtonEnabled(cancelButton, downloadInProgress && !cancelRequested);
        cancelButton.setOnClickListener(v -> {
            if (downloadSession != null) downloadSession.requestCancel();
        });
        LinearLayout.LayoutParams cancelParams = new LinearLayout.LayoutParams(-1, dp(48));
        cancelParams.topMargin = dp(6);
        root.addView(cancelButton, cancelParams);

        setContentView(root);
        renderPanel();
    }

    private void addTab(LinearLayout row, String name) {
        boolean selected = activePanel.equals(name);
        Button tab = button(name, selected);
        tab.setTextSize(12);
        tab.setSelected(selected);
        tab.setContentDescription(name + " tab, " + (selected ? "selected" : "not selected"));
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(0, dp(48), 1f);
        params.rightMargin = dp(5);
        row.addView(tab, params);
        tab.setOnClickListener(v -> {
            activePanel = name;
            render();
        });
    }

    private void renderPanel() {
        content.removeAllViews();
        if ("Package".equals(activePanel)) {
            renderPackagePanel();
        } else if ("Security".equals(activePanel)) {
            renderSecurityPanel();
        } else {
            renderOverviewPanel();
        }
    }

    private void renderOverviewPanel() {
        card("INSTALLED VERSION", currentVersion());
        card("UPDATE STATUS", lastStatus);
        card("INSTALLER STATE", pendingUri == null
            ? "No verified update package is waiting."
            : "Verified package " + pendingVersionName + " is retained for Android installation.");
        String notes = availableUpdate != null ? availableUpdate.releaseNotes : pendingReleaseNotes;
        if (availableUpdate != null || !notes.isEmpty()) {
            card("WHAT'S CHANGING", notes.isEmpty()
                ? "The publisher has not provided release notes for this version."
                : notes);
        }

        checkButton = button(busy ? "Checking…" : "Check for updates", true);
        addAction(checkButton);
        setButtonEnabled(checkButton, !busy);
        checkButton.setOnClickListener(v -> checkForUpdates());

        downloadButton = button(busy ? "Working…" : "Download and verify update", false);
        addAction(downloadButton);
        setButtonEnabled(downloadButton, !busy && availableUpdate != null);
        downloadButton.setOnClickListener(v -> downloadUpdate());

        installButton = button("Install verified update", false);
        addAction(installButton);
        setButtonEnabled(installButton, !busy && pendingUri != null);
        installButton.setOnClickListener(v -> prepareInstall());

        retryButton = button("Retry installation", false);
        addAction(retryButton);
        setButtonEnabled(retryButton, !busy && pendingUri != null);
        retryButton.setOnClickListener(v -> prepareInstall());

        TextView note = text("SYNTAX verifies the signed release manifest, APK digest, package identity, version and installed signing certificate before Android receives the package. Android's own confirmation remains required.", 12, MUTED, false);
        note.setPadding(dp(4), dp(14), dp(4), dp(4));
        content.addView(note);
    }

    private void renderPackagePanel() {
        card("PACKAGE ID", BrowserUpdateManifest.EXPECTED_PACKAGE);
        card("INSTALLED VERSION", currentVersion());
        card("AVAILABLE RELEASE", availableUpdate == null
            ? "No newer signed release is currently selected."
            : availableUpdate.versionName + " (version code " + availableUpdate.versionCode + ")");
        card("RETAINED UPDATE", pendingUri == null
            ? "None — download and verification must complete before installation."
            : pendingVersionName + " (version code " + pendingVersionCode + ")");
        card("VERIFIED SHA-256", pendingDigest == null ? "Not available until a package is verified." : pendingDigest);
        if (!pendingReleaseNotes.isEmpty()) card("WHAT'S CHANGING", pendingReleaseNotes);
        card("PACKAGE LOCATION", pendingUri == null ? "No retained package" : "Private app update cache via FileProvider");
        card("DOWNLOAD / VERIFICATION", downloadInProgress ? lastStatus
            : pendingUri != null ? "Previously verified. Final digest, package identity and signer checks run again before Android confirmation."
            : "Waiting for a signed update to be selected.");
        Button install = button("Continue to Android installer", true);
        addAction(install);
        setButtonEnabled(install, pendingUri != null && !busy);
        install.setOnClickListener(v -> prepareInstall());
        Button back = button("Back to overview", false);
        addAction(back);
        back.setOnClickListener(v -> { activePanel = "Overview"; render(); });
    }

    private void renderSecurityPanel() {
        boolean installPermission = Build.VERSION.SDK_INT < 26
            || getPackageManager().canRequestPackageInstalls();
        card("PUBLISHER TRUST", availableUpdate != null
            ? "VERIFIED — the selected release manifest signature matches the public key pinned in this app."
            : "NOT YET VERIFIED — check for updates to validate the official release manifest.");
        card("APK INTEGRITY", pendingUri != null
            ? "PREVIOUSLY VERIFIED — the retained APK digest is rechecked before installation hand-off."
            : "PENDING — the APK digest is checked after download, before installation is offered.");
        card("PACKAGE IDENTITY", "The APK package name and version must match the signed SYNTAX manifest.");
        card("SIGNING IDENTITY", pendingUri != null
            ? "PREVIOUSLY VERIFIED — the retained APK signer is rechecked against the installed app before hand-off."
            : "PENDING — the downloaded APK signer is compared with the installed app before hand-off.");
        card("INSTALL PERMISSION", installPermission
            ? "AVAILABLE — Android allows SYNTAX to request package installation. System confirmation is still required."
            : "NOT ENABLED — Android must grant this app permission before the system installer can be opened.");
        card("FINAL INSTALLATION", "ANDROID CONTROLLED — Android's system installer presents the required user confirmation. SYNTAX never installs silently.");
        Button back = button("Back to overview", false);
        addAction(back);
        back.setOnClickListener(v -> { activePanel = "Overview"; render(); });
    }

    private void card(String heading, String value) {
        LinearLayout panel = new LinearLayout(this);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setPadding(dp(14), dp(12), dp(14), dp(12));
        GradientDrawable shape = rounded(SURFACE, dp(16));
        shape.setStroke(dp(1), GREEN_DARK);
        panel.setBackground(shape);
        TextView label = text(heading, 10, MUTED, true);
        TextView body = text(value, 14, TEXT, false);
        body.setPadding(0, dp(7), 0, 0);
        panel.addView(label);
        panel.addView(body);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, -2);
        params.bottomMargin = dp(10);
        content.addView(panel, params);
    }

    private void addAction(Button action) {
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, dp(48));
        params.topMargin = dp(5);
        params.bottomMargin = dp(5);
        content.addView(action, params);
    }

    private void checkForUpdates() {
        if (busy) return;
        setBusy(true, "Checking the official SYNTAX release and verifying its publisher signature…");
        new Thread(() -> {
            BrowserUpdateManifest result = null;
            Exception failure = null;
            try { result = BrowserUpdateChecker.checkForUpdate(getApplicationContext()); }
            catch (Exception error) { failure = error; }
            BrowserUpdateManifest update = result;
            Exception problem = failure;
            runOnUiThread(() -> {
                if (isFinishing() || isDestroyed()) return;
                setBusy(false, null);
                if (problem != null) {
                    availableUpdate = null;
                    lastStatus = "Update check failed: " + safeMessage(problem);
                } else if (update == null) {
                    availableUpdate = null;
                    lastStatus = "SYNTAX is up to date. No newer signed release is available.";
                } else {
                    availableUpdate = update;
                    lastStatus = "Version " + update.versionName + " is available and its publisher signature is valid.";
                }
                activePanel = "Overview";
                render();
            });
        }, "syntax-installer-check").start();
    }

    private void downloadUpdate() {
        if (busy || availableUpdate == null || downloadSession != null) return;
        downloadSession = new DownloadSession(getApplicationContext(), availableUpdate);
        downloadInProgress = true;
        cancelRequested = false;
        progressPercent = -1;
        setBusy(true, "Downloading the release APK. Verification will run before installation is offered.");
        downloadSession.attach(this);
        downloadSession.start();
    }

    private void prepareInstall() {
        if (pendingUri == null || busy) return;
        if (Build.VERSION.SDK_INT >= 26 && !getPackageManager().canRequestPackageInstalls()) {
            new AlertDialog.Builder(this)
                .setTitle("Allow update installation")
                .setMessage("Android requires you to allow SYNTAX to request installation. You can change this permission in system settings.")
                .setNegativeButton("Not now", null)
                .setPositiveButton("Open settings", (dialog, which) -> {
                    Intent settings = new Intent(android.provider.Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                        Uri.parse("package:" + getPackageName()));
                    startActivityForResult(settings, REQUEST_INSTALL_PERMISSION);
                }).show();
            return;
        }
        launchInstaller();
    }

    private void launchInstaller() {
        if (pendingUri == null || busy) return;
        final Uri candidate = pendingUri;
        final long versionCode = pendingVersionCode;
        final String versionName = pendingVersionName;
        final String digest = pendingDigest;
        setBusy(true, "Rechecking the retained package, digest, package identity and signing certificate…");
        new Thread(() -> {
            Exception failure = null;
            try {
                BrowserUpdateInstaller.verifyRetainedUpdate(
                    getApplicationContext(), candidate, versionCode, versionName, digest);
            } catch (Exception error) {
                failure = error;
            }
            Exception problem = failure;
            runOnUiThread(() -> {
                if (isFinishing() || isDestroyed()) return;
                setBusy(false, null);
                if (problem != null) {
                    clearPending();
                    lastStatus = "Retained update failed its final security check and was discarded: "
                        + safeMessage(problem);
                    render();
                    return;
                }
                openAndroidInstaller(candidate);
            });
        }, "syntax-installer-final-verification").start();
    }

    private void openAndroidInstaller(Uri verifiedUri) {
        Intent installer = new Intent(Intent.ACTION_INSTALL_PACKAGE);
        installer.setDataAndType(verifiedUri, "application/vnd.android.package-archive");
        installer.putExtra(Intent.EXTRA_RETURN_RESULT, true);
        installer.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        try {
            startActivityForResult(installer, REQUEST_INSTALL_RESULT);
            lastStatus = "Android package installer opened. Complete or cancel its confirmation to return here.";
            render();
        } catch (android.content.ActivityNotFoundException | SecurityException error) {
            lastStatus = "Android installer could not be opened. The verified package is retained for retry.";
            render();
        }
    }

    @Override protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQUEST_INSTALL_PERMISSION) {
            if (Build.VERSION.SDK_INT < 26 || getPackageManager().canRequestPackageInstalls()) {
                launchInstaller();
            } else {
                lastStatus = "Installation permission was not enabled. The verified package remains available.";
                render();
            }
        } else if (requestCode == REQUEST_INSTALL_RESULT) {
            verifyInstallOutcome(resultCode);
        }
    }

    private void verifyInstallOutcome(int resultCode) {
        if (pendingVersionCode <= 0L || pendingVersionName == null) return;
        try {
            PackageInfo info;
            if (Build.VERSION.SDK_INT >= 33) {
                info = getPackageManager().getPackageInfo(getPackageName(),
                    android.content.pm.PackageManager.PackageInfoFlags.of(0));
            } else {
                //noinspection deprecation
                info = getPackageManager().getPackageInfo(getPackageName(), 0);
            }
            long installed = Build.VERSION.SDK_INT >= 28 ? info.getLongVersionCode() : info.versionCode;
            String installedName = info.versionName;
            BrowserUpdateInstallResult.Outcome outcome = BrowserUpdateInstallResult.classify(
                pendingVersionCode, pendingVersionName, installed, installedName);
            if (outcome == BrowserUpdateInstallResult.Outcome.INSTALLED
                || outcome == BrowserUpdateInstallResult.Outcome.NEWER_VERSION_PRESENT) {
                clearPending();
                lastStatus = "Installation verified. Installed version: " + installedName + ".";
            } else {
                lastStatus = resultCode == RESULT_CANCELED
                    ? "Installation was cancelled. The verified package is retained so you can retry."
                    : "The requested version is not installed. The verified package is retained for retry.";
            }
        } catch (android.content.pm.PackageManager.NameNotFoundException error) {
            lastStatus = "Could not verify the installed SYNTAX package. The pending update was retained.";
        }
        render();
    }

    private void setButtonEnabled(Button button, boolean enabled) {
        if (button == null) return;
        button.setEnabled(enabled);
        button.setAlpha(enabled ? 1f : 0.42f);
    }

    private void setBusy(boolean value, String status) {
        busy = value;
        if (status != null) lastStatus = status;
        if (value) progressPercent = -1;
        if (activityProgress != null) {
            activityProgress.setVisibility(value ? View.VISIBLE : View.GONE);
            activityProgress.setIndeterminate(value && progressPercent < 0);
            if (progressPercent >= 0) activityProgress.setProgress(progressPercent);
        }
        if (progressText != null) {
            progressText.setVisibility(value ? View.VISIBLE : View.GONE);
            progressText.setText(lastStatus);
        }
        if (cancelButton != null) {
            cancelButton.setVisibility(downloadInProgress ? View.VISIBLE : View.GONE);
            setButtonEnabled(cancelButton, downloadInProgress && !cancelRequested);
        }
        if (content != null) renderPanel();
    }

    private String currentVersion() {
        try {
            PackageInfo info;
            if (Build.VERSION.SDK_INT >= 33) {
                info = getPackageManager().getPackageInfo(getPackageName(),
                    android.content.pm.PackageManager.PackageInfoFlags.of(0));
            } else {
                //noinspection deprecation
                info = getPackageManager().getPackageInfo(getPackageName(), 0);
            }
            long code = Build.VERSION.SDK_INT >= 28 ? info.getLongVersionCode() : info.versionCode;
            return info.versionName + " (code " + code + ")";
        } catch (android.content.pm.PackageManager.NameNotFoundException error) {
            return "Unable to read installed version";
        }
    }

    private String safeMessage(Exception error) {
        return error.getMessage() == null ? error.getClass().getSimpleName() : error.getMessage();
    }

    private TextView text(String value, int size, int color, boolean bold) {
        TextView view = new TextView(this);
        view.setText(value);
        view.setTextSize(size);
        view.setTextColor(color);
        if (bold) view.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        return view;
    }

    private Button button(String label, boolean primary) {
        Button button = new Button(this);
        button.setText(label);
        button.setTextColor(primary ? Color.BLACK : GREEN);
        button.setTextSize(14);
        button.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        button.setAllCaps(false);
        button.setMinHeight(0);
        button.setMinimumHeight(0);
        button.setMinWidth(0);
        button.setMinimumWidth(0);
        button.setPadding(dp(12), 0, dp(12), 0);
        GradientDrawable shape = rounded(primary ? GREEN : SURFACE, dp(primary ? 22 : 14));
        if (!primary) shape.setStroke(dp(1), GREEN_DARK);
        button.setBackground(shape);
        button.setStateListAnimator(null);
        return button;
    }

    private GradientDrawable rounded(int color, int radius) {
        GradientDrawable shape = new GradientDrawable();
        shape.setColor(color);
        shape.setCornerRadius(radius);
        return shape;
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }

    @Override protected void onDestroy() {
        if (downloadSession != null) {
            downloadSession.detach(this);
            if (!isChangingConfigurations()) downloadSession.requestCancel();
        }
        super.onDestroy();
    }

    @Override protected void onSaveInstanceState(Bundle out) {
        out.putString("panel", activePanel);
        out.putString("status", lastStatus);
        super.onSaveInstanceState(out);
    }
}
