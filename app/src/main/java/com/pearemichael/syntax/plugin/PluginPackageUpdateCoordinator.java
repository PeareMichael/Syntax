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

    /**
     * Reconciles only interrupted update transactions. Completed updates remain available for an
     * explicit owner-requested rollback; startup never silently reverses a completed update.
     * A recovery failure leaves the durable journal pending and fails closed.
     */
    public int recoverInterruptedUpdates(PluginPublisherTrustStore trustStore,
            PluginPermissionStore permissionStore, Map<String, Integer> supportedCapabilities,
            String hostApiVersion) throws IOException {
        return recoverInterruptedUpdates(trustStore, permissionStore, supportedCapabilities,
                hostApiVersion, null, null);
    }

    public int recoverInterruptedUpdates(PluginPublisherTrustStore trustStore,
            PluginPermissionStore permissionStore, Map<String, Integer> supportedCapabilities,
            String hostApiVersion, PluginPackageStagingStore stagingStore,
            LocalPluginInstallConsentStore consentStore) throws IOException {
        if (trustStore == null || permissionStore == null || supportedCapabilities == null)
            throw new IllegalArgumentException("Complete update recovery evidence is required");
        synchronized (PluginPermissionGate.LOCK) {
            PluginPackageUpdateJournal journal = new PluginPackageUpdateJournal(transactionDirectory);
            int recovered = 0;
            for (PluginPackageUpdateJournal.Transaction tx : journal.list()) {
                if (tx.state == PluginPackageUpdateJournal.State.COMPLETED) {
                    if (stagingStore != null) cleanupCompletedUpdateStaging(tx, stagingStore);
                    continue;
                }
                if (tx.state == PluginPackageUpdateJournal.State.ROLLED_BACK) {
                    cleanupRolledBackCandidate(tx, consentStore, stagingStore);
                    cancelPendingReviewIfNeeded(tx.reviewTransactionId, stagingStore, consentStore);
                    continue;
                }
                rollbackTransaction(tx, trustStore, permissionStore, supportedCapabilities,
                        hostApiVersion, false, consentStore, stagingStore);
                cancelPendingReviewIfNeeded(tx.reviewTransactionId, stagingStore, consentStore);
                recovered++;
            }
            return recovered;
        }
    }

    /**
     * Reclaims only the exact staging copy left behind after a durable completed update.
     * The candidate must still be the current, digest-verified installed version and the
     * completed review journal must match the update transaction before staging is removed.
     */
    private void cleanupCompletedUpdateStaging(PluginPackageUpdateJournal.Transaction update,
            PluginPackageStagingStore stagingStore) throws IOException {
        PluginInstallTransactionJournal.Transaction review =
                new PluginInstallTransactionJournal(transactionDirectory).get(update.reviewTransactionId);
        PluginInstallTransactionJournal.Binding binding = review.binding;
        if (!stagingStore.hasStagingArtifacts(binding.stagingId)) return;
        if (!packages.verifyInstalled(update.candidateRecord, update.candidatePackage)) {
            throw new IOException("Completed update staging cannot be reclaimed without its verified installed package");
        }
        if (review.state != PluginInstallTransactionJournal.State.INSTALLED_DISABLED
                || !binding.pluginId.equals(update.candidateRecord.id)
                || !binding.version.equals(update.candidateRecord.version)
                || !binding.sha256.equals(update.candidatePackage.sha256)
                || binding.sizeBytes != update.candidatePackage.sizeBytes) return;
        PluginPackageStagingStore.StagedPackage staged;
        staged = stagingStore.recover(binding.stagingId);
        if (!staged.sha256.equals(binding.sha256) || staged.sizeBytes != binding.sizeBytes
                || !staged.isIntact()) return;
        stagingStore.delete(staged);
    }

    private void cancelPendingReviewIfNeeded(String reviewId,
            PluginPackageStagingStore stagingStore,
            LocalPluginInstallConsentStore consentStore) throws IOException {
        PluginInstallTransactionJournal.Transaction review =
                new PluginInstallTransactionJournal(transactionDirectory).get(reviewId);
        boolean pending = review.state == PluginInstallTransactionJournal.State.STAGED
                || review.state == PluginInstallTransactionJournal.State.PREFLIGHTED
                || review.state == PluginInstallTransactionJournal.State.CONSENTED
                || review.state == PluginInstallTransactionJournal.State.ADMISSION_REVIEW_PENDING;
        if (!pending) return;
        if (stagingStore == null || consentStore == null)
            throw new IOException("Interrupted update review cleanup requires its staging and consent stores");
        reviews.cancelReviewByTransactionId(reviewId, stagingStore, consentStore);
    }

    /** Rollback overload that also withdraws the superseded candidate's exact package consent. */
    public void rollbackCompletedUpdate(String updateId, boolean explicitHostConfirmation,
            PluginPublisherTrustStore trustStore, PluginPermissionStore permissionStore,
            LocalPluginInstallConsentStore consentStore,
            Map<String, Integer> supportedCapabilities, String hostApiVersion) throws IOException {
        if (!explicitHostConfirmation)
            throw new IOException("A separate explicit host rollback confirmation is required");
        if (trustStore == null || permissionStore == null || consentStore == null
                || supportedCapabilities == null)
            throw new IllegalArgumentException("Complete rollback evidence and consent storage are required");
        synchronized (PluginPermissionGate.LOCK) {
            PluginPackageUpdateJournal journal = new PluginPackageUpdateJournal(transactionDirectory);
            PluginPackageUpdateJournal.Transaction tx = journal.get(updateId);
            if (tx.state != PluginPackageUpdateJournal.State.COMPLETED)
                throw new IOException("Only a completed update can be explicitly rolled back");
            PluginRecord current = repository.get(tx.candidateRecord.id);
            if (!tx.candidateRecord.equals(current))
                throw new IOException("Installed metadata changed since this update; rollback refused");
            rollbackTransaction(tx, trustStore, permissionStore, supportedCapabilities,
                    hostApiVersion, true, consentStore, null);
        }
    }

    private void rollbackTransaction(PluginPackageUpdateJournal.Transaction original,
            PluginPublisherTrustStore trustStore, PluginPermissionStore permissionStore,
            Map<String, Integer> supportedCapabilities, String hostApiVersion,
            boolean explicitRollback, LocalPluginInstallConsentStore consentStore,
            PluginPackageStagingStore stagingStore) throws IOException {
        PluginPackageUpdateJournal journal = new PluginPackageUpdateJournal(transactionDirectory);
        PluginPackageUpdateJournal.Transaction tx = original;
        PluginPackageUpdateJournal.State originalState = tx.state;
        if (tx.state == PluginPackageUpdateJournal.State.ROLLED_BACK) {
            cleanupRolledBackCandidate(tx, consentStore, stagingStore);
            return;
        }
        if (tx.state == PluginPackageUpdateJournal.State.COMPLETED && !explicitRollback)
            throw new IOException("Completed update requires explicit owner rollback confirmation");

        PluginRecord current = repository.get(tx.previousRecord.id);
        boolean previousSnapshotMatches = sameRecordExceptInvalidatedCapabilities(
                tx.previousRecord, current);
        if (originalState == PluginPackageUpdateJournal.State.COMPLETED
                && !tx.candidateRecord.equals(current)) {
            throw new IOException("Installed plugin metadata changed since update completion");
        }
        if (current == null || (!current.equals(tx.previousRecord)
                && !previousSnapshotMatches && !current.equals(tx.candidateRecord))) {
            throw new IOException("Installed plugin metadata conflicts with the update rollback journal");
        }
        if (tx.state != PluginPackageUpdateJournal.State.ROLLBACK_PENDING) {
            tx = journal.advance(tx.id, tx.state, PluginPackageUpdateJournal.State.ROLLBACK_PENDING);
        }

        // Re-verify the exact retained old bytes and their current publisher trust before restoring
        // metadata. A revoked/untrusted publisher or missing package blocks rollback without
        // replacing current metadata. Capability grants are never restored from historical state.
        if (!packages.verifyInstalled(tx.previousRecord, tx.previousPackage))
            throw new IOException("Previous package failed digest verification during rollback");
        java.io.File previousFile = packages.installedFile(tx.previousRecord, tx.previousPackage);
        PluginPackagePreflightService.Result previousReview = preflight.inspectInstalledPackage(
                previousFile, tx.previousPackage, tx.previousRecord, supportedCapabilities,
                hostApiVersion, trustStore);
        if (!previousReview.structurallyValid || previousReview.publisherId == null)
            throw new IOException("Previous package signature or current publisher trust failed rollback review");

        PluginInstallTransactionJournal reviewJournal =
                new PluginInstallTransactionJournal(transactionDirectory);
        PluginInstallTransactionJournal.Transaction review = reviewJournal.get(tx.reviewTransactionId);
        if (!review.binding.publisherId.equals(previousReview.publisherId)
                || !review.binding.pluginId.equals(tx.candidateRecord.id)
                || !review.binding.version.equals(tx.candidatePackage.version)
                || !review.binding.sha256.equals(tx.candidatePackage.sha256)) {
            throw new IOException("Update publisher or candidate digest does not match its admission review");
        }

        // PREPARED is persisted before package storage or permission mutation. Preserve the
        // previous version's still-valid grants if recovery proves the candidate never became
        // current. Later phases may have crossed the grant-removal boundary before a crash.
        if (originalState != PluginPackageUpdateJournal.State.PREPARED
                || tx.candidateRecord.equals(current)) {
            permissionStore.removeAll(tx.previousRecord.id);
        }
        PluginRecord restoredBase = previousSnapshotMatches
                ? new PluginRecord(tx.previousRecord.id, tx.previousRecord.packageName,
                    tx.previousRecord.displayName, tx.previousRecord.version,
                    tx.previousRecord.description, tx.previousRecord.compatibility,
                    tx.previousRecord.declaredCapabilities, current.invalidatedCapabilities,
                    PluginRecord.State.INSTALLED_DISABLED)
                : tx.previousRecord.withState(PluginRecord.State.INSTALLED_DISABLED);
        PluginRecord restored = restoredBase.withState(PluginRecord.State.INSTALLED_DISABLED);
        repository.put(restored);
        PluginRecord readBack = repository.get(restored.id);
        if (!restored.equals(readBack))
            throw new IOException("Previous disabled metadata could not be verified after rollback");
        cleanupRolledBackCandidate(tx, consentStore, stagingStore);
        journal.advance(tx.id, PluginPackageUpdateJournal.State.ROLLBACK_PENDING,
                PluginPackageUpdateJournal.State.ROLLED_BACK);
    }

    private void cleanupRolledBackCandidate(PluginPackageUpdateJournal.Transaction tx,
            LocalPluginInstallConsentStore consentStore,
            PluginPackageStagingStore stagingStore) throws IOException {
        if (consentStore == null) {
            throw new IOException("Rollback cleanup requires the host install-consent store");
        }
        PluginRecord current = repository.get(tx.previousRecord.id);
        if (!tx.previousRecord.equals(current)
                && !sameRecordExceptInvalidatedCapabilities(tx.previousRecord, current))
            throw new IOException("Refusing candidate cleanup while previous metadata is not authoritative");
        packages.removeInstalledIfPresentVerified(tx.candidateRecord, tx.candidatePackage);
        PluginInstallTransactionJournal.Transaction review =
                new PluginInstallTransactionJournal(transactionDirectory).get(tx.reviewTransactionId);
        PluginInstallTransactionJournal.Binding binding = review.binding;
        if (!binding.pluginId.equals(tx.candidateRecord.id)
                || !binding.version.equals(tx.candidatePackage.version)
                || !binding.sha256.equals(tx.candidatePackage.sha256)
                || binding.sizeBytes != tx.candidatePackage.sizeBytes) {
            throw new IOException("Rollback staging review does not match the superseded candidate");
        }
        consentStore.revoke(tx.candidateRecord.id, binding.publisherId,
                tx.candidatePackage.version, tx.candidatePackage.sha256);
        if (consentStore.hasConsent(tx.candidateRecord.id, binding.publisherId,
                tx.candidatePackage.version, tx.candidatePackage.sha256)) {
            throw new IOException("Superseded update package consent could not be withdrawn");
        }
        if (stagingStore != null && stagingStore.hasStagingArtifacts(binding.stagingId)) {
            PluginPackageStagingStore.StagedPackage staged = stagingStore.recover(binding.stagingId);
            if (!staged.sha256.equals(binding.sha256) || staged.sizeBytes != binding.sizeBytes
                    || !staged.isIntact()) {
                throw new IOException("Interrupted update staging does not match its durable review binding");
            }
            stagingStore.delete(staged);
        }
    }

    private static boolean sameRecordExceptInvalidatedCapabilities(
            PluginRecord expected, PluginRecord actual) {
        return expected != null && actual != null
                && expected.id.equals(actual.id)
                && expected.packageName.equals(actual.packageName)
                && expected.displayName.equals(actual.displayName)
                && expected.version.equals(actual.version)
                && expected.description.equals(actual.description)
                && expected.compatibility.equals(actual.compatibility)
                && expected.declaredCapabilities.equals(actual.declaredCapabilities)
                && expected.state == actual.state;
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
