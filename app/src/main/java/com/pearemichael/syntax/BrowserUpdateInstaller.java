package com.pearemichael.syntax;

import android.app.DownloadManager;
import android.content.Context;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.os.SystemClock;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.IOException;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.util.Arrays;

/** Downloads, hashes and inspects a signed update before Android's user-confirmed installer handoff. */
public final class BrowserUpdateInstaller {
    private static final long TIMEOUT_MS = 15L * 60L * 1000L;

    private BrowserUpdateInstaller() { }

    /** Receives worker-thread progress and cancellation checks. */
    public interface ProgressListener {
        boolean isCancelled();
        void onProgress(long downloadedBytes, long totalBytes);
    }

    /** Blocking operation; callers must run this away from the UI thread. */
    public static Uri downloadAndVerify(Context context, BrowserUpdateManifest manifest)
            throws IOException, GeneralSecurityException, InterruptedException {
        return downloadAndVerify(context, manifest, null);
    }

    /** Blocking operation with cooperative cancellation and DownloadManager progress. */
    public static Uri downloadAndVerify(Context context, BrowserUpdateManifest manifest,
                                        ProgressListener listener)
            throws IOException, GeneralSecurityException, InterruptedException {
        DownloadManager manager = (DownloadManager) context.getSystemService(Context.DOWNLOAD_SERVICE);
        if (manager == null) throw new IOException("Android DownloadManager is unavailable.");

        String fileName = "syntax-update-" + manifest.versionCode + "-" + System.currentTimeMillis() + ".apk";
        DownloadManager.Request request = new DownloadManager.Request(Uri.parse(manifest.apkUrl));
        request.setTitle("SYNTAX update " + manifest.versionName);
        request.setDescription("Downloading and verifying SYNTAX");
        request.setMimeType("application/vnd.android.package-archive");
        request.setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED);
        request.setDestinationInExternalFilesDir(context, Environment.DIRECTORY_DOWNLOADS, fileName);
        request.setAllowedOverRoaming(false);

        long id = manager.enqueue(request);
        long deadline = SystemClock.elapsedRealtime() + TIMEOUT_MS;
        boolean complete = false;
        while (SystemClock.elapsedRealtime() < deadline) {
            if (Thread.currentThread().isInterrupted()
                    || (listener != null && listener.isCancelled())) {
                manager.remove(id);
                throw new InterruptedException("Update download was cancelled.");
            }
            DownloadManager.Query query = new DownloadManager.Query().setFilterById(id);
            try (android.database.Cursor cursor = manager.query(query)) {
                if (cursor == null || !cursor.moveToFirst()) {
                    manager.remove(id);
                    throw new IOException("Update download disappeared.");
                }
                long received = cursor.getLong(
                    cursor.getColumnIndexOrThrow(DownloadManager.COLUMN_BYTES_DOWNLOADED_SO_FAR));
                long total = cursor.getLong(
                    cursor.getColumnIndexOrThrow(DownloadManager.COLUMN_TOTAL_SIZE_BYTES));
                if (!BrowserUpdateManifest.isWithinApkSizeLimit(received)
                    || (total >= 0L && !BrowserUpdateManifest.isWithinApkSizeLimit(total))) {
                    manager.remove(id);
                    throw new IOException("Update APK exceeds the permitted download size.");
                }
                if (listener != null) listener.onProgress(received, total);
                int status = cursor.getInt(cursor.getColumnIndexOrThrow(DownloadManager.COLUMN_STATUS));
                if (status == DownloadManager.STATUS_SUCCESSFUL) {
                    complete = true;
                    break;
                }
                if (status == DownloadManager.STATUS_FAILED) {
                    int reason = cursor.getInt(cursor.getColumnIndexOrThrow(DownloadManager.COLUMN_REASON));
                    manager.remove(id);
                    throw new IOException("Update download failed with reason " + reason + ".");
                }
            }
            try {
                Thread.sleep(750L);
            } catch (InterruptedException interrupted) {
                manager.remove(id);
                Thread.currentThread().interrupt();
                throw interrupted;
            }
        }
        if (!complete) {
            manager.remove(id);
            throw new IOException("Update download timed out.");
        }

        if (Thread.currentThread().isInterrupted()
                || (listener != null && listener.isCancelled())) {
            manager.remove(id);
            throw new InterruptedException("Update download was cancelled.");
        }
        Uri downloadedUri = manager.getUriForDownloadedFile(id);
        if (downloadedUri == null) {
            manager.remove(id);
            throw new IOException("Downloaded update file is unavailable.");
        }

