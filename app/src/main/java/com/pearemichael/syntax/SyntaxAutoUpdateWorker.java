package com.pearemichael.syntax;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;

import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.work.Constraints;
import androidx.work.ExistingPeriodicWorkPolicy;
import androidx.work.ExistingWorkPolicy;
import androidx.work.NetworkType;
import androidx.work.PeriodicWorkRequest;
import androidx.work.OneTimeWorkRequest;
import androidx.work.WorkManager;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

import java.io.IOException;
import java.util.concurrent.TimeUnit;

/** Automatically discovers and verifies signed SYNTAX updates in the background. */
public final class SyntaxAutoUpdateWorker extends Worker {
    static final String UNIQUE_PERIODIC_WORK = "syntax-automatic-updates";
    static final String UNIQUE_INITIAL_WORK = "syntax-automatic-update-first-check";
    static final String CHANNEL_ID = "syntax_app_updates";
    static final int NOTIFICATION_ID = 8201;

    public SyntaxAutoUpdateWorker(Context context, WorkerParameters parameters) {
        super(context, parameters);
    }

    @Override public Result doWork() {
        Context context = getApplicationContext();
        try {
            BrowserUpdateManifest update = BrowserUpdateChecker.checkForUpdate(context);
            if (update == null) return Result.success();

            android.content.SharedPreferences pending =
                context.getSharedPreferences(BrowserUpdateInstaller.PENDING_PREFERENCES, Context.MODE_PRIVATE);
            long pendingCode = pending.getLong("pending.versionCode", 0L);
            String pendingName = pending.getString("pending.versionName", null);
            String pendingDigest = pending.getString("pending.sha256", null);
            String pendingUri = pending.getString(BrowserUpdateInstaller.PENDING_URI_KEY, null);
            boolean retainedValid = false;

            if (matchesPendingUpdate(pendingCode, pendingName, pendingDigest, update)
                    && pendingUri != null && !pendingUri.isEmpty()) {
                try {
                    BrowserUpdateInstaller.verifyRetainedUpdate(context, Uri.parse(pendingUri),
                        pendingCode, pendingName, pendingDigest);
                    retainedValid = true;
                } catch (Exception invalidRetainedPackage) {
                    BrowserUpdateInstaller.discardRetainedUpdate(context, Uri.parse(pendingUri));
                    pending.edit()
                        .remove(BrowserUpdateInstaller.PENDING_URI_KEY)
                        .remove("pending.versionCode")
                        .remove("pending.versionName")
                        .remove("pending.sha256")
                        .commit();
                }
            } else if (pendingUri != null && !pendingUri.isEmpty()) {
                // A version-code match alone is insufficient: a republished signed manifest
                // must not cause an older retained APK/digest to be presented as the new build.
                BrowserUpdateInstaller.discardRetainedUpdate(context, Uri.parse(pendingUri));
                pending.edit()
                    .remove(BrowserUpdateInstaller.PENDING_URI_KEY)
                    .remove("pending.versionCode")
                    .remove("pending.versionName")
                    .remove("pending.sha256")
                    .remove("pending.releaseNotes")
                    .commit();
            }

            if (!retainedValid) {
                Uri verified = BrowserUpdateInstaller.downloadAndVerify(context, update,
                    new BrowserUpdateInstaller.ProgressListener() {
                        @Override public void onProgress(String stage, int percent,
                                                         long completedBytes, long totalBytes) { }
                        @Override public boolean isCancelled() {
                            return isStopped() || Thread.currentThread().isInterrupted();
                        }
                    });
                if (!InstallerActivity.persistPendingUpdate(context, verified, update.versionCode,
                        update.versionName, update.sha256, update.releaseNotes)) {
                    BrowserUpdateInstaller.discardRetainedUpdate(context, verified);
                    return Result.retry();
                }
            }
            showReadyNotification(context, update);
            return Result.success();
        } catch (IOException error) {
            return Result.retry();
        } catch (InterruptedException error) {
            Thread.currentThread().interrupt();
            return isStopped() ? Result.retry() : Result.failure();
        } catch (Exception error) {
            // Invalid signatures, package metadata or trust configuration must never be bypassed.
            return Result.failure();
        }
    }

    static boolean matchesPendingUpdate(long pendingCode, String pendingName,
                                        String pendingDigest, BrowserUpdateManifest update) {
        return update != null && pendingCode == update.versionCode
            && update.versionName.equals(pendingName)
            && update.sha256.equalsIgnoreCase(pendingDigest == null ? "" : pendingDigest);
    }

    private static void showReadyNotification(Context context, BrowserUpdateManifest update) {
        NotificationManager manager =
            (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        if (manager == null) return;
        if (Build.VERSION.SDK_INT >= 26) {
            NotificationChannel channel = new NotificationChannel(CHANNEL_ID,
                "SYNTAX app updates", NotificationManager.IMPORTANCE_HIGH);
            channel.setDescription("Verified SYNTAX updates ready for Android installation");
            manager.createNotificationChannel(channel);
        }
        Intent open = new Intent(context, InstallerActivity.class)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        PendingIntent pendingIntent = PendingIntent.getActivity(context, NOTIFICATION_ID, open,
            PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        NotificationCompat.Builder notification = new NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.stat_sys_download_done)
            .setContentTitle("SYNTAX update ready")
            .setContentText("Version " + update.versionName + " is ready. Review changes in SYNTAX.")
            .setStyle(new NotificationCompat.BigTextStyle().bigText(
                "SYNTAX " + update.versionName + " has been downloaded and verified. Open SYNTAX to review the release notes and choose Install verified update."))
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_HIGH);
        try {
            NotificationManagerCompat.from(context).notify(NOTIFICATION_ID, notification.build());
        } catch (SecurityException ignored) {
            // Notifications may be disabled; the verified package remains available in the app.
        }
    }

    static void schedule(Context context) {
        Constraints connected = new Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build();
        OneTimeWorkRequest firstCheck =
            new OneTimeWorkRequest.Builder(SyntaxAutoUpdateWorker.class)
                .setConstraints(connected)
                .build();
        WorkManager.getInstance(context).enqueueUniqueWork(
            UNIQUE_INITIAL_WORK, ExistingWorkPolicy.KEEP, firstCheck);
        PeriodicWorkRequest periodic = new PeriodicWorkRequest.Builder(
            SyntaxAutoUpdateWorker.class, 12, TimeUnit.HOURS)
            .setConstraints(connected)
            .build();
        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            UNIQUE_PERIODIC_WORK, ExistingPeriodicWorkPolicy.KEEP, periodic);
    }
}
