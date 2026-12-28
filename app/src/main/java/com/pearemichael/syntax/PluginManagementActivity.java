package com.pearemichael.syntax;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.app.AlertDialog;
import android.graphics.Color;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import com.pearemichael.syntax.plugin.LocalPluginRepository;
import com.pearemichael.syntax.plugin.PluginRecord;

import java.io.IOException;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Built-in PMS UI. Plugin execution is possible only after an explicit one-shot Run confirmation. */
public final class PluginManagementActivity extends Activity {
    private static final int BACKGROUND = Color.BLACK;
    private static final int GREEN = Color.rgb(57, 255, 20);
    private static final int MUTED_GREEN = Color.rgb(145, 190, 140);
    private LinearLayout content;
    private TextView status;
    private static final int REQUEST_PLUGIN_PACKAGE = 7402;
    private PluginRecord pendingImportRecord;
    private PluginRecord pendingUpdateRecord;
    private boolean pendingNewImport;
    private boolean startupRecoveryStarted;
    private boolean statusMessageActive;
    private Button recoveryRetry;
    private Button pendingReviewsButton;
    private com.pearemichael.syntax.plugin.PluginRuntimeCompositionRoot runtimeRoot;
    private com.pearemichael.syntax.plugin.OneShotPluginRunApproval runApproval;

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(BACKGROUND);
        getWindow().setNavigationBarColor(BACKGROUND);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(16), dp(12), dp(16), dp(12));
        root.setBackgroundColor(BACKGROUND);

        TextView title = text("PLUGIN MANAGEMENT", 21, GREEN);
        title.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
        root.addView(title, new LinearLayout.LayoutParams(-1, dp(48)));

        TextView subtitle = text("Installed and known plugin records", 13, MUTED_GREEN);
        root.addView(subtitle, new LinearLayout.LayoutParams(-1, dp(30)));

        status = text("", 13, MUTED_GREEN);
        root.addView(status, new LinearLayout.LayoutParams(-1, dp(34)));

        recoveryRetry = button("Retry package recovery");
        recoveryRetry.setVisibility(View.GONE);
        recoveryRetry.setOnClickListener(view -> startStartupRecovery());
        root.addView(recoveryRetry, new LinearLayout.LayoutParams(-1, dp(42)));

        pendingReviewsButton = button("Review pending package transactions");
        pendingReviewsButton.setVisibility(View.GONE);
        pendingReviewsButton.setOnClickListener(view -> showPendingReviewTransactions());
        root.addView(pendingReviewsButton, new LinearLayout.LayoutParams(-1, dp(42)));

        ScrollView scroll = new ScrollView(this);
        content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        scroll.addView(content);
        root.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1f));

        Button back = button("Back to browser");
        back.setOnClickListener(view -> finish());
        root.addView(back, new LinearLayout.LayoutParams(-1, dp(48)));
        setContentView(root);
        refresh();
        startStartupRecovery();
    }

    @Override protected void onResume() {
        super.onResume();
        if (content != null) {
            refresh();
            if (!startupRecoveryStarted) startStartupRecovery();
        }
    }

    /** Runs bounded review reconciliation and rollback-only cleanup off the UI thread. */
    private void startStartupRecovery() {
        if (startupRecoveryStarted) return;
        startupRecoveryStarted = true;
        if (recoveryRetry != null) recoveryRetry.setVisibility(View.GONE);
        if (pendingReviewsButton != null) pendingReviewsButton.setVisibility(View.GONE);
        new Thread(() -> {
            try {
                com.pearemichael.syntax.plugin.PluginInstallReviewCoordinator coordinator =
                    new com.pearemichael.syntax.plugin.PluginInstallReviewCoordinator(
                        new File(getFilesDir(), "syntax_plugin_install_transactions"));
                com.pearemichael.syntax.plugin.PluginPackageStagingStore staging =
                    new com.pearemichael.syntax.plugin.PluginPackageStagingStore(this);
                com.pearemichael.syntax.plugin.PluginInstallReviewCoordinator.StartupRecoveryResult rollback =
                    coordinator.recoverInterruptedRollbackCleanup(staging);
                com.pearemichael.syntax.plugin.PluginInstallReviewCoordinator.StartupReviewRecoveryResult review =
                    coordinator.recoverInterruptedReviewStates(staging,
                        new com.pearemichael.syntax.plugin.LocalPluginInstallConsentStore(getFilesDir()));
                int installedRecovery = new com.pearemichael.syntax.plugin.PluginPackageInstallCoordinator(
                    new File(getFilesDir(), "syntax_plugin_packages/installed"),
                    new File(getFilesDir(), "syntax_plugin_install_transactions"),
                    new LocalPluginRepository(this)).reconcileCompletedInstallations(staging);
                int updateRecovery = new com.pearemichael.syntax.plugin.PluginPackageUpdateCoordinator(
                    new File(getFilesDir(), "syntax_plugin_packages/installed"),
                    new File(getFilesDir(), "syntax_plugin_install_transactions"),
                    new LocalPluginRepository(this)).recoverInterruptedUpdates(
                        new com.pearemichael.syntax.plugin.LocalPluginPublisherTrustStore(this),
                        new com.pearemichael.syntax.plugin.LocalPluginPermissionStore(getFilesDir()),
                        com.pearemichael.syntax.plugin.PluginCapabilityCatalog.supportedVersions(),
                        "1.0.0", staging,
                        new com.pearemichael.syntax.plugin.LocalPluginInstallConsentStore(getFilesDir()));
                if (installedRecovery > 0 || updateRecovery > 0 || rollback.rollbackTransactionsCompleted > 0 || rollback.stagedPackagesRemoved > 0
                        || review.preflightTransitionsRecovered > 0 || review.consentTransitionsRecovered > 0
                        || review.awaitingExplicitConsent > 0 || review.awaitingHostDecision > 0
                        || review.consentRevalidationFailures > 0 || review.recoveryFailures > 0) {
                    showImportStatus("PMS recovery: "
                        + installedRecovery + " completed disabled installation(s) reconciled; "
                        + updateRecovery + " interrupted plugin update(s) restored to their previous disabled version; "
                        + review.preflightTransitionsRecovered + " preflight transition(s), "
                        + review.consentTransitionsRecovered + " exact-consent transition(s); "
                        + review.awaitingExplicitConsent + " review(s) await explicit consent, "
                        + review.awaitingHostDecision + " await a separate host decision; "
                        + review.consentRevalidationFailures + " review(s) need consent revalidation, "
                        + review.recoveryFailures + " need local evidence/store recovery; "
                        + rollback.stagedPackagesRemoved + " rollback package(s) removed. "
                        + "Failed active reviews were preserved. No package was admitted or installed.");
                    if (review.awaitingExplicitConsent > 0 || review.awaitingHostDecision > 0
                            || review.consentRevalidationFailures > 0 || review.recoveryFailures > 0) {
                        runOnUiThreadIfAlive(() -> {
                            if (pendingReviewsButton != null) pendingReviewsButton.setVisibility(View.VISIBLE);
                        });
                    }
                    if (review.consentRevalidationFailures > 0 || review.recoveryFailures > 0) {
                        runOnUiThreadIfAlive(() -> {
                            startupRecoveryStarted = false;
                            if (recoveryRetry != null) recoveryRetry.setVisibility(View.VISIBLE);
                        });
                    }
                }
            } catch (IOException | RuntimeException failure) {
                showImportStatus("PMS recovery is pending; unverified staged data was not deliberately deleted. "
                    + "No package was admitted or installed.");
                runOnUiThreadIfAlive(() -> {
                    startupRecoveryStarted = false;
                    if (recoveryRetry != null) recoveryRetry.setVisibility(View.VISIBLE);
                    if (pendingReviewsButton != null) pendingReviewsButton.setVisibility(View.VISIBLE);
                });
            }
        }, "syntax-pms-startup-recovery").start();
    }

    private void showPendingReviewTransactions() {
        new Thread(() -> {
            try {
                com.pearemichael.syntax.plugin.PluginInstallTransactionJournal journal =
                    new com.pearemichael.syntax.plugin.PluginInstallTransactionJournal(
                        new File(getFilesDir(), "syntax_plugin_install_transactions"));
                com.pearemichael.syntax.plugin.PluginPackageStagingStore staging =
                    new com.pearemichael.syntax.plugin.PluginPackageStagingStore(this);
                List<com.pearemichael.syntax.plugin.PluginInstallTransactionJournal.Transaction> pending =
                    new ArrayList<>();
                for (com.pearemichael.syntax.plugin.PluginInstallTransactionJournal.Transaction tx
                        : journal.listTransactions()) {
                    boolean activeReview =
                        tx.state == com.pearemichael.syntax.plugin.PluginInstallTransactionJournal.State.STAGED
                        || tx.state == com.pearemichael.syntax.plugin.PluginInstallTransactionJournal.State.PREFLIGHTED
                        || tx.state == com.pearemichael.syntax.plugin.PluginInstallTransactionJournal.State.CONSENTED
                        || tx.state == com.pearemichael.syntax.plugin.PluginInstallTransactionJournal.State.ADMISSION_REVIEW_PENDING;
                    boolean rollbackCleanupPending =
                        tx.state == com.pearemichael.syntax.plugin.PluginInstallTransactionJournal.State.ROLLBACK_PENDING
                        || (tx.state == com.pearemichael.syntax.plugin.PluginInstallTransactionJournal.State.ROLLED_BACK
                            && staging.hasStagingArtifacts(tx.binding.stagingId));
                    if (activeReview || rollbackCleanupPending) pending.add(tx);
                }
                runOnUiThreadIfAlive(() -> showPendingReviewTransactionList(pending));
            } catch (IOException | RuntimeException failure) {
                showImportStatus("Pending review records could not be read. No staged package was changed.");
                runOnUiThreadIfAlive(() -> {
                    if (recoveryRetry != null) recoveryRetry.setVisibility(View.VISIBLE);
                });
            }
        }, "syntax-pms-pending-review-list").start();
    }

    private void showPendingReviewTransactionList(
            List<com.pearemichael.syntax.plugin.PluginInstallTransactionJournal.Transaction> transactions) {
        if (transactions.isEmpty()) {
            if (pendingReviewsButton != null) pendingReviewsButton.setVisibility(View.GONE);
            new AlertDialog.Builder(this).setTitle("Pending package reviews")
                .setMessage("No package review transactions remain.")
                .setPositiveButton("Close", null).show();
            return;
        }
        String[] labels = new String[transactions.size()];
        for (int i = 0; i < transactions.size(); i++) {
            com.pearemichael.syntax.plugin.PluginInstallTransactionJournal.Transaction tx = transactions.get(i);
            labels[i] = tx.binding.pluginId + " · " + tx.binding.version + " · "
                + tx.state.name().replace('_', ' ');
        }
        new AlertDialog.Builder(this).setTitle("Package review transactions")
            .setItems(labels, (dialog, which) -> showPendingReviewTransactionDetails(transactions.get(which)))
            .setNegativeButton("Close", null).show();
    }

    private void showPendingReviewTransactionDetails(
            com.pearemichael.syntax.plugin.PluginInstallTransactionJournal.Transaction tx) {
        boolean rollbackPending =
                tx.state == com.pearemichael.syntax.plugin.PluginInstallTransactionJournal.State.ROLLBACK_PENDING;
        boolean rollbackComplete =
                tx.state == com.pearemichael.syntax.plugin.PluginInstallTransactionJournal.State.ROLLED_BACK;
        boolean rollbackAlreadyRecorded = rollbackPending || rollbackComplete;
        String message = "Plugin: " + tx.binding.pluginId
            + "\nPublisher: " + tx.binding.publisherId
            + "\nVersion: " + tx.binding.version
            + "\nSHA-256: " + tx.binding.sha256
            + "\nSize: " + tx.binding.sizeBytes + " bytes"
            + "\nState: " + tx.state.name()
            + "\n\nNo package is admitted, installed or executed by this review transaction."
            + "\nTo start a new review, cancel this transaction first, then choose Review package and consent "
            + "from the matching plugin record.";
        String confirmationMessage = rollbackPending
            ? "Rollback has been durably requested but is not yet complete. The app will withdraw any "
                + "remaining exact package consent, complete rollback, then remove staged bytes only if the "
                + "staging record, digest and size match. If consent withdrawal or evidence validation fails, "
                + "package bytes are preserved."
            : rollbackComplete
                ? "This transaction is already durably rolled back. This retry only removes this transaction's "
                    + "remaining staged bytes and preserves exact package consent that may now belong to a newer "
                    + "active review. Staged bytes are removed only if the staging record, digest and size match."
                : "This first withdraws the exact persisted package consent, then records durable rollback. "
                    + "Staged bytes are deleted only if the staging record, digest and size still match. "
                    + "If consent withdrawal or evidence validation fails, the package bytes are preserved.";
        new AlertDialog.Builder(this).setTitle("Package review details").setMessage(message)
            .setPositiveButton(rollbackAlreadyRecorded ? "Retry rollback cleanup" : "Cancel review and clean",
                (dialog, which) -> new AlertDialog.Builder(this)
                    .setTitle(rollbackAlreadyRecorded ? "Retry rollback cleanup?" : "Cancel package review?")
                    .setMessage(confirmationMessage)
                    .setPositiveButton(rollbackAlreadyRecorded ? "Confirm cleanup retry" : "Confirm cancellation",
                        (confirm, selected) -> cancelOrCleanupPendingReview(tx))
                    .setNegativeButton("Keep review", null).show())
            .setNegativeButton("Close", null).show();
    }

    private void cancelOrCleanupPendingReview(
            com.pearemichael.syntax.plugin.PluginInstallTransactionJournal.Transaction tx) {
        new Thread(() -> {
            try {
                com.pearemichael.syntax.plugin.PluginPackageStagingStore staging =
                    new com.pearemichael.syntax.plugin.PluginPackageStagingStore(this);
                com.pearemichael.syntax.plugin.PluginInstallReviewCoordinator coordinator =
                    new com.pearemichael.syntax.plugin.PluginInstallReviewCoordinator(
                        new File(getFilesDir(), "syntax_plugin_install_transactions"));
                com.pearemichael.syntax.plugin.LocalPluginInstallConsentStore consents =
                    new com.pearemichael.syntax.plugin.LocalPluginInstallConsentStore(getFilesDir());
                boolean removed = coordinator.cancelReviewByTransactionId(tx.id, staging, consents);
                showImportStatus("Transaction " + tx.id + " is durably rolled back; "
                    + (removed ? "the matching staged package was removed."
                        : "no matching staged package remains.")
                    + " No package was admitted or installed.");
                runOnUiThreadIfAlive(() -> showPendingReviewTransactions());
            } catch (IOException | RuntimeException failure) {
                showImportStatus("Transaction " + tx.id + " could not complete journal-bound cleanup. "
                    + "Unverified staged bytes were preserved; retry package recovery after reviewing the evidence. "
                    + "No package was admitted or installed.");
                runOnUiThreadIfAlive(() -> {
                    if (recoveryRetry != null) recoveryRetry.setVisibility(View.VISIBLE);
                    if (pendingReviewsButton != null) pendingReviewsButton.setVisibility(View.VISIBLE);
                });
            }
        }, "syntax-pms-review-cancellation").start();
    }

    private void refresh() {
        content.removeAllViews();
        Button addPackage = button("Add plugin package");
        addPackage.setOnClickListener(view -> chooseNewPackageFile());
        content.addView(addPackage, new LinearLayout.LayoutParams(-1, dp(48)));
        Button publisherTrust = button("Manage publisher trust");
        publisherTrust.setOnClickListener(view -> showPublisherTrustManager());
        content.addView(publisherTrust, new LinearLayout.LayoutParams(-1, dp(48)));
        try {
            List<PluginRecord> records = new LocalPluginRepository(this).list();
            if (!statusMessageActive) status.setText(records.size() + " plugin record(s)");
            if (records.isEmpty()) {
                TextView empty = text("No plugins yet", 18, GREEN);
                empty.setGravity(Gravity.CENTER);
                content.addView(empty, new LinearLayout.LayoutParams(-1, dp(160)));
                TextView guidance = text(
                    "Plugin records will appear here when added through the SYNTAX plugin manager.",
                    14, MUTED_GREEN);
                guidance.setGravity(Gravity.CENTER);
                content.addView(guidance, new LinearLayout.LayoutParams(-1, dp(72)));
                return;
            }
            for (PluginRecord record : records) {
                Button item = button(record.displayName + "  ·  " + record.version
                    + "\n" + record.state.name().replace('_', ' '));
                item.setGravity(Gravity.CENTER_VERTICAL | Gravity.START);
                item.setOnClickListener(view -> showDetails(record));
                LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, dp(68));
                params.bottomMargin = dp(8);
                content.addView(item, params);
            }
        } catch (IOException error) {
            status.setText("Plugin records could not be read");
            TextView failure = text("The local metadata store is invalid or unavailable. "
                + "No records were changed.", 14, MUTED_GREEN);
            content.addView(failure);
        }
    }

    private void showPublisherTrustManager() {
        try {
            com.pearemichael.syntax.plugin.LocalPluginPublisherTrustStore store =
                new com.pearemichael.syntax.plugin.LocalPluginPublisherTrustStore(this);
            LinearLayout panel = new LinearLayout(this);
            panel.setOrientation(LinearLayout.VERTICAL);
            panel.setPadding(dp(12), dp(4), dp(12), dp(4));
            List<com.pearemichael.syntax.plugin.PluginPublisherTrustStore.TrustRecord> records = store.listRecords();
            if (records.isEmpty()) panel.addView(text("No publisher keys are trusted. Unknown publishers remain denied.", 14, MUTED_GREEN));
            for (com.pearemichael.syntax.plugin.PluginPublisherTrustStore.TrustRecord record : records) {
                TextView identity = text("Publisher: " + record.publisherId + "\nKey ID: " + record.keyId
                    + "\nState: " + record.state + "\n" + record.fingerprint, 13, MUTED_GREEN);
                panel.addView(identity, new LinearLayout.LayoutParams(-1, dp(92)));
                if ("ACTIVE".equals(record.state)) {
                    Button revoke = button("Revoke " + record.keyId);
                    revoke.setOnClickListener(view -> new AlertDialog.Builder(this)
                        .setTitle("Revoke publisher key?")
                        .setMessage("This returns this publisher/key pair to deny-by-default. Existing installations are not removed.")
                        .setNegativeButton("Cancel", null)
                        .setPositiveButton("Revoke key", (dialog, which) -> {
                            try {
                                // Stop every active host session before changing publisher trust.
                                // The host does not currently maintain a trusted publisher-to-session index,
                                // so a conservative all-session stop avoids leaving a revoked publisher running.
                                closeRuntimeHost();
                                store.revoke(record.publisherId, record.keyId);
                                showImportStatus("Publisher key revoked. Active plugin sessions were stopped; packages signed by this key will no longer pass trust verification.");
                                showPublisherTrustManager();
                            } catch (IOException failure) {
                                status.setText("Publisher key revocation failed closed: " + failure.getMessage());
                            }
                        }).show());
                    panel.addView(revoke, new LinearLayout.LayoutParams(-1, dp(44)));
                }
                View separator = new View(this);
                separator.setBackgroundColor(Color.rgb(50, 70, 54));
                panel.addView(separator, new LinearLayout.LayoutParams(-1, dp(1)));
            }
            Button enroll = button("Enroll independently verified publisher key");
            enroll.setOnClickListener(view -> showPublisherEnrollmentForm());
            panel.addView(enroll, new LinearLayout.LayoutParams(-1, dp(48)));
            ScrollView scroll = new ScrollView(this);
            scroll.addView(panel);
            new AlertDialog.Builder(this).setTitle("Publisher trust manager")
                .setView(scroll).setNegativeButton("Close", null).show();
        } catch (IOException failure) {
            status.setText("Publisher trust records could not be read: " + failure.getMessage());
        }
    }

    private void showPublisherEnrollmentForm() {
        LinearLayout panel = new LinearLayout(this);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setPadding(dp(12), dp(8), dp(12), dp(8));
        EditText publisher = new EditText(this);
        publisher.setSingleLine(true);
        publisher.setHint("Publisher ID");
        EditText keyId = new EditText(this);
        keyId.setSingleLine(true);
        keyId.setHint("Publisher key ID");
        EditText encodedKey = new EditText(this);
        encodedKey.setHint("Base64 X.509 Ed25519 public key");
        encodedKey.setMinLines(2);
        encodedKey.setInputType(android.text.InputType.TYPE_CLASS_TEXT | android.text.InputType.TYPE_TEXT_FLAG_MULTI_LINE);
        CheckBox verified = new CheckBox(this);
        verified.setText("I independently verified this publisher identity and key fingerprint using a trusted out-of-band source.");
        verified.setTextColor(MUTED_GREEN);
        panel.addView(text("Never enroll a key merely because a plugin package supplied it. Compare its SHA-256 fingerprint with a publisher source you already trust.", 13, MUTED_GREEN));
        panel.addView(publisher);
        panel.addView(keyId);
        panel.addView(encodedKey);
        panel.addView(verified);
        new AlertDialog.Builder(this).setTitle("Enroll publisher key").setView(panel)
            .setNegativeButton("Cancel", null)
            .setPositiveButton("Review fingerprint", (dialog, which) -> {
                try {
                    String publisherId = publisher.getText().toString().trim();
                    String publisherKeyId = keyId.getText().toString().trim();
                    byte[] keyBytes = android.util.Base64.decode(encodedKey.getText().toString().trim(), android.util.Base64.DEFAULT);
                    String fingerprint = com.pearemichael.syntax.plugin.PluginPublisherKeyFingerprint.fromX509Ed25519(keyBytes);
                    if (!verified.isChecked()) {
                        status.setText("Publisher enrollment blocked: independent identity verification was not confirmed.");
                        return;
                    }
                    new AlertDialog.Builder(this).setTitle("Confirm publisher fingerprint")
                        .setMessage("Publisher: " + publisherId + "\nKey ID: " + publisherKeyId + "\nFingerprint: " + fingerprint
                            + "\n\nOnly enroll if this exact fingerprint was independently verified through a trusted publisher channel. Importing a package does not establish trust.")
                        .setNegativeButton("Cancel", null)
                        .setPositiveButton("Enroll trusted key", (confirm, selected) -> {
                            try {
                                new com.pearemichael.syntax.plugin.LocalPluginPublisherTrustStore(this)
                                    .recordExplicitEnrollment(publisherId, publisherKeyId, keyBytes, true);
                                showImportStatus("Publisher key explicitly enrolled after your independent verification.");
                                showPublisherTrustManager();
                            } catch (IOException | IllegalArgumentException | SecurityException failure) {
                                status.setText("Publisher key enrollment failed closed: " + failure.getMessage());
                            }
                        }).show();
                } catch (IllegalArgumentException failure) {
                    status.setText("Publisher key data is invalid: " + failure.getMessage());
                }
            }).show();
    }
    private void showDetails(PluginRecord record) {
        List<String> actions = new java.util.ArrayList<>();
        if (record.state == PluginRecord.State.AVAILABLE || record.state == PluginRecord.State.INSTALL_FAILED) {
            actions.add("Review package and consent");
        }
        if (!record.declaredCapabilities.isEmpty()) actions.add("Manage permissions");
        if (record.state == PluginRecord.State.INSTALLED_DISABLED) {
            actions.add("Verify publisher and compatibility");
            actions.add("Review update package");
            if (hasCompletedRollback(record)) actions.add("Rollback to previous version");
            actions.add("Mark enabled");
        }
        else if (record.state == PluginRecord.State.ENABLED) {
            actions.add("Verify publisher and compatibility");
            actions.add("Mark disabled");
            actions.add("Run once (explicit approval)");
        }
        if (record.state != PluginRecord.State.INSTALL_PENDING) actions.add("Remove record");
        actions.add("Close");

        String message = "Package: " + record.packageName
            + "\nVersion: " + record.version
            + "\nState: " + record.state.name()
            + "\nCompatibility: " + (record.compatibility.isEmpty() ? "Not specified" : record.compatibility)
            + "\nDescription: " + (record.description.isEmpty() ? "Not specified" : record.description)
            + "\nDeclared capabilities: " + (record.declaredCapabilities.isEmpty()
                ? "None" : android.text.TextUtils.join(", ", record.declaredCapabilities))
            + (record.state == PluginRecord.State.AVAILABLE
                ? "\nPublisher trust: not established by adding this candidate." : "")
            + "\n\nCapabilities are denied until explicitly granted. Enabling changes metadata only and does not start plugin code. Disabling stops any matching active runtime before changing metadata.";
        new AlertDialog.Builder(this).setTitle(record.displayName).setMessage(message)
            .setItems(actions.toArray(new String[0]), (dialog, which) -> {
                String action = actions.get(which);
                if ("Review package and consent".equals(action)) choosePackageFile(record);
                else if ("Verify publisher and compatibility".equals(action)) verifyInstalledPublisher(record);
                else if ("Review update package".equals(action)) chooseUpdatePackageFile(record);
                else if ("Rollback to previous version".equals(action)) confirmRollback(record);
                else if ("Manage permissions".equals(action)) showPermissionManager(record);
                else if ("Mark enabled".equals(action)) updateLifecycle(record, true);
                else if ("Mark disabled".equals(action)) updateLifecycle(record, false);
                else if ("Run once (explicit approval)".equals(action)) confirmRunOnce(record);
                else if ("Remove record".equals(action)) confirmRemoveRecord(record);
            }).setNegativeButton("Close", null).show();
    }

    private void verifyInstalledPublisher(PluginRecord record) {
        showImportStatus("Verifying installed publisher identity and current trust…");
        new Thread(() -> {
            String summary;
            try {
                com.pearemichael.syntax.plugin.LocalInstalledPluginPackageVerifier verifier =
                    new com.pearemichael.syntax.plugin.LocalInstalledPluginPackageVerifier(
                        new File(getFilesDir(), "syntax_plugin_packages/installed"),
                        new LocalPluginRepository(this),
                        new com.pearemichael.syntax.plugin.LocalPluginPublisherTrustStore(this),
                        com.pearemichael.syntax.plugin.PluginCapabilityCatalog.supportedVersions(),
                        "1.0.0");
                com.pearemichael.syntax.plugin.LocalInstalledPluginPackageVerifier.InstalledPackageStatus result =
                    verifier.inspectInstalledPackageStatus(record);
                if (result.verified) {
                    summary = "Publisher identity: " + result.publisherId
                        + "\\nPublisher key ID: " + result.publisherKeyId
                        + "\\nPublisher signature: verified against a current host-enrolled key"
                        + "\\nHost API/capability compatibility: valid"
                        + "\\nThis read-only check did not grant permissions or start plugin code.";
                } else {
                    boolean disabled = false;
                    if (record.state == PluginRecord.State.ENABLED) {
                        try {
                            disabled = new com.pearemichael.syntax.plugin.PluginRuntimeLifecycleController(
                                new LocalPluginRepository(this),
                                new com.pearemichael.syntax.plugin.LocalPluginPermissionStore(getFilesDir()),
                                lifecycleRuntimeStopper()).disable(record.id);
                        } catch (Exception ignored) { }
                        if (!disabled) closeRuntimeHost();
                    }
                    summary = "Publisher identity: " + (result.publisherId == null ? "unavailable" : result.publisherId)
                        + "\\nPublisher key ID: " + (result.publisherKeyId == null ? "unavailable" : result.publisherKeyId)
                        + "\\nVerification failed closed: " + result.reason
                        + (record.state == PluginRecord.State.ENABLED
                            ? (disabled ? "\\nThe enabled plugin was stopped and disabled."
                                : "\\nThe runtime host was closed; disabled metadata could not be confirmed.")
                            : "\\nNo plugin code was started.");
                }
            } catch (Exception failure) {
                boolean disabled = false;
                if (record.state == PluginRecord.State.ENABLED) {
                    try {
                        disabled = new com.pearemichael.syntax.plugin.PluginRuntimeLifecycleController(
                            new LocalPluginRepository(this),
                            new com.pearemichael.syntax.plugin.LocalPluginPermissionStore(getFilesDir()),
                            lifecycleRuntimeStopper()).disable(record.id);
                    } catch (Exception ignored) { }
                    if (!disabled) closeRuntimeHost();
                }
                summary = "Publisher verification failed closed: "
                    + (failure.getMessage() == null ? failure.getClass().getSimpleName() : failure.getMessage())
                    + (record.state == PluginRecord.State.ENABLED
                        ? (disabled ? ". Plugin stopped and disabled." : ". Runtime host closed; metadata disable not confirmed.")
                        : ". No plugin code was started.");
            }
            final String message = summary;
            runOnUiThreadIfAlive(() -> showImportStatus(message));
        }).start();
    }

    private void confirmRunOnce(PluginRecord record) {
        String capabilities = record.declaredCapabilities.isEmpty()
                ? "No host capabilities are declared."
                : "Declared host capabilities: " + android.text.TextUtils.join(", ", record.declaredCapabilities)
                    + ". Only separately granted capabilities will be available.";
        new AlertDialog.Builder(this).setTitle("Run plugin once?")
            .setMessage("This will execute the verified plugin entrypoint inside SYNTAX's isolated JavaScript sandbox. "
                + "It will not receive capabilities that have not been explicitly granted. "
                + "A fresh one-time approval is required for this run.\n\n"
                + "Plugin: " + record.displayName + "\nVersion: " + record.version + "\n" + capabilities)
            .setNegativeButton("Cancel", null)
            .setPositiveButton("Run once", (dialog, which) -> startPluginOnce(record))
            .show();
    }

    /** Called only after the user presses the positive Run once confirmation button. */
    private void startPluginOnce(PluginRecord selected) {
        final com.pearemichael.syntax.plugin.PluginRuntimeCompositionRoot host;
        final com.pearemichael.syntax.plugin.OneShotPluginRunApproval approval;
        try {
            host = ensureRuntimeRoot();
            approval = runApproval;
            approval.issueFromConfirmedRunAction(selected.id, selected.version);
        } catch (RuntimeException failure) {
            status.setText("Plugin was not started: host runtime is unavailable.");
            return;
        }
        status.setText("Revalidating package, publisher trust and explicit grants…");
        new Thread(() -> {
            try {
                LocalPluginRepository repository = new LocalPluginRepository(this);
                PluginRecord current = repository.get(selected.id);
                if (current == null || !current.equals(selected)
                        || current.state != PluginRecord.State.ENABLED) {
                    throw new SecurityException("Plugin state changed; reopen its details and confirm Run again");
                }
                com.pearemichael.syntax.plugin.LocalInstalledPluginPackageVerifier verifier =
                    new com.pearemichael.syntax.plugin.LocalInstalledPluginPackageVerifier(
                        new File(getFilesDir(), "syntax_plugin_packages/installed"),
                        repository,
                        new com.pearemichael.syntax.plugin.LocalPluginPublisherTrustStore(this),
                        com.pearemichael.syntax.plugin.PluginCapabilityCatalog.supportedVersions(),
                        "1.0.0");
                com.pearemichael.syntax.plugin.VerifiedPluginEntrypoint entrypoint =
                    verifier.loadVerifiedEntrypoint(current);
                if (entrypoint == null) {
                    throw new SecurityException("Installed package or publisher trust could not be verified");
                }
                if (isFinishing() || isDestroyed()) {
                    throw new SecurityException("PMS screen closed before the explicit Run request completed");
                }
                host.start(current.id, entrypoint);
                showImportStatus("Plugin started in the isolated runtime after your one-time Run approval. "
                    + "Use Mark disabled or leave Plugin Management to stop it.");
            } catch (Exception failure) {
                approval.clear(selected.id, selected.version);
                String detail = failure.getMessage();
                showImportStatus("Plugin was not started: "
                    + (detail == null || detail.trim().isEmpty()
                        ? failure.getClass().getSimpleName() : detail));
            }
        }, "syntax-pms-explicit-plugin-run").start();
    }

    private synchronized com.pearemichael.syntax.plugin.PluginRuntimeCompositionRoot ensureRuntimeRoot() {
        if (runtimeRoot != null) return runtimeRoot;
        LocalPluginRepository repository = new LocalPluginRepository(this);
        com.pearemichael.syntax.plugin.LocalPluginPermissionStore permissions =
            new com.pearemichael.syntax.plugin.LocalPluginPermissionStore(getFilesDir());
        com.pearemichael.syntax.plugin.LocalPluginPublisherTrustStore trust =
            new com.pearemichael.syntax.plugin.LocalPluginPublisherTrustStore(this);
        com.pearemichael.syntax.plugin.LocalInstalledPluginPackageVerifier verifier =
            new com.pearemichael.syntax.plugin.LocalInstalledPluginPackageVerifier(
                new File(getFilesDir(), "syntax_plugin_packages/installed"),
                repository, trust,
                com.pearemichael.syntax.plugin.PluginCapabilityCatalog.supportedVersions(), "1.0.0");
        com.pearemichael.syntax.plugin.PluginCapabilityEnforcer enforcer =
            new com.pearemichael.syntax.plugin.PluginCapabilityEnforcer(
                repository, permissions,
                com.pearemichael.syntax.plugin.PluginCapabilityCatalog.supportedVersions(), verifier);
        runApproval = new com.pearemichael.syntax.plugin.OneShotPluginRunApproval();
        runtimeRoot = new com.pearemichael.syntax.plugin.PluginRuntimeCompositionRoot(
            this, enforcer,
            new com.pearemichael.syntax.plugin.PluginHostPanelPresenter(this),
            new com.pearemichael.syntax.plugin.PluginHostHealthSummaryProvider(this),
            runApproval);
        return runtimeRoot;
    }

    private com.pearemichael.syntax.plugin.PluginRuntimeLifecycleController.RuntimeStopper
            lifecycleRuntimeStopper() {
        return new com.pearemichael.syntax.plugin.PluginRuntimeLifecycleController.RuntimeStopper() {
            @Override public void stop(String pluginId, String reason) {
                stopPluginRuntime(pluginId, reason);
            }
            @Override public void beginTransition(String pluginId) {
                com.pearemichael.syntax.plugin.AndroidXPluginRuntime.beginLifecycleTransition(pluginId);
            }
            @Override public void endTransition(String pluginId) {
                com.pearemichael.syntax.plugin.AndroidXPluginRuntime.endLifecycleTransition(pluginId);
            }
        };
    }

    /** Keep root-owned session maps in sync; the static fallback covers pre-root sessions. */
    private void stopPluginRuntime(String pluginId, String reason) {
        if (runApproval != null) runApproval.clearPlugin(pluginId);
        if (runtimeRoot != null) runtimeRoot.stop(pluginId, reason);
        else com.pearemichael.syntax.plugin.AndroidXPluginRuntime.stopPlugin(pluginId, reason);
    }

    private void choosePackageFile(PluginRecord record) {
        pendingNewImport = false;
        pendingUpdateRecord = null;
        pendingImportRecord = record;
        Intent picker = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        picker.addCategory(Intent.CATEGORY_OPENABLE);
        picker.setType("application/zip");
        picker.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        try {
            startActivityForResult(picker, REQUEST_PLUGIN_PACKAGE);
        } catch (android.content.ActivityNotFoundException unavailable) {
            status.setText("No document picker is available");
            pendingImportRecord = null;
        }
    }

    private void chooseUpdatePackageFile(PluginRecord record) {
        pendingNewImport = false;
        pendingImportRecord = null;
        pendingUpdateRecord = record;
        Intent picker = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        picker.addCategory(Intent.CATEGORY_OPENABLE);
        picker.setType("application/zip");
        picker.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        try {
            startActivityForResult(picker, REQUEST_PLUGIN_PACKAGE);
        } catch (android.content.ActivityNotFoundException unavailable) {
            status.setText("No document picker is available");
            pendingUpdateRecord = null;
        }
    }

    @Override protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode != REQUEST_PLUGIN_PACKAGE) return;
        PluginRecord updateRecord = pendingUpdateRecord;
        PluginRecord record = pendingImportRecord;
        boolean newImport = pendingNewImport;
        pendingUpdateRecord = null;
        pendingImportRecord = null;
        pendingNewImport = false;
        if (resultCode != RESULT_OK || data == null || data.getData() == null
                || (record == null && updateRecord == null && !newImport)) {
            status.setText("Package review cancelled");
            return;
        }
        Uri uri = data.getData();
        status.setText(newImport ? "Validating first-import candidate…" : "Copying package into private staging…");
        if (newImport) {
            new Thread(() -> registerAndReviewSelectedPackage(uri)).start();
        } else if (updateRecord != null) {
            new Thread(() -> reviewSelectedUpdatePackage(uri, updateRecord)).start();
        } else {
            new Thread(() -> reviewSelectedPackage(uri, record)).start();
        }
    }

    private void chooseNewPackageFile() {
        pendingImportRecord = null;
        pendingNewImport = true;
        Intent picker = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        picker.addCategory(Intent.CATEGORY_OPENABLE);
        picker.setType("application/zip");
        picker.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        try {
            startActivityForResult(picker, REQUEST_PLUGIN_PACKAGE);
        } catch (android.content.ActivityNotFoundException unavailable) {
            status.setText("No document picker is available");
            pendingNewImport = false;
        }
    }

    private void registerAndReviewSelectedPackage(Uri uri) {
        File source = null;
        try {
            source = File.createTempFile("syntax-candidate-", ".zip", getCacheDir());
            long copied = 0L;
            try (InputStream input = getContentResolver().openInputStream(uri);
                    FileOutputStream output = new FileOutputStream(source, false)) {
                if (input == null) throw new IOException("Package source unavailable");
                byte[] buffer = new byte[8192];
                int read;
                while ((read = input.read(buffer)) != -1) {
                    copied += read;
                    if (copied > com.pearemichael.syntax.plugin.PluginStrictZipArchiveInspector.MAX_ARCHIVE_BYTES) {
                        throw new IOException("Package exceeds host size limit");
                    }
                    output.write(buffer, 0, read);
                }
                output.flush();
                output.getFD().sync();
            }
            PluginRecord candidate =
                com.pearemichael.syntax.plugin.PluginPackageCandidateReader.readInstallCandidate(
                    source, com.pearemichael.syntax.plugin.PluginCapabilityCatalog.supportedVersions(),
                    "1.0.0");
            LocalPluginRepository repository = new LocalPluginRepository(this);
            if (!repository.putIfAbsent(candidate)) {
                throw new IOException("A plugin record with this ID already exists. This first-import path will not replace or update an existing plugin.");
            }
            showImportStatus("Untrusted candidate added as AVAILABLE. Publisher trust, consent and installation have not been granted. Starting the separate package review…");
            runOnUiThreadIfAlive(this::refresh);
            reviewSelectedPackageFile(source, candidate, copied);
        } catch (Exception failure) {
            showImportStatus("First-import candidate rejected: "
                + (failure.getMessage() == null ? failure.getClass().getSimpleName() : failure.getMessage())
                + ". No package was installed or executed.");
        } finally {
            if (source != null) source.delete();
        }
    }

    private void reviewSelectedPackage(Uri uri, PluginRecord record) {
        File source = null;
        try {
            source = File.createTempFile("syntax-import-", ".zip", getCacheDir());
            long copied = 0L;
            try (InputStream input = getContentResolver().openInputStream(uri);
                    FileOutputStream output = new FileOutputStream(source, false)) {
                if (input == null) throw new IOException("Package source unavailable");
                byte[] buffer = new byte[8192];
                int read;
                while ((read = input.read(buffer)) != -1) {
                    copied += read;
                    if (copied > com.pearemichael.syntax.plugin.PluginStrictZipArchiveInspector.MAX_ARCHIVE_BYTES) {
                        throw new IOException("Package exceeds host size limit");
                    }
                    output.write(buffer, 0, read);
                }
                output.flush();
                output.getFD().sync();
            }
            reviewSelectedPackageFile(source, record, copied);
        } catch (Exception failure) {
            showImportStatus("Package review failed closed: "
                + (failure.getMessage() == null ? failure.getClass().getSimpleName() : failure.getMessage()));
        } finally {
            if (source != null) source.delete();
        }
    }

    /** Reviews the exact same immutable temp bytes used to derive first-import metadata. */
    private void reviewSelectedPackage(Uri uri, PluginRecord record) {
        File source = null;
        com.pearemichael.syntax.plugin.PluginPackageStagingStore.StagedPackage staged = null;
        com.pearemichael.syntax.plugin.PluginPackageStagingStore stagingStore = null;
        try {
            source = File.createTempFile("syntax-import-", ".zip", getCacheDir());
            long copied = 0L;
            try (InputStream input = getContentResolver().openInputStream(uri);
                    FileOutputStream output = new FileOutputStream(source, false)) {
                if (input == null) throw new IOException("Package source unavailable");
                byte[] buffer = new byte[8192];
                int read;
                while ((read = input.read(buffer)) != -1) {
                    copied += read;
                    if (copied > com.pearemichael.syntax.plugin.PluginStrictZipArchiveInspector.MAX_ARCHIVE_BYTES) {
                        throw new IOException("Package exceeds host size limit");
                    }
                    output.write(buffer, 0, read);
                }
                output.flush();
                output.getFD().sync();
            }
            String digest = digest(source);
            com.pearemichael.syntax.plugin.PluginPackageDescriptor descriptor =
                new com.pearemichael.syntax.plugin.PluginPackageDescriptor(record.id,
                    record.packageName, record.version, digest, copied);
            stagingStore = new com.pearemichael.syntax.plugin.PluginPackageStagingStore(this);
            staged = stagingStore.stage(source, descriptor);
            final com.pearemichael.syntax.plugin.PluginPackageStagingStore staging = stagingStore;
            com.pearemichael.syntax.plugin.PluginPackagePreflightService.Result result =
                new com.pearemichael.syntax.plugin.PluginPackagePreflightService().inspectStagedPackage(
                    staged, descriptor, record, com.pearemichael.syntax.plugin.PluginCapabilityCatalog.supportedVersions(), "1.0.0",
                    new com.pearemichael.syntax.plugin.LocalPluginPublisherTrustStore(PluginManagementActivity.this));
            if (!result.structurallyValid || result.admitted || result.publisherId == null) {
                staging.delete(staged);
                staged = null;
                showImportStatus("Package preflight rejected: " + result.reason);
                return;
            }
            final com.pearemichael.syntax.plugin.PluginPackageStagingStore.StagedPackage ready = staged;
            final com.pearemichael.syntax.plugin.LocalPluginInstallConsentStore consentStore =
                new com.pearemichael.syntax.plugin.LocalPluginInstallConsentStore(getFilesDir());
            final com.pearemichael.syntax.plugin.PluginInstallReviewCoordinator review =
                new com.pearemichael.syntax.plugin.PluginInstallReviewCoordinator(
                    new File(getFilesDir(), "syntax_plugin_install_transactions"));
            final com.pearemichael.syntax.plugin.PluginInstallTransactionJournal.Transaction transaction =
                review.beginReview(ready, descriptor, record, result.publisherId, "1.0.0",
                    com.pearemichael.syntax.plugin.PluginCapabilityCatalog.VERSION,
                    com.pearemichael.syntax.plugin.PluginCapabilityCatalog.supportedVersions());
            runOnUiThreadIfAlive(() -> {
                try {
                    PluginInstallConsentConfirmation.show(this, descriptor,
                        result.publisherId, ready, consentStore,
                        new PluginInstallConsentConfirmation.Callback() {
                    @Override public void onConsentRecorded() {
                        new Thread(() -> {
                            try {
                                com.pearemichael.syntax.plugin.PluginInstallTransactionJournal.Transaction pending =
                                    review.recordExplicitConsent(transaction.id, ready, consentStore);
                                com.pearemichael.syntax.plugin.PluginHostAdmissionReviewService.Result eligibility =
                                    new com.pearemichael.syntax.plugin.PluginHostAdmissionReviewService().review(
                                        pending, ready, record, consentStore,
                                        new com.pearemichael.syntax.plugin.LocalPluginPublisherTrustStore(PluginManagementActivity.this),
                                        com.pearemichael.syntax.plugin.PluginCapabilityCatalog.supportedVersions(),
                                        "1.0.0",
                                        com.pearemichael.syntax.plugin.PluginCapabilityCatalog.VERSION);
                                if (eligibility.eligibleForExplicitHostDecision) {
                                    showImportStatus("Package passed the fresh read-only admission review. Awaiting a separate host installation decision.");
                                    runOnUiThreadIfAlive(() -> new AlertDialog.Builder(PluginManagementActivity.this)
                                        .setTitle("Install plugin disabled?")
                                        .setMessage("The package, publisher signature, current trust, exact consent, host API and capability catalogue have been rechecked. Install the verified package into SYNTAX private storage as INSTALLED_DISABLED? Plugin code will not execute and all capabilities remain denied until separately granted.")
                                        .setNegativeButton("Not now", null)
                                        .setPositiveButton("Install disabled", (confirm, selected) ->
                                            installReviewedPackage(ready, staging, descriptor, record, consentStore))
                                        .show());
                                } else {
                                    showImportStatus("Read-only admission review: NOT ELIGIBLE. "
                                        + eligibility.reason + ". No admission or installation occurred.");
                                }
                            } catch (Exception failure) {
                                boolean consentRemovalVerified = false;
                                try {
                                    consentStore.revoke(descriptor.pluginId, result.publisherId,
                                        descriptor.version, descriptor.sha256);
                                    consentRemovalVerified = !consentStore.hasConsent(descriptor.pluginId,
                                        result.publisherId, descriptor.version, descriptor.sha256);
                                } catch (IOException | RuntimeException ignored) {
                                    // The status below must not imply that a failed revocation succeeded.
                                }
                                String consentStatus = consentRemovalVerified
                                    ? "The exact consent record is confirmed absent."
                                    : "WARNING: exact consent removal could not be verified; consent may remain stored. Do not assume it was withdrawn.";
                                discardReview(review, transaction.id, staging, ready,
                                    "Post-consent review failed. " + consentStatus);
                            }
                        }).start();
                    }
                    @Override public void onConsentFailed(String reason) {
                        discardReview(review, transaction.id, staging, ready,
                            "Consent not saved: " + reason);
                    }
                    @Override public void onConsentCancelled() {
                        discardReview(review, transaction.id, staging, ready,
                            "Package consent cancelled; no decision was recorded.");
                    }
                    });
                } catch (RuntimeException dialogFailure) {
                    discardReview(review, transaction.id, staging, ready,
                        "Consent confirmation could not be opened. No new consent was recorded.");
                }
            });
            staged = null;
        } catch (Exception failure) {
            String failureStatus = "Package review failed closed: " + failure.getMessage();
            if (staged != null && stagingStore != null) {
                try {
                    com.pearemichael.syntax.plugin.PluginInstallReviewCoordinator recovery =
                        new com.pearemichael.syntax.plugin.PluginInstallReviewCoordinator(
                            new File(getFilesDir(), "syntax_plugin_install_transactions"));
                    boolean payloadRemoved =
                        recovery.rollbackAndCleanupReviewIfPresent(staged, stagingStore);
                    showImportStatus(failureStatus + (payloadRemoved
                        ? " Staged payload was safely removed after journal-bound rollback."
                        : " No staged payload remains; any matching orphan record was cleaned up."));
                } catch (IOException | RuntimeException cleanupFailure) {
                    showImportStatus(failureStatus
                        + " Rollback/cleanup could not be fully confirmed; staged package state is uncertain "
                        + "and requires rollback-only recovery. Do not retry this package until the journal is reviewed.");
                }
            } else {
                showImportStatus(failureStatus);
            }
        } finally {
            if (source != null) source.delete();
        }
    }


    /** Reviews the exact immutable temp bytes used to derive first-import metadata. */
    private void reviewSelectedPackageFile(File source, PluginRecord record, long copied) {
        com.pearemichael.syntax.plugin.PluginPackageStagingStore.StagedPackage staged = null;
        com.pearemichael.syntax.plugin.PluginPackageStagingStore stagingStore = null;
        try {
            String digest = digest(source);
            com.pearemichael.syntax.plugin.PluginPackageDescriptor descriptor =
                new com.pearemichael.syntax.plugin.PluginPackageDescriptor(record.id,
                    record.packageName, record.version, digest, copied);
            stagingStore = new com.pearemichael.syntax.plugin.PluginPackageStagingStore(this);
            staged = stagingStore.stage(source, descriptor);
            final com.pearemichael.syntax.plugin.PluginPackageStagingStore staging = stagingStore;
            com.pearemichael.syntax.plugin.PluginPackagePreflightService.Result result =
                new com.pearemichael.syntax.plugin.PluginPackagePreflightService().inspectStagedPackage(
                    staged, descriptor, record, com.pearemichael.syntax.plugin.PluginCapabilityCatalog.supportedVersions(), "1.0.0",
                    new com.pearemichael.syntax.plugin.LocalPluginPublisherTrustStore(PluginManagementActivity.this));
            if (!result.structurallyValid || result.admitted || result.publisherId == null) {
                staging.delete(staged);
                staged = null;
                showImportStatus("Package preflight rejected: " + result.reason);
                return;
            }
            final com.pearemichael.syntax.plugin.PluginPackageStagingStore.StagedPackage ready = staged;
            final com.pearemichael.syntax.plugin.LocalPluginInstallConsentStore consentStore =
                new com.pearemichael.syntax.plugin.LocalPluginInstallConsentStore(getFilesDir());
            final com.pearemichael.syntax.plugin.PluginInstallReviewCoordinator review =
                new com.pearemichael.syntax.plugin.PluginInstallReviewCoordinator(
                    new File(getFilesDir(), "syntax_plugin_install_transactions"));
            final com.pearemichael.syntax.plugin.PluginInstallTransactionJournal.Transaction transaction =
                review.beginReview(ready, descriptor, record, result.publisherId, "1.0.0",
                    com.pearemichael.syntax.plugin.PluginCapabilityCatalog.VERSION,
                    com.pearemichael.syntax.plugin.PluginCapabilityCatalog.supportedVersions());
            runOnUiThreadIfAlive(() -> {
                try {
                    PluginInstallConsentConfirmation.show(this, descriptor,
                        result.publisherId, ready, consentStore,
                        new PluginInstallConsentConfirmation.Callback() {
                    @Override public void onConsentRecorded() {
                        new Thread(() -> {
                            try {
                                com.pearemichael.syntax.plugin.PluginInstallTransactionJournal.Transaction pending =
                                    review.recordExplicitConsent(transaction.id, ready, consentStore);
                                com.pearemichael.syntax.plugin.PluginHostAdmissionReviewService.Result eligibility =
                                    new com.pearemichael.syntax.plugin.PluginHostAdmissionReviewService().review(
                                        pending, ready, record, consentStore,
                                        new com.pearemichael.syntax.plugin.LocalPluginPublisherTrustStore(PluginManagementActivity.this),
                                        com.pearemichael.syntax.plugin.PluginCapabilityCatalog.supportedVersions(),
                                        "1.0.0",
                                        com.pearemichael.syntax.plugin.PluginCapabilityCatalog.VERSION);
                                if (eligibility.eligibleForExplicitHostDecision) {
                                    showImportStatus("Package passed the fresh read-only admission review. Awaiting a separate host installation decision.");
                                    runOnUiThreadIfAlive(() -> new AlertDialog.Builder(PluginManagementActivity.this)
                                        .setTitle("Install plugin disabled?")
                                        .setMessage("The package, publisher signature, current trust, exact consent, host API and capability catalogue have been rechecked. Install the verified package into SYNTAX private storage as INSTALLED_DISABLED? Plugin code will not execute and all capabilities remain denied until separately granted.")
                                        .setNegativeButton("Not now", null)
                                        .setPositiveButton("Install disabled", (confirm, selected) ->
                                            installReviewedPackage(ready, staging, descriptor, record, consentStore))
                                        .show());
                                } else {
                                    showImportStatus("Read-only admission review: NOT ELIGIBLE. "
                                        + eligibility.reason + ". No admission or installation occurred.");
                                }
                            } catch (Exception failure) {
                                boolean consentRemovalVerified = false;
                                try {
                                    consentStore.revoke(descriptor.pluginId, result.publisherId,
                                        descriptor.version, descriptor.sha256);
                                    consentRemovalVerified = !consentStore.hasConsent(descriptor.pluginId,
                                        result.publisherId, descriptor.version, descriptor.sha256);
                                } catch (IOException | RuntimeException ignored) {
                                    // The status below must not imply that a failed revocation succeeded.
                                }
                                String consentStatus = consentRemovalVerified
                                    ? "The exact consent record is confirmed absent."
                                    : "WARNING: exact consent removal could not be verified; consent may remain stored. Do not assume it was withdrawn.";
                                discardReview(review, transaction.id, staging, ready,
                                    "Post-consent review failed. " + consentStatus);
                            }
                        }).start();
                    }
                    @Override public void onConsentFailed(String reason) {
                        discardReview(review, transaction.id, staging, ready,
                            "Consent not saved: " + reason);
                    }
                    @Override public void onConsentCancelled() {
                        discardReview(review, transaction.id, staging, ready,
                            "Package consent cancelled; no decision was recorded.");
                    }
                    });
                } catch (RuntimeException dialogFailure) {
                    discardReview(review, transaction.id, staging, ready,
                        "Consent confirmation could not be opened. No new consent was recorded.");
                }
            });
            staged = null;
        } catch (Exception failure) {
            String failureStatus = "Package review failed closed: " + failure.getMessage();
            if (staged != null && stagingStore != null) {
                try {
                    com.pearemichael.syntax.plugin.PluginInstallReviewCoordinator recovery =
                        new com.pearemichael.syntax.plugin.PluginInstallReviewCoordinator(
                            new File(getFilesDir(), "syntax_plugin_install_transactions"));
                    boolean payloadRemoved =
                        recovery.rollbackAndCleanupReviewIfPresent(staged, stagingStore);
                    showImportStatus(failureStatus + (payloadRemoved
                        ? " Staged payload was safely removed after journal-bound rollback."
                        : " No staged payload remains; any matching orphan record was cleaned up."));
                } catch (IOException | RuntimeException cleanupFailure) {
                    showImportStatus(failureStatus
                        + " Rollback/cleanup could not be fully confirmed; staged package state is uncertain "
                        + "and requires rollback-only recovery. Do not retry this package until the journal is reviewed.");
                }
            } else {
                showImportStatus(failureStatus);
            }
        }
    }

    private void reviewSelectedUpdatePackage(Uri uri, PluginRecord installedRecord) {
        File source = null;
        com.pearemichael.syntax.plugin.PluginPackageStagingStore.StagedPackage staged = null;
        com.pearemichael.syntax.plugin.PluginPackageStagingStore stagingStore = null;
        com.pearemichael.syntax.plugin.PluginInstallReviewCoordinator review = null;
        String transactionId = null;
        try {
            source = File.createTempFile("syntax-update-import-", ".zip", getCacheDir());
            long copied = 0L;
            try (InputStream input = getContentResolver().openInputStream(uri);
                    FileOutputStream output = new FileOutputStream(source, false)) {
                if (input == null) throw new IOException("Update package source unavailable");
                byte[] buffer = new byte[8192];
                int read;
                while ((read = input.read(buffer)) != -1) {
                    copied += read;
                    if (copied > com.pearemichael.syntax.plugin.PluginStrictZipArchiveInspector.MAX_ARCHIVE_BYTES) {
                        throw new IOException("Update package exceeds host size limit");
                    }
                    output.write(buffer, 0, read);
                }
                output.flush();
                output.getFD().sync();
            }
            com.pearemichael.syntax.plugin.PluginRecord candidate =
                com.pearemichael.syntax.plugin.PluginPackageCandidateReader.readUpdateCandidate(
                    source, installedRecord);
            String digest = digest(source);
            com.pearemichael.syntax.plugin.PluginPackageDescriptor descriptor =
                new com.pearemichael.syntax.plugin.PluginPackageDescriptor(candidate.id,
                    candidate.packageName, candidate.version, digest, copied);
            stagingStore = new com.pearemichael.syntax.plugin.PluginPackageStagingStore(this);
            staged = stagingStore.stage(source, descriptor);
            final com.pearemichael.syntax.plugin.PluginPackageStagingStore staging = stagingStore;
            com.pearemichael.syntax.plugin.LocalPluginPublisherTrustStore trust =
                new com.pearemichael.syntax.plugin.LocalPluginPublisherTrustStore(this);
            com.pearemichael.syntax.plugin.PluginPackagePreflightService.Result result =
                new com.pearemichael.syntax.plugin.PluginPackagePreflightService().inspectStagedPackage(
                    staged, descriptor, candidate,
                    com.pearemichael.syntax.plugin.PluginCapabilityCatalog.supportedVersions(),
                    "1.0.0", trust);
            if (!result.structurallyValid || result.admitted || result.publisherId == null) {
                staging.delete(staged);
                staged = null;
                showImportStatus("Update package preflight rejected: " + result.reason);
                return;
            }
            // The update coordinator re-verifies the installed publisher and enforces exact
            // publisher continuity at the final host decision, immediately before replacement.
            final com.pearemichael.syntax.plugin.PluginPackageStagingStore.StagedPackage ready = staged;
            final com.pearemichael.syntax.plugin.LocalPluginInstallConsentStore consentStore =
                new com.pearemichael.syntax.plugin.LocalPluginInstallConsentStore(getFilesDir());
            review = new com.pearemichael.syntax.plugin.PluginInstallReviewCoordinator(
                new File(getFilesDir(), "syntax_plugin_install_transactions"));
            final com.pearemichael.syntax.plugin.PluginInstallTransactionJournal.Transaction transaction =
                review.beginReview(ready, descriptor, candidate, result.publisherId, "1.0.0",
                    com.pearemichael.syntax.plugin.PluginCapabilityCatalog.VERSION,
                    com.pearemichael.syntax.plugin.PluginCapabilityCatalog.supportedVersions());
            transactionId = transaction.id;
            final com.pearemichael.syntax.plugin.PluginInstallReviewCoordinator activeReview = review;
            runOnUiThreadIfAlive(() -> {
                try {
                    PluginInstallConsentConfirmation.show(this, descriptor, result.publisherId,
                        ready, consentStore, new PluginInstallConsentConfirmation.Callback() {
                            @Override public void onConsentRecorded() {
                                new Thread(() -> {
                                    try {
                                        com.pearemichael.syntax.plugin.PluginInstallTransactionJournal.Transaction pending =
                                            activeReview.recordExplicitConsent(transaction.id, ready, consentStore);
                                        com.pearemichael.syntax.plugin.PluginHostAdmissionReviewService.Result eligibility =
                                            new com.pearemichael.syntax.plugin.PluginHostAdmissionReviewService().review(
                                                pending, ready, candidate, consentStore,
                                                new com.pearemichael.syntax.plugin.LocalPluginPublisherTrustStore(PluginManagementActivity.this),
                                                com.pearemichael.syntax.plugin.PluginCapabilityCatalog.supportedVersions(),
                                                "1.0.0", com.pearemichael.syntax.plugin.PluginCapabilityCatalog.VERSION);
                                        if (!eligibility.eligibleForExplicitHostDecision) {
                                            discardUpdateReview(activeReview, transaction.id, staging, ready,
                                                descriptor, result.publisherId, consentStore,
                                                "Update admission review failed: " + eligibility.reason);
                                            return;
                                        }
                                        showImportStatus("Update passed fresh package, signature, trust and consent checks. Awaiting separate host confirmation.");
                                        runOnUiThreadIfAlive(() -> new AlertDialog.Builder(PluginManagementActivity.this)
                                            .setTitle("Update plugin while disabled?")
                                            .setMessage("Replace " + installedRecord.version + " with " + candidate.version
                                                + "? The plugin must remain disabled. The previous verified package is retained. "
                                                + "All existing capability decisions will be cleared and must be granted again. "
                                                + "The update will not execute plugin code.")
                                            .setNegativeButton("Not now", (dialog, which) ->
                                                discardUpdateReview(activeReview, transaction.id, staging, ready,
                                                    descriptor, result.publisherId, consentStore,
                                                    "Plugin update cancelled; no package version was switched."))
                                            .setPositiveButton("Update disabled", (dialog, which) ->
                                                updateReviewedPackage(ready, staging, descriptor,
                                                    installedRecord, candidate, consentStore))
                                            .show());
                                    } catch (Exception failure) {
                                        discardUpdateReview(activeReview, transaction.id, staging, ready,
                                            descriptor, result.publisherId, consentStore,
                                            "Update review failed closed: " + failure.getMessage());
                                    }
                                }, "syntax-pms-update-admission-review").start();
                            }
                            @Override public void onConsentFailed(String reason) {
                                discardReview(activeReview, transaction.id, staging, ready,
                                    "Update consent not saved: " + reason);
                            }
                            @Override public void onConsentCancelled() {
                                discardReview(activeReview, transaction.id, staging, ready,
                                    "Update consent cancelled; no update was made.");
                            }
                        });
                } catch (RuntimeException dialogFailure) {
                    discardReview(activeReview, transaction.id, staging, ready,
                        "Update consent confirmation could not be opened; no update was made.");
                }
            });
            staged = null;
        } catch (Exception failure) {
            String message = "Plugin update review failed closed: " + failure.getMessage();
            if (staged != null && stagingStore != null) {
                try {
                    if (review != null && transactionId != null) {
                        review.cancelReview(transactionId, staged);
                        review.cleanupRolledBackReview(staged.stagingId, stagingStore);
                    } else {
                        stagingStore.delete(staged);
                    }
                } catch (IOException | RuntimeException cleanupFailure) {
                    message += " Safe rollback/cleanup remains pending; do not retry until recovery completes.";
                }
            }
            showImportStatus(message);
        } finally {
            if (source != null) source.delete();
        }
    }

    private void updateReviewedPackage(
            com.pearemichael.syntax.plugin.PluginPackageStagingStore.StagedPackage staged,
            com.pearemichael.syntax.plugin.PluginPackageStagingStore staging,
            com.pearemichael.syntax.plugin.PluginPackageDescriptor descriptor,
            PluginRecord previousRecord, PluginRecord candidateRecord,
            com.pearemichael.syntax.plugin.LocalPluginInstallConsentStore consentStore) {
        new Thread(() -> {
            try {
                com.pearemichael.syntax.plugin.PluginPackageUpdateCoordinator coordinator =
                    new com.pearemichael.syntax.plugin.PluginPackageUpdateCoordinator(
                        new File(getFilesDir(), "syntax_plugin_packages/installed"),
                        new File(getFilesDir(), "syntax_plugin_install_transactions"),
                        new LocalPluginRepository(this));
                com.pearemichael.syntax.plugin.PluginPackageUpdateCoordinator.Result result =
                    coordinator.updateDisabled(staged, staging, descriptor, previousRecord,
                        candidateRecord, consentStore,
                        new com.pearemichael.syntax.plugin.LocalPluginPublisherTrustStore(this),
                        new com.pearemichael.syntax.plugin.LocalPluginPermissionStore(getFilesDir()),
                        com.pearemichael.syntax.plugin.PluginCapabilityCatalog.supportedVersions(),
                        "1.0.0", com.pearemichael.syntax.plugin.PluginCapabilityCatalog.VERSION, true);
                showImportStatus("Plugin updated to " + result.record.version
                    + " as INSTALLED_DISABLED. Existing capability decisions were cleared; "
                    + "the previous verified package remains stored. No plugin code was executed. "
                    + (result.stagedCopyRemoved ? "Staged copy removed." : "Staged cleanup remains pending."));
                runOnUiThreadIfAlive(this::refresh);
            } catch (Exception failure) {
                showImportStatus("Plugin update did not complete: "
                    + (failure.getMessage() == null ? failure.getClass().getSimpleName() : failure.getMessage())
                    + ". The existing installed version remains authoritative unless durable metadata read-back proves otherwise.");
            }
        }, "syntax-pms-update-disabled").start();
    }

    private boolean hasCompletedRollback(PluginRecord record) {
        try {
            for (com.pearemichael.syntax.plugin.PluginPackageUpdateJournal.Transaction tx
                    : new com.pearemichael.syntax.plugin.PluginPackageUpdateJournal(
                        new File(getFilesDir(), "syntax_plugin_install_transactions")).list()) {
                if (tx.state == com.pearemichael.syntax.plugin.PluginPackageUpdateJournal.State.COMPLETED
                        && tx.candidateRecord.equals(record)) return true;
            }
        } catch (IOException | RuntimeException ignored) {
            // Corrupt or unavailable journal: hide rollback rather than infer a target.
        }
        return false;
    }

    private void confirmRollback(PluginRecord currentRecord) {
        com.pearemichael.syntax.plugin.PluginPackageUpdateJournal.Transaction selected = null;
        try {
            for (com.pearemichael.syntax.plugin.PluginPackageUpdateJournal.Transaction tx
                    : new com.pearemichael.syntax.plugin.PluginPackageUpdateJournal(
                        new File(getFilesDir(), "syntax_plugin_install_transactions")).list()) {
                if (tx.state == com.pearemichael.syntax.plugin.PluginPackageUpdateJournal.State.COMPLETED
                        && tx.candidateRecord.equals(currentRecord)
                        && (selected == null || tx.updatedAt > selected.updatedAt)) selected = tx;
            }
        } catch (IOException | RuntimeException failure) {
            status.setText("Rollback journal unavailable; no package was changed");
            return;
        }
        if (selected == null) {
            status.setText("No verified previous package is available for rollback");
            return;
        }
        final String updateId = selected.id;
        final String previousVersion = selected.previousRecord.version;
        new AlertDialog.Builder(this).setTitle("Roll back plugin update?")
            .setMessage("Restore version " + previousVersion + " instead of " + currentRecord.version
                + "? SYNTAX will recheck the previous package digest, signature and current publisher trust. "
                + "The plugin will remain disabled. All capability decisions will be cleared and must be "
                + "granted again. No plugin code will be executed.")
            .setNegativeButton("Cancel", null)
            .setPositiveButton("Rollback disabled", (dialog, which) -> {
                status.setText("Verifying previous package and rolling back…");
                new Thread(() -> {
                    try {
                        new com.pearemichael.syntax.plugin.PluginPackageUpdateCoordinator(
                            new File(getFilesDir(), "syntax_plugin_packages/installed"),
                            new File(getFilesDir(), "syntax_plugin_install_transactions"),
                            new LocalPluginRepository(this))
                            .rollbackCompletedUpdate(updateId, true,
                                new com.pearemichael.syntax.plugin.LocalPluginPublisherTrustStore(this),
                                new com.pearemichael.syntax.plugin.LocalPluginPermissionStore(getFilesDir()),
                                com.pearemichael.syntax.plugin.PluginCapabilityCatalog.supportedVersions(),
                                "1.0.0");
                        showImportStatus("Plugin restored to " + previousVersion
                            + " as INSTALLED_DISABLED. Capability decisions remain denied and must be "
                            + "granted again. No plugin code was executed.");
                        runOnUiThreadIfAlive(this::refresh);
                    } catch (Exception failure) {
                        showImportStatus("Rollback did not complete: "
                            + (failure.getMessage() == null ? failure.getClass().getSimpleName() : failure.getMessage())
                            + ". The durable rollback journal remains available for safe recovery.");
                    }
                }, "syntax-pms-explicit-update-rollback").start();
            }).show();
    }

    private void discardUpdateReview(
            com.pearemichael.syntax.plugin.PluginInstallReviewCoordinator review,
            String transactionId,
            com.pearemichael.syntax.plugin.PluginPackageStagingStore staging,
            com.pearemichael.syntax.plugin.PluginPackageStagingStore.StagedPackage staged,
            com.pearemichael.syntax.plugin.PluginPackageDescriptor descriptor,
            String publisherId,
            com.pearemichael.syntax.plugin.LocalPluginInstallConsentStore consentStore,
            String message) {
        new Thread(() -> {
            boolean consentAbsent = false;
            try {
                consentStore.revoke(descriptor.pluginId, publisherId,
                    descriptor.version, descriptor.sha256);
                consentAbsent = !consentStore.hasConsent(descriptor.pluginId, publisherId,
                    descriptor.version, descriptor.sha256);
            } catch (IOException | RuntimeException ignored) {
                // The status below must not imply that consent withdrawal succeeded.
            }
            discardReview(review, transactionId, staging, staged, message
                + (consentAbsent
                    ? " Exact package consent was withdrawn and verified."
                    : " WARNING: exact package consent withdrawal could not be verified."));
        }, "syntax-pms-update-consent-withdrawal").start();
    }

    private void installReviewedPackage(
            com.pearemichael.syntax.plugin.PluginPackageStagingStore.StagedPackage staged,
            com.pearemichael.syntax.plugin.PluginPackageStagingStore staging,
            com.pearemichael.syntax.plugin.PluginPackageDescriptor descriptor,
            PluginRecord record,
            com.pearemichael.syntax.plugin.LocalPluginInstallConsentStore consentStore) {
        new Thread(() -> {
            try {
                com.pearemichael.syntax.plugin.PluginPackageInstallCoordinator coordinator =
                    new com.pearemichael.syntax.plugin.PluginPackageInstallCoordinator(
                        new File(getFilesDir(), "syntax_plugin_packages/installed"),
                        new File(getFilesDir(), "syntax_plugin_install_transactions"),
                        new LocalPluginRepository(this));
                com.pearemichael.syntax.plugin.PluginPackageInstallCoordinator.Result result =
                    coordinator.installDisabled(staged, staging, descriptor, record, consentStore,
                        new com.pearemichael.syntax.plugin.LocalPluginPublisherTrustStore(this),
                        com.pearemichael.syntax.plugin.PluginCapabilityCatalog.supportedVersions(),
                        "1.0.0", com.pearemichael.syntax.plugin.PluginCapabilityCatalog.VERSION, true);
                showImportStatus("Plugin package installed into private storage as INSTALLED_DISABLED. "
                    + "Plugin code was not executed; capabilities remain deny-by-default. "
                    + (result.stagedCopyRemoved ? "Temporary staged copy removed." : "Temporary staged copy cleanup remains pending."));
                runOnUiThreadIfAlive(this::refresh);
            } catch (Exception failure) {
                showImportStatus("Secure plugin installation did not complete: "
                    + (failure.getMessage() == null ? failure.getClass().getSimpleName() : failure.getMessage())
                    + ". The package remains disabled; review evidence is preserved for safe retry.");
            }
        }, "syntax-pms-install-disabled").start();
    }

    private void discardReview(
            com.pearemichael.syntax.plugin.PluginInstallReviewCoordinator review,
            String transactionId,
            com.pearemichael.syntax.plugin.PluginPackageStagingStore staging,
            com.pearemichael.syntax.plugin.PluginPackageStagingStore.StagedPackage staged,
            String message) {
        new Thread(() -> {
            try {
                review.cancelReview(transactionId, staged);
            } catch (IOException | RuntimeException rollbackFailure) {
                showImportStatus(message + " Rollback could not be confirmed for transaction "
                    + transactionId + "; staged data has not been deliberately deleted. "
                    + "Do not retry this package until the journal is reviewed. No admission or installation occurred.");
                return;
            }
            try {
                boolean payloadRemoved = review.cleanupRolledBackReview(staged.stagingId, staging);
                String cleanupOutcome = payloadRemoved
                    ? "the staged package payload was removed."
                    : "no staged package payload remains; any matching orphan record was cleaned up.";
                showImportStatus(message + " Transaction " + transactionId
                    + " is durably rolled back; " + cleanupOutcome);
            } catch (IOException | RuntimeException cleanupFailure) {
                showImportStatus(message + " Transaction " + transactionId
                    + " is durably rolled back, but staged cleanup remains pending. "
                    + "Reopen Plugin Management to retry rollback-only startup cleanup. "
                    + "No admission or installation occurred.");
            }
        }).start();
    }

    private void runOnUiThreadIfAlive(Runnable action) {
        runOnUiThread(() -> {
            if (isFinishing() || isDestroyed()) return;
            action.run();
        });
    }

    private void showImportStatus(String message) {
        runOnUiThreadIfAlive(() -> {
            statusMessageActive = true;
            status.setText(message);
        });
    }

    private static String digest(File file) throws IOException {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            try (FileInputStream input = new FileInputStream(file)) {
                byte[] buffer = new byte[8192];
                int read;
                while ((read = input.read(buffer)) != -1) digest.update(buffer, 0, read);
            }
            StringBuilder value = new StringBuilder(64);
            for (byte item : digest.digest()) value.append(String.format(java.util.Locale.ROOT,
                    "%02x", item & 255));
            return value.toString();
        } catch (java.security.NoSuchAlgorithmException impossible) {
            throw new IOException("SHA-256 unavailable", impossible);
        }
    }

    private void showPermissionManager(PluginRecord record) {
        LinearLayout panel = new LinearLayout(this);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setPadding(dp(12), dp(4), dp(12), dp(4));
        try {
            for (String capability : record.declaredCapabilities) {
                com.pearemichael.syntax.plugin.PluginPermissionStore.Decision decision =
                    new com.pearemichael.syntax.plugin.LocalPluginPermissionStore(getFilesDir())
                        .get(record.id, capability);
                String state = decision == null ? "Denied by default"
                    : (decision.granted ? "Allowed by user" : "Denied by user")
                        + " · recorded " + decision.decidedAt;
                Button item = button(capability + "\n" + state);
                item.setGravity(Gravity.CENTER_VERTICAL | Gravity.START);
                item.setOnClickListener(view -> showPermissionChoice(record, capability));
                panel.addView(item, new LinearLayout.LayoutParams(-1, dp(58)));
            }
            new AlertDialog.Builder(this).setTitle("Plugin permissions")
                .setView(panel).setNegativeButton("Close", null).show();
        } catch (IOException error) {
            status.setText("Permission decisions could not be read");
        }
    }

    private void showPermissionChoice(PluginRecord record, String capability) {
        String[] choices = {"Allow capability", "Deny capability", "Revoke decision"};
        new AlertDialog.Builder(this).setTitle(capability)
            .setItems(choices, (dialog, which) -> {
                if (which == 0) {
                    new AlertDialog.Builder(this).setTitle("Grant capability?")
                        .setMessage("Allow " + record.displayName + " to request " + capability
                            + "? This records your explicit decision; it does not execute plugin code.")
                        .setNegativeButton("Cancel", null)
                        .setPositiveButton("Grant", (confirm, choice) ->
                            savePermissionDecision(record, capability, true))
                        .show();
                } else if (which == 1) {
                    savePermissionDecision(record, capability, false);
                } else {
                    try {
                        new com.pearemichael.syntax.plugin.PluginRuntimeLifecycleController(
                            new LocalPluginRepository(this),
                            new com.pearemichael.syntax.plugin.LocalPluginPermissionStore(getFilesDir()),
                            lifecycleRuntimeStopper()).revoke(record.id, capability);
                        showPermissionManager(record);
                    } catch (IOException error) {
                        status.setText("Could not revoke capability decision");
                    }
                }
            }).setNegativeButton("Cancel", null).show();
    }

    private void savePermissionDecision(PluginRecord record, String capability, boolean granted) {
        try {
            new com.pearemichael.syntax.plugin.PluginRuntimeLifecycleController(
                new LocalPluginRepository(this),
                new com.pearemichael.syntax.plugin.LocalPluginPermissionStore(getFilesDir()),
                lifecycleRuntimeStopper()).recordExplicitDecision(record.id, capability, granted);
            showPermissionManager(record);
        } catch (IOException | IllegalArgumentException error) {
            status.setText("Could not save capability decision");
        }
    }

    private void confirmRemoveRecord(PluginRecord record) {
        new AlertDialog.Builder(this).setTitle("Uninstall plugin?")
            .setMessage("SYNTAX will stop the plugin first, verify and remove its exact installed package file if present, clear its saved capability grants, and then remove its PMS record. If package integrity or removal cannot be confirmed, the plugin remains disabled and its record is kept for a safe retry.")
            .setNegativeButton("Cancel", null)
            .setPositiveButton("Uninstall", (confirm, choice) -> removeRecord(record))
            .show();
    }

    private void updateLifecycle(PluginRecord record, boolean enable) {
        try {
            com.pearemichael.syntax.plugin.PluginRuntimeLifecycleController lifecycle =
                new com.pearemichael.syntax.plugin.PluginRuntimeLifecycleController(
                    new LocalPluginRepository(this),
                    new com.pearemichael.syntax.plugin.LocalPluginPermissionStore(getFilesDir()),
                    lifecycleRuntimeStopper());
            boolean changed = enable ? lifecycle.enable(record.id) : lifecycle.disable(record.id);
            status.setText(changed ? "Plugin state saved" : "Plugin state was not changed");
            refresh();
        } catch (IOException error) {
            status.setText("Could not save plugin state");
        }
    }

    private void removeRecord(PluginRecord record) {
        try {
            boolean removed = new com.pearemichael.syntax.plugin.PluginPackageUninstallCoordinator(
                new File(getFilesDir(), "syntax_plugin_packages/installed"),
                new LocalPluginRepository(this),
                new com.pearemichael.syntax.plugin.LocalPluginPermissionStore(getFilesDir()),
                lifecycleRuntimeStopper()).uninstall(record.id);
            status.setText(removed ? "Plugin uninstalled; package bytes and PMS metadata removed"
                : "Plugin uninstall was not completed; review the disabled record and retry");
            refresh();
        } catch (IOException error) {
            status.setText("Uninstall stopped safely: " + error.getMessage());
            refresh();
        }
    }

    @Override protected void onStop() {
        closeRuntimeHost();
        super.onStop();
    }

    @Override protected void onDestroy() {
        closeRuntimeHost();
        super.onDestroy();
    }

    private void closeRuntimeHost() {
        if (runtimeRoot != null) {
            runtimeRoot.close();
            runtimeRoot = null;
        }
        runApproval = null;
    }

    private TextView text(String value, float size, int color) {
        TextView view = new TextView(this);
        view.setText(value);
        view.setTextSize(size);
        view.setTextColor(color);
        return view;
    }

    private Button button(String value) {
        Button button = new Button(this);
        button.setText(value);
        button.setTextColor(GREEN);
        button.setAllCaps(false);
        button.setTextSize(14);
        button.setBackgroundTintList(android.content.res.ColorStateList.valueOf(
            Color.rgb(8, 14, 9)));
        button.setPadding(dp(12), dp(4), dp(12), dp(4));
        return button;
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}