        File archive = null;
        try {
            archive = File.createTempFile("syntax-update-check-", ".apk", context.getCacheDir());
            try (InputStream input = context.getContentResolver().openInputStream(downloadedUri)) {
                if (!manifest.verifyApkDigest(input, listener == null ? null : listener::isCancelled)) {
                    throw new GeneralSecurityException("Downloaded APK SHA-256 does not match the signed manifest.");
                }
            }
            copyToFile(context, downloadedUri, archive, listener);
            if (Thread.currentThread().isInterrupted()
                    || (listener != null && listener.isCancelled())) {
                throw new InterruptedException("Update verification was cancelled.");
            }
            verifyPackageAndSigner(context, archive, manifest);
            if (Thread.currentThread().isInterrupted()
                    || (listener != null && listener.isCancelled())) {
                throw new InterruptedException("Update verification was cancelled.");
            }
            return downloadedUri;
        } catch (IOException | GeneralSecurityException | InterruptedException error) {
            manager.remove(id);
            throw error;
        } finally {
            // Android's installer receives the DownloadManager content URI, not this inspection copy.
            if (archive != null) {
                //noinspection ResultOfMethodCallIgnored
                archive.delete();
            }
        }
    }

    /** Removes a completed staged update after the user cancels or installation returns. */
    public static void discardDownloadedUpdate(Context context, Uri uri) {
        if (uri == null || !"content".equalsIgnoreCase(uri.getScheme())
                || !"downloads".equalsIgnoreCase(uri.getAuthority())) return;
        java.util.List<String> segments = uri.getPathSegments();
        if (segments.size() != 2 || !"my_downloads".equals(segments.get(0))) return;
        final long id;
        try {
            id = Long.parseLong(segments.get(1));
        } catch (NumberFormatException ignored) {
            return;
        }
        if (id <= 0L) return;
        DownloadManager manager = (DownloadManager) context.getSystemService(Context.DOWNLOAD_SERVICE);
        if (manager != null) manager.remove(id);
    }

    private static void checkCancelled(ProgressListener listener) throws InterruptedException {
        if (Thread.currentThread().isInterrupted()
                || (listener != null && listener.isCancelled())) {
            throw new InterruptedException("Update verification was cancelled.");
        }
    }

    private static void copyToFile(Context context, Uri source, File destination,
                                    ProgressListener listener)
            throws IOException, InterruptedException {
        try (InputStream input = context.getContentResolver().openInputStream(source);
             FileOutputStream output = new FileOutputStream(destination)) {
            if (input == null) throw new IOException("Cannot read downloaded update.");
            byte[] buffer = new byte[32768];
            int count;
            long total = 0L;
            while (true) {
                checkCancelled(listener);
                count = input.read(buffer);
                if (count == -1) break;
                checkCancelled(listener);
                total += count;
                if (!BrowserUpdateManifest.isWithinApkSizeLimit(total)) {
                    throw new IOException("Update APK exceeds the permitted download size.");
                }
                output.write(buffer, 0, count);
            }
        }
    }

    private static void verifyPackageAndSigner(Context context, File archive,
                                               BrowserUpdateManifest manifest)
            throws GeneralSecurityException, IOException {
        PackageManager manager = context.getPackageManager();
        int flags = Build.VERSION.SDK_INT >= 28
            ? PackageManager.GET_SIGNING_CERTIFICATES : PackageManager.GET_SIGNATURES;
        PackageInfo update = manager.getPackageArchiveInfo(archive.getAbsolutePath(), flags);
        PackageInfo installed;
        try {
            installed = manager.getPackageInfo(context.getPackageName(), flags);
        } catch (PackageManager.NameNotFoundException error) {
            throw new IOException("Installed SYNTAX package could not be inspected.", error);
        }
        if (update == null || !BrowserUpdateManifest.EXPECTED_PACKAGE.equals(update.packageName)) {
            throw new GeneralSecurityException("Downloaded APK package name is not SYNTAX.");
        }
        long updateVersion = Build.VERSION.SDK_INT >= 28
            ? update.getLongVersionCode() : update.versionCode;
        if (updateVersion != manifest.versionCode
            || !manifest.versionName.equals(update.versionName)) {
            throw new GeneralSecurityException("Downloaded APK version does not match its manifest.");
        }
        if (!sameSigners(signerDigests(update), signerDigests(installed))) {
            throw new GeneralSecurityException("Downloaded APK signing certificate does not match the installed app.");
        }
    }

    private static byte[][] signerDigests(PackageInfo info) throws GeneralSecurityException {
        android.content.pm.Signature[] signatures;
        if (Build.VERSION.SDK_INT >= 28 && info.signingInfo != null) {
            signatures = info.signingInfo.getApkContentsSigners();
        } else {
            signatures = info.signatures;
        }
        if (signatures == null || signatures.length == 0) {
            throw new GeneralSecurityException("APK signing certificate is missing.");
        }
        byte[][] digests = new byte[signatures.length][];
        MessageDigest sha256 = MessageDigest.getInstance("SHA-256");
        for (int i = 0; i < signatures.length; i++) {
            digests[i] = sha256.digest(signatures[i].toByteArray());
        }
        Arrays.sort(digests, (left, right) -> compareBytes(left, right));
        return digests;
    }

    private static boolean sameSigners(byte[][] left, byte[][] right) {
        if (left.length != right.length) return false;
        for (int i = 0; i < left.length; i++) {
            if (!MessageDigest.isEqual(left[i], right[i])) return false;
        }
        return true;
    }

    private static int compareBytes(byte[] left, byte[] right) {
        int length = Math.min(left.length, right.length);
        for (int i = 0; i < length; i++) {
            int difference = (left[i] & 0xff) - (right[i] & 0xff);
            if (difference != 0) return difference;
        }
        return left.length - right.length;
    }
}
