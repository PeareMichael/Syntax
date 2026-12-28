package com.pearemichael.syntax.plugin;

import java.io.IOException;
import java.math.BigInteger;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Dedicated, approval-gated replacement path for an already installed plugin.
 *
 * The existing install coordinator remains an initial-install/recovery path. Updates are
 * accepted only while the installed record is disabled, retain the previous immutable package,
 * re-check the old and candidate publisher trust, and clear all prior capability decisions
 * before switching metadata. This class never enables or executes plugin code.
 */
public final class PluginPackageUpdateCoordinator {
    public static final class Result {
        public final PluginRecord record;
        public final boolean previousPackageRetained;
        public final boolean stagedCopyRemoved;

        private Result(PluginRecord record, boolean previousPackageRetained,
                boolean stagedCopyRemoved) {
            this.record = record;
            this.previousPackageRetained = previousPackageRetained;
            this.stagedCopyRemoved = stagedCopyRemoved;
        }
    }

    private static final Pattern SEMVER = Pattern.compile(
            "^(0|[1-9][0-9]*)\\.(0|[1-9][0-9]*)\\.(0|[1-9][0-9]*)$");

    private final PluginRepository repository;
    private final PluginPackageInstallStore packages;
    private final PluginInstallReviewCoordinator reviews;
    private final java.io.File transactionDirectory;
    private final PluginPackagePreflightService preflight = new PluginPackagePreflightService();

    public PluginPackageUpdateCoordinator(java.io.File privateInstalledDirectory,
            java.io.File privateTransactionDirectory, PluginRepository repository) {
        if (privateInstalledDirectory == null || privateTransactionDirectory == null
                || repository == null) {
            throw new IllegalArgumentException("private stores and repository are required");
        }
        this.repository = repository;
        this.transactionDirectory = privateTransactionDirectory;
        packages = new PluginPackageInstallStore(privateInstalledDirectory);
        reviews = new PluginInstallReviewCoordinator(privateTransactionDirectory);
    }

