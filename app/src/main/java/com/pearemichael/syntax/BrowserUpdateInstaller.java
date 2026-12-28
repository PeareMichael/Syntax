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
    // Keep the complete blocking operation safely below WorkManager's execution window.
    static final long TIMEOUT_MS = 6L * 60L * 1000L;
    static final String PENDING_PREFERENCES = "syntax.installer.panel";
    static final String PENDING_URI_KEY = "pending.uri";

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
        if (context == null || manifest == null) {
            throw new IllegalArgumentException("Application context and verified update manifest are required.");
        }
        validateDownloadManifest(manifest);
        DownloadManager manager = (DownloadManager) context.getSystemService(Context.DOWNLOAD_SERVICE);
        if (manager == null) throw new IOException("Android DownloadManager is unavailable.");

        String fileName = "syntax-update-" + manifest.versionCode + "-" + System.currentTimeMillis() + ".apk";
        DownloadManager.Request request = new DownloadManager.Request(Uri.parse(manifest.apkUrl));
        request.setTitle("SYNTAX update " + manifest.versionName);
        request.setDescription("Downloading and verifying SYNTAX");
        request.setMimeType("application/vnd.android.package-archive");
        request.addRequestHeader("Cache-Control", "no-cache, no-store, max-age=0");
        request.addRequestHeader("Pragma", "no-cache");
        request.setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED);
        request.setDestinationInExternalFilesDir(context, Environment.DIRECTORY_DOWNLOADS, fileName);
        request.setAllowedOverRoaming(false);

        long deadline = SystemClock.elapsedRealtime() + TIMEOUT_MS;
        long id = manager.enqueue(request);
        boolean complete = false;
        while (SystemClock.elapsedRealtime() < deadline) {
            if (isCancelled(listener) || isDeadlineExceeded(deadline, SystemClock.elapsedRealtime())) {
                manager.remove(id);
                if (isCancelled(listener)) throw new InterruptedException("Update download cancelled.");
                throw new IOException("Update download timed out.");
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
            // Validate before creating any file: cleanup's symlink guard alone is not
            // sufficient because a redirected directory would otherwise receive the APK.
            if (!isExpectedVerifiedUpdateDirectory(context.getCacheDir(), directory)) {
                throw new IOException("Private update cache directory is not the expected app-cache location.");
            }
            directory = directory.getCanonicalFile();
            removeExpiredVerifiedUpdates(context, directory);
            archive = File.createTempFile("syntax-update-" + manifest.versionCode + "-", ".apk", directory);
            checkOperationState(listener, deadline);
            copyToFile(context, downloadedUri, archive, listener, deadline);
            try (InputStream input = new FileInputStream(archive)) {
                checkOperationState(listener, deadline);
                if (!manifest.verifyApkDigest(input)) throw new GeneralSecurityException("Downloaded APK SHA-256 does not match the signed manifest.");
                checkOperationState(listener, deadline);
            }
            if (listener != null) listener.onProgress("Checking package and signing certificate", -1, 0L, 0L);
            checkOperationState(listener, deadline);
            verifyPackageAndSigner(context, archive, manifest);
            checkOperationState(listener, deadline);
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

    static boolean isDeadlineExceeded(long deadline, long now) {
        return now >= deadline;
    }

    private static boolean isCancelled(ProgressListener listener) {
        return Thread.currentThread().isInterrupted()
                || (listener != null && listener.isCancelled());
    }

    private static void checkOperationState(ProgressListener listener, long deadline)
            throws IOException, InterruptedException {
        if (isCancelled(listener)) throw new InterruptedException("Update operation cancelled.");
        if (isDeadlineExceeded(deadline, SystemClock.elapsedRealtime())) {
            throw new IOException("Update operation timed out.");
        }
    }

    /** Revalidates a retained private package immediately before installer hand-off. */
    public static void verifyRetainedUpdate(Context context, Uri uri, long versionCode,
                                            String versionName, String expectedSha256)
            throws IOException, GeneralSecurityException {
        if (context == null || versionName == null
                || !versionName.matches("[A-Za-z0-9][A-Za-z0-9._+-]{0,63}")) {
            throw new GeneralSecurityException("Retained update context or version metadata is invalid.");
        }
        String authority = context.getPackageName() + ".updates";
        if (uri == null || !"content".equals(uri.getScheme())
                || !authority.equals(uri.getAuthority())
                || versionCode <= 0L
                || expectedSha256 == null || !expectedSha256.matches("(?i)[0-9a-f]{64}")) {
            throw new GeneralSecurityException("Retained update metadata is invalid.");
        }

        String fileName = uri.getLastPathSegment();
        if (!isSafeRetainedFilename(fileName)) {
            throw new GeneralSecurityException("Retained update filename is invalid.");
        }
        File expectedDirectory = new File(context.getCacheDir(), "verified-updates");
        if (!isExpectedVerifiedUpdateDirectory(context.getCacheDir(), expectedDirectory)) {
            throw new IOException("Retained update cache directory is not the expected app-cache location.");
        }
        File directory = expectedDirectory.getCanonicalFile();
        File archive = new File(directory, fileName).getCanonicalFile();
        if (!directory.equals(archive.getParentFile()) || !archive.isFile()
                || !archive.canRead() || !BrowserUpdateManifest.isWithinApkSizeLimit(archive.length())
                || archive.length() <= 0L) {
            throw new IOException("Retained update is missing, unreadable, or outside the private cache.");
        }
        Uri expectedUri = FileProvider.getUriForFile(context, authority, archive);
        if (!expectedUri.equals(uri)) {
            throw new GeneralSecurityException("Retained update URI does not identify the expected private cache file.");
        }

        String digest = expectedSha256.toLowerCase(java.util.Locale.US);
        BrowserUpdateManifest retained = new BrowserUpdateManifest(
                BrowserUpdateManifest.EXPECTED_PACKAGE, versionCode, versionName,
                "https://github.com/PeareMichael/Syntax/releases/download/retained/retained.apk",
                digest);
        try (InputStream input = new FileInputStream(archive)) {
            if (!retained.verifyApkDigest(input)) {
                throw new GeneralSecurityException("Retained update SHA-256 no longer matches the verified manifest.");
            }
        }
        verifyPackageAndSigner(context, archive, retained);
    }

    static void validateDownloadManifest(BrowserUpdateManifest manifest)
            throws GeneralSecurityException {
        if (manifest == null
                || !BrowserUpdateManifest.EXPECTED_PACKAGE.equals(manifest.packageName)
                || manifest.versionCode <= 0L
                || manifest.versionName == null
                || !manifest.versionName.matches("[A-Za-z0-9][A-Za-z0-9._+-]{0,63}")
                || manifest.sha256 == null
                || !manifest.sha256.matches("(?i)[0-9a-f]{64}")
                || manifest.apkUrl == null || manifest.apkUrl.trim().isEmpty()) {
            throw new GeneralSecurityException("Update manifest metadata is invalid.");
        }
        BrowserUpdateManifest.validateReleaseUrl(manifest.apkUrl);
    }

    static boolean isSafeRetainedFilename(String fileName) {
        return fileName != null
            && fileName.matches("syntax-update-[0-9]+-[A-Za-z0-9_-]+\\.apk");
    }

    /** Deletes only the exact verified-update file represented by this app's private FileProvider URI. */
    static void discardRetainedUpdate(Context context, Uri uri) {
        if (context == null || uri == null || !"content".equals(uri.getScheme())
                || !(context.getPackageName() + ".updates").equals(uri.getAuthority())
                || !isSafeRetainedFilename(uri.getLastPathSegment())) return;
        try {
            File expectedDirectory = new File(context.getCacheDir(), "verified-updates");
            if (!isExpectedVerifiedUpdateDirectory(context.getCacheDir(), expectedDirectory)) return;
            File directory = expectedDirectory.getCanonicalFile();
            File archive = new File(directory, uri.getLastPathSegment()).getCanonicalFile();
            if (!directory.equals(archive.getParentFile())) return;
            Uri expected = FileProvider.getUriForFile(context,
                    context.getPackageName() + ".updates", archive);
            if (expected.equals(uri) && archive.isFile()) {
                //noinspection ResultOfMethodCallIgnored
                archive.delete();
            }
        } catch (IOException | IllegalArgumentException ignored) {
            // Fail closed: never delete a path that could not be fully validated.
        }
    }

    static boolean isExpectedVerifiedUpdateDirectory(File cacheDirectory, File directory) {
        if (cacheDirectory == null || directory == null) return false;
        try {
            File canonicalCache = cacheDirectory.getCanonicalFile();
            File expected = new File(canonicalCache, "verified-updates");
            // Do not follow a symlink at the final cache subdirectory: cleanup must never
            // enumerate a directory redirected outside the app's own verified-update area.
            return expected.equals(directory.getCanonicalFile())
                    && expected.getAbsoluteFile().equals(expected.getCanonicalFile());
        } catch (IOException | SecurityException ignored) {
            return false;
        }
    }

    static void removeExpiredVerifiedUpdates(Context context, File directory) {
        if (context == null || directory == null
                || !isExpectedVerifiedUpdateDirectory(context.getCacheDir(), directory)) return;
        File[] files = directory.listFiles();
        if (files == null) return;
        long expiry = System.currentTimeMillis() - 7L * 24L * 60L * 60L * 1000L;
        Context app = context.getApplicationContext();
        if (app == null) app = context;
        boolean hasPendingMetadata = app.getSharedPreferences(
                PENDING_PREFERENCES, Context.MODE_PRIVATE).contains(PENDING_URI_KEY);
        File retainedArchive = findPendingArchive(context, directory);
        // Distinguish absent metadata (ordinary orphan cleanup) from metadata that exists
        // but cannot be trusted or resolved. In the latter case, preserve every candidate.
        if (hasPendingMetadata && retainedArchive == null) return;
        for (File file : files) {
            if (!file.isFile() || !isSafeRetainedFilename(file.getName())
                    || file.lastModified() >= expiry) continue;
            try {
                if (retainedArchive != null && retainedArchive.equals(file.getCanonicalFile())) {
                    continue;
                }
                //noinspection ResultOfMethodCallIgnored
                file.delete();
            } catch (IOException ignored) {
                // Fail closed: do not delete a path that could not be canonicalized.
            }
        }
    }

    private static File findPendingArchive(Context context, File directory) {
        try {
            Context app = context.getApplicationContext();
            if (app == null) app = context;
            String uriText = app.getSharedPreferences(
                    PENDING_PREFERENCES, Context.MODE_PRIVATE)
                    .getString(PENDING_URI_KEY, null);
            if (uriText == null) return null;

            Uri uri = Uri.parse(uriText);
            String authority = app.getPackageName() + ".updates";
            if (!"content".equals(uri.getScheme()) || !authority.equals(uri.getAuthority())
                    || !isSafeRetainedFilename(uri.getLastPathSegment())) {
                return null;
            }

            File canonicalDirectory = directory.getCanonicalFile();
            File archive = new File(canonicalDirectory, uri.getLastPathSegment()).getCanonicalFile();
            if (!canonicalDirectory.equals(archive.getParentFile()) || !archive.isFile()) {
                return null;
            }
            Uri expected = FileProvider.getUriForFile(app, authority, archive);
            return expected.equals(uri) ? archive : null;
        } catch (IOException | RuntimeException ignored) {
            // Invalid or inaccessible metadata must never broaden the cleanup path.
            return null;
        }
    }

    private static void copyToFile(Context context, Uri source, File destination,
                                   ProgressListener listener, long deadline)
            throws IOException, InterruptedException {
        try (InputStream input = context.getContentResolver().openInputStream(source);
             FileOutputStream output = new FileOutputStream(destination)) {
            if (input == null) throw new IOException("Cannot read downloaded update.");
            byte[] buffer = new byte[32768];
            int count;
            long total = 0L;
            while ((count = input.read(buffer)) != -1) {
                checkOperationState(listener, deadline);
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
        long installedVersion = Build.VERSION.SDK_INT >= 28
            ? installed.getLongVersionCode() : installed.versionCode;
        if (updateVersion != manifest.versionCode
            || !manifest.versionName.equals(update.versionName)) {
            throw new GeneralSecurityException("Downloaded APK version does not match its manifest.");
        }
        if (!isStrictUpgrade(updateVersion, installedVersion)) {
            throw new GeneralSecurityException("Downloaded APK is not newer than the installed SYNTAX version.");
        }
        if (!sameSigners(signerDigests(update), signerDigests(installed))) {
            throw new GeneralSecurityException("Downloaded APK signing certificate does not match the installed app.");
        }
    }

    static boolean isStrictUpgrade(long candidateVersion, long installedVersion) {
        return candidateVersion > 0L && installedVersion >= 0L
            && candidateVersion > installedVersion;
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
