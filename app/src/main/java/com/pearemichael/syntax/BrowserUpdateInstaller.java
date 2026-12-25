package com.pearemichael.syntax;

import android.app.DownloadManager;
import android.content.Context;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import androidx.core.content.FileProvider;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.os.SystemClock;

import java.io.File;
import java.io.FileOutputStream;
import java.io.FileInputStream;
import java.io.InputStream;
import java.io.IOException;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.util.Arrays;

/** Downloads, hashes and inspects a signed update before Android's user-confirmed installer handoff. */
public final class BrowserUpdateInstaller {
    private static final long TIMEOUT_MS = 15L * 60L * 1000L;

    private BrowserUpdateInstaller() { }

    /** Receives coarse download and verification progress on the worker thread. */
    public interface ProgressListener {
        void onProgress(String stage, int percent, long completedBytes, long totalBytes);
        default boolean isCancelled() { return false; }
    }

    /** Blocking operation; callers must run this away from the UI thread. */
    public static Uri downloadAndVerify(Context context, BrowserUpdateManifest manifest)
            throws IOException, GeneralSecurityException, InterruptedException {
        return downloadAndVerify(context, manifest, null);
    }

    /** Blocking operation with optional progress callbacks; callers must use a worker thread. */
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
            if (listener != null && listener.isCancelled()) {
                manager.remove(id);
                throw new InterruptedException("Update download cancelled.");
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
                int status = cursor.getInt(cursor.getColumnIndexOrThrow(DownloadManager.COLUMN_STATUS));
                if (listener != null) {
                    int percent = total > 0L ? (int) Math.min(100L, (received * 100L) / total) : -1;
                    listener.onProgress("Downloading update", percent, received, total);
                }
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

        Uri downloadedUri = manager.getUriForDownloadedFile(id);
        if (downloadedUri == null) {
            manager.remove(id);
            throw new IOException("Downloaded update file is unavailable.");
        }

        if (listener != null) listener.onProgress("Verifying APK digest", -1, 0L, 0L);
        File archive = null;
        try {
            File directory = new File(context.getCacheDir(), "verified-updates");
            if (!directory.exists() && !directory.mkdirs()) throw new IOException("Private update cache could not be created.");
            removeExpiredVerifiedUpdates(directory);
            archive = File.createTempFile("syntax-update-" + manifest.versionCode + "-", ".apk", directory);
            if (listener != null && listener.isCancelled()) throw new InterruptedException("Update verification cancelled.");
            copyToFile(context, downloadedUri, archive, listener);
            try (InputStream input = new FileInputStream(archive)) {
                if (!manifest.verifyApkDigest(input)) throw new GeneralSecurityException("Downloaded APK SHA-256 does not match the signed manifest.");
            }
            if (listener != null) listener.onProgress("Checking package and signing certificate", -1, 0L, 0L);
            verifyPackageAndSigner(context, archive, manifest);
            if (listener != null) listener.onProgress("Update verified", 100, 1L, 1L);
            Uri verifiedUri = FileProvider.getUriForFile(context, context.getPackageName() + ".updates", archive);
            manager.remove(id);
            return verifiedUri;
        } catch (IOException | GeneralSecurityException | InterruptedException | RuntimeException error) {
            manager.remove(id);
            if (archive != null) {
                //noinspection ResultOfMethodCallIgnored
                archive.delete();
            }
            throw error;
        }
    }

    /**
     * Revalidates a cached update immediately before Android receives it. The persisted URI,
     * digest and version are treated as untrusted state across process restarts.
     */
    public static void verifyRetainedPackage(Context context, Uri uri, String expectedDigest,
                                             long expectedVersionCode, String expectedVersionName)
            throws IOException, GeneralSecurityException {
        if (context == null || uri == null || expectedVersionCode <= 0L
                || expectedVersionName == null
                || !expectedVersionName.matches("[A-Za-z0-9][A-Za-z0-9._+-]{0,63}")) {
            throw new GeneralSecurityException("Retained update metadata is invalid.");
        }
        if (!"content".equals(uri.getScheme())
                || !(context.getPackageName() + ".updates").equals(uri.getAuthority())) {
            throw new GeneralSecurityException("Retained update URI is not trusted.");
        }
        java.util.List<String> uriSegments = uri.getPathSegments();
        String fileName = uri.getLastPathSegment();
        if (uriSegments == null || uriSegments.size() != 2
                || !"verified-updates".equals(uriSegments.get(0))
                || fileName == null || !fileName.equals(uriSegments.get(1))
                || !fileName.matches("syntax-update-" + expectedVersionCode + "-[0-9]+\\.apk")) {
            throw new GeneralSecurityException("Retained update path is invalid.");
        }
        File directory = new File(context.getCacheDir(), "verified-updates");
        File archive = new File(directory, fileName);
        if (!directory.isDirectory()
                || !archive.getCanonicalFile().getParentFile().equals(directory.getCanonicalFile())) {
            throw new GeneralSecurityException("Retained update is outside the private cache.");
        }
        verifyRetainedFileDigest(archive, expectedDigest);
        verifyPackageAndSigner(context, archive, expectedVersionCode, expectedVersionName);
    }

    static void verifyRetainedFileDigest(File archive, String expectedDigest)
            throws IOException, GeneralSecurityException {
        if (archive == null || !archive.isFile() || !archive.canRead()
                || !BrowserUpdateManifest.isWithinApkSizeLimit(archive.length())
                || archive.length() == 0L) {
            throw new IOException("Retained update package is unavailable or outside the size limit.");
        }
        try (InputStream input = new FileInputStream(archive)) {
            if (!BrowserUpdateManifest.verifyApkDigest(input, expectedDigest)) {
                throw new GeneralSecurityException("Retained update SHA-256 no longer matches the verified manifest.");
            }
        }
    }

    private static void removeExpiredVerifiedUpdates(File directory) {
        File[] files = directory.listFiles();
        if (files == null) return;
        long expiry = System.currentTimeMillis() - 7L * 24L * 60L * 60L * 1000L;
        for (File file : files) if (file.isFile() && file.lastModified() < expiry) {
            //noinspection ResultOfMethodCallIgnored
            file.delete();
        }
    }

    private static void copyToFile(Context context, Uri source, File destination,
                                   ProgressListener listener) throws IOException, InterruptedException {
        try (InputStream input = context.getContentResolver().openInputStream(source);
             FileOutputStream output = new FileOutputStream(destination)) {
            if (input == null) throw new IOException("Cannot read downloaded update.");
            byte[] buffer = new byte[32768];
            int count;
            long total = 0L;
            while ((count = input.read(buffer)) != -1) {
                if (listener != null && listener.isCancelled()) {
                    throw new InterruptedException("Update verification cancelled.");
                }
                total += count;
                if (!BrowserUpdateManifest.isWithinApkSizeLimit(total)) {
                    throw new IOException("Update APK exceeds the permitted download size.");
                }
                output.write(buffer, 0, count);
            }
            output.getFD().sync();
        }
    }

    private static void verifyPackageAndSigner(Context context, File archive,
                                               BrowserUpdateManifest manifest)
            throws GeneralSecurityException, IOException {
        verifyPackageAndSigner(context, archive, manifest.versionCode, manifest.versionName);
    }

    private static void verifyPackageAndSigner(Context context, File archive,
                                               long expectedVersionCode, String expectedVersionName)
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
        if (updateVersion != expectedVersionCode
            || !expectedVersionName.equals(update.versionName)) {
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