    /**
     * Call only from a separate, explicit "Update disabled" confirmation.
     *
     * The old record must still be the current INSTALLED_DISABLED record. Enabled plugins are
     * deliberately rejected; the user must disable them through the lifecycle controller first.
     * The old package remains in immutable storage as rollback material. All old capability
     * decisions are removed before the metadata version changes, so no prior grant is inherited
     * by the new package, including grants for capability IDs shared across versions.
     */
    public Result updateDisabled(
            PluginPackageStagingStore.StagedPackage staged,
            PluginPackageStagingStore stagingStore,
            PluginPackageDescriptor candidateDescriptor,
            PluginRecord previousRecord,
            PluginRecord candidateRecord,
            LocalPluginInstallConsentStore consentStore,
            PluginPublisherTrustStore trustStore,
            PluginPermissionStore permissionStore,
            Map<String, Integer> supportedCapabilities,
            String hostApiVersion,
            String catalogueVersion,
            boolean explicitHostConfirmation) throws IOException {
        synchronized (PluginPermissionGate.LOCK) {
        if (!explicitHostConfirmation) {
            throw new IOException("A separate explicit host update confirmation is required");
        }
        if (staged == null || stagingStore == null || candidateDescriptor == null
                || previousRecord == null || candidateRecord == null || consentStore == null
                || trustStore == null || permissionStore == null || supportedCapabilities == null) {
            throw new IllegalArgumentException("Complete update evidence is required");
        }
        if (previousRecord.state != PluginRecord.State.INSTALLED_DISABLED) {
            throw new IOException("Plugin must be disabled before it can be updated");
        }
        if (candidateRecord.state != PluginRecord.State.INSTALLED_DISABLED
                || !previousRecord.id.equals(candidateRecord.id)
                || !previousRecord.packageName.equals(candidateRecord.packageName)
                || !candidateRecord.id.equals(candidateDescriptor.pluginId)
                || !candidateRecord.packageName.equals(candidateDescriptor.packageName)
                || !candidateRecord.version.equals(candidateDescriptor.version)
                || !isStrictlyNewer(candidateRecord.version, previousRecord.version)) {
            throw new IOException("Update candidate identity or version is invalid");
        }
        if (!staged.isIntact() || !staged.sha256.equals(candidateDescriptor.sha256)
                || staged.sizeBytes != candidateDescriptor.sizeBytes) {
            throw new IOException("Staged update does not match its verified descriptor");
        }

        PluginRecord current = repository.get(previousRecord.id);
        if (current == null || !current.equals(previousRecord)) {
            throw new IOException("Installed plugin metadata changed after update review");
        }

        PluginPackageDescriptor previousDescriptor = packages.findInstalledDescriptor(previousRecord);
        if (!packages.verifyInstalled(previousRecord, previousDescriptor)) {
            throw new IOException("Previous installed package failed integrity verification");
        }
        java.io.File previousFile = packages.installedFile(previousRecord, previousDescriptor);
        // Re-read the old package's manifest, publisher statement, signature and current trust.
        PluginPackagePreflightService.Result previousReview = preflight.inspectInstalledPackage(
                previousFile, previousDescriptor, previousRecord, supportedCapabilities,
                hostApiVersion, trustStore);
        if (!previousReview.structurallyValid || previousReview.publisherId == null) {
            throw new IOException("Existing installed publisher trust could not be revalidated");
        }

        PluginInstallTransactionJournal.Transaction transaction =
                reviews.recoverReview(staged.stagingId, stagingStore);
        if (transaction.state != PluginInstallTransactionJournal.State.ADMISSION_REVIEW_PENDING) {
            throw new IOException("Update transaction is not awaiting the final host decision");
        }
        PluginHostAdmissionReviewService.Result candidateReview =
                new PluginHostAdmissionReviewService().review(transaction, staged, candidateRecord,
                        consentStore, trustStore, supportedCapabilities, hostApiVersion, catalogueVersion);
        if (!candidateReview.eligibleForExplicitHostDecision) {
            throw new IOException("Update admission review failed: " + candidateReview.reason);
        }
        if (!transaction.binding.publisherId.equals(previousReview.publisherId)) {
            throw new IOException("Update publisher does not match the currently installed publisher");
        }

        // Persist both immutable package identities and both metadata snapshots before the
        // first mutation. Startup recovery can now distinguish an interrupted update from an
        // ordinary install review and never has to infer rollback targets from filenames.
        PluginPackageUpdateJournal updateJournal = new PluginPackageUpdateJournal(transactionDirectory);
        PluginPackageUpdateJournal.Transaction update = updateJournal.begin(previousRecord,
                previousDescriptor, candidateRecord, candidateDescriptor, transaction.id);

        packages.installDisabled(staged, candidateDescriptor, candidateRecord);
        update = updateJournal.advance(update.id, PluginPackageUpdateJournal.State.PREPARED,
                PluginPackageUpdateJournal.State.CANDIDATE_STORED);

        // Capability decisions are intentionally not journalled/restored. Any interruption
        // after this point leaves capabilities denied until the owner grants them again.
        permissionStore.removeAll(previousRecord.id);
        update = updateJournal.advance(update.id, PluginPackageUpdateJournal.State.CANDIDATE_STORED,
                PluginPackageUpdateJournal.State.PERMISSIONS_CLEARED);

        PluginRecord updated = candidateRecord.withState(PluginRecord.State.INSTALLED_DISABLED);
        repository.put(updated);
        update = updateJournal.advance(update.id, PluginPackageUpdateJournal.State.PERMISSIONS_CLEARED,
                PluginPackageUpdateJournal.State.METADATA_SWITCHED);

        PluginInstallTransactionJournal.Transaction completed =
                reviews.markInstalledDisabled(transaction.id, staged);
        if (completed.state != PluginInstallTransactionJournal.State.INSTALLED_DISABLED) {
            throw new IOException("Update review transaction did not reach durable completion");
        }
        updateJournal.advance(update.id, PluginPackageUpdateJournal.State.METADATA_SWITCHED,
                PluginPackageUpdateJournal.State.COMPLETED);
        boolean stagedRemoved = stagingStore.delete(staged);
        return new Result(updated, packages.verifyInstalled(previousRecord, previousDescriptor),
                stagedRemoved);
        }
    }

    private static boolean isStrictlyNewer(String candidate, String installed) {
        Matcher newer = SEMVER.matcher(candidate == null ? "" : candidate);
        Matcher older = SEMVER.matcher(installed == null ? "" : installed);
        if (!newer.matches() || !older.matches()) return false;
        for (int i = 1; i <= 3; i++) {
            int compared = new BigInteger(newer.group(i)).compareTo(new BigInteger(older.group(i)));
            if (compared != 0) return compared > 0;
        }
        return false;
    }
}
