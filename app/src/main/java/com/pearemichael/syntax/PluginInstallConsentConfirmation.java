package com.pearemichael.syntax;

import android.app.Activity;
import android.app.AlertDialog;

import com.pearemichael.syntax.plugin.LocalPluginInstallConsentStore;
import com.pearemichael.syntax.plugin.PluginPackageDescriptor;
import com.pearemichael.syntax.plugin.PluginPackageStagingStore;

import java.io.IOException;

/**
 * Host-owned explicit confirmation boundary for one already-staged package.
 * Recording consent never admits, installs, enables or executes the package.
 */
public final class PluginInstallConsentConfirmation {
    public interface Callback {
        void onConsentRecorded();
        void onConsentFailed(String reason);
        void onConsentCancelled();
    }

    private PluginInstallConsentConfirmation() {}

    /**
     * Shows an explicit confirmation with the exact package identity and digest.
     * Call only after host preflight has validated the manifest and publisher statement.
     */
    public static void show(Activity activity, PluginPackageDescriptor descriptor,
            String publisherId, PluginPackageStagingStore.StagedPackage staged,
            LocalPluginInstallConsentStore consentStore, Callback callback) {
        show(activity, descriptor, publisherId, null, staged, consentStore, callback);
    }

    public static void show(Activity activity, PluginPackageDescriptor descriptor,
            String publisherId, String publisherKeyId,
            PluginPackageStagingStore.StagedPackage staged,
            LocalPluginInstallConsentStore consentStore, Callback callback) {
        if (activity == null || descriptor == null || publisherId == null || staged == null
                || consentStore == null || callback == null) {
            throw new IllegalArgumentException("Consent confirmation inputs are required");
        }
        if (!descriptor.sha256.equals(staged.sha256)
                || descriptor.sizeBytes != staged.sizeBytes
                || !descriptor.pluginId.matches("[a-z][a-z0-9]*(?:\\.[a-z][a-z0-9-]*){2,}")
                || !publisherId.matches("[a-z][a-z0-9]*(?:\\.[a-z][a-z0-9-]*){2,}")) {
            callback.onConsentFailed("Package identity does not match staged bytes");
            return;
        }
        String message = "You are authorizing installation consideration for this exact package.\n\n"
                + "Plugin: " + descriptor.pluginId + "\n"
                + "Publisher: " + publisherId + "\n"
                + (publisherKeyId == null ? "" : "Publisher key ID: " + publisherKeyId + "\n")
                + "Version: " + descriptor.version + "\n"
                + "SHA-256: " + descriptor.sha256 + "\n\n"
                + "This records your explicit consent only. It does not grant capabilities, "
                + "admit, install, enable or execute the plugin.";
        new AlertDialog.Builder(activity)
                .setTitle("Confirm package install consent")
                .setMessage(message)
                .setNegativeButton("Cancel", (dialog, which) -> callback.onConsentCancelled())
                .setPositiveButton("I consent", (dialog, which) -> {
                    try {
                        if (!staged.isIntact()) {
                            callback.onConsentFailed("Staged package changed after preflight");
                            return;
                        }
                    } catch (IOException failure) {
                        callback.onConsentFailed("Staged package integrity could not be rechecked");
                        return;
                    }
                    try {
                        consentStore.recordExplicitConsent(descriptor.pluginId, publisherId,
                                descriptor.version, descriptor.sha256, System.currentTimeMillis());
                    } catch (IOException | RuntimeException failure) {
                        boolean consentRemovalVerified = false;
                        try {
                            consentStore.revoke(descriptor.pluginId, publisherId,
                                    descriptor.version, descriptor.sha256);
                            consentRemovalVerified = !consentStore.hasConsent(descriptor.pluginId,
                                    publisherId, descriptor.version, descriptor.sha256);
                        } catch (IOException | RuntimeException ignored) {
                            // Report uncertainty rather than claiming an ambiguous write was undone.
                        }
                        String recovery = consentRemovalVerified
                                ? " The exact consent record is confirmed absent."
                                : " WARNING: exact consent removal could not be verified; consent may remain stored.";
                        callback.onConsentFailed("Consent persistence failed." + recovery);
                        return;
                    }
                    callback.onConsentRecorded();
                }).show();
    }
}
