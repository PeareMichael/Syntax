package com.pearemichael.syntax.plugin;

import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.Map;

/**
 * Explicit, disabled-only rollback for a previously committed plugin update.
 * The prior package must pass digest, manifest, signature and current-trust checks again.
 * Rollback never restores capability grants and never executes plugin code.
 */
public final class PluginPackageRollbackCoordinator {
    public static final class Result {
        public final PluginRecord restoredRecord;
        public final boolean candidatePackageRemoved;
        private Result(PluginRecord record, boolean removed) {
            restoredRecord = record;
            candidatePackageRemoved = removed;
        }
    }

    private final PluginRepository repository;
    private final PluginPermissionStore permissions;
    private final PluginPublisherTrustStore trustStore;
    private final Map<String, Integer> supportedCapabilities;
    private final String hostApiVersion;
    private final PluginPackageInstallStore packages;
    private final PluginPackageUpdateJournal journal;
    private final PluginPackagePreflightService preflight = new PluginPackagePreflightService();
    private final PluginInstallTransactionJournal reviewJournal;
    private final PluginInstallReviewCoordinator reviewCoordinator;
    private final PluginPackageStagingStore stagingStore;
    private final LocalPluginInstallConsentStore consentStore;

    public PluginPackageRollbackCoordinator(File privateInstalledDirectory,
            File privateTransactionDirectory, PluginRepository repository,
            PluginPermissionStore permissions, PluginPublisherTrustStore trustStore,
            Map<String, Integer> supportedCapabilities, String hostApiVersion,
            PluginPackageStagingStore stagingStore, LocalPluginInstallConsentStore consentStore) {
        if (privateInstalledDirectory == null || privateTransactionDirectory == null
                || repository == null || permissions == null || trustStore == null
                || supportedCapabilities == null || hostApiVersion == null
                || stagingStore == null || consentStore == null) {
            throw new IllegalArgumentException("Complete rollback stores and host policy are required");
        }
        this.repository = repository;
        this.permissions = permissions;
        this.trustStore = trustStore;
        this.supportedCapabilities = supportedCapabilities;
        this.hostApiVersion = hostApiVersion;
        this.stagingStore = stagingStore;
        this.consentStore = consentStore;
        packages = new PluginPackageInstallStore(privateInstalledDirectory);
        journal = new PluginPackageUpdateJournal(privateTransactionDirectory);
        reviewJournal = new PluginInstallTransactionJournal(privateTransactionDirectory);
        reviewCoordinator = new PluginInstallReviewCoordinator(privateTransactionDirectory);
    }

    /** Called only after a separate explicit owner confirmation. */
    public Result rollback(String updateId, boolean explicitHostConfirmation) throws IOException {
        synchronized (PluginPermissionGate.LOCK) {
            if (!explicitHostConfirmation)
                throw new IOException("A separate explicit host rollback confirmation is required");
            PluginPackageUpdateJournal.Transaction tx = journal.get(updateId);
            if (tx.state != PluginPackageUpdateJournal.State.COMPLETED
                    && tx.state != PluginPackageUpdateJournal.State.ROLLBACK_PENDING) {
                throw new IOException("Only a completed update can be explicitly rolled back");
            }
            PluginRecord current = repository.get(tx.candidateRecord.id);
            if (current == null || !current.equals(tx.candidateRecord))
                throw new IOException("Installed metadata changed since this update; rollback refused");

            verifyPublisherAndPackages(tx, true);
            if (tx.state != PluginPackageUpdateJournal.State.ROLLBACK_PENDING)
                tx = journal.advance(tx.id, PluginPackageUpdateJournal.State.COMPLETED,
                        PluginPackageUpdateJournal.State.ROLLBACK_PENDING);

            // Grants are never restored. Clear them before changing the active metadata.
            permissions.removeAll(tx.previousRecord.id);
            PluginRecord restored = tx.previousRecord.withState(PluginRecord.State.INSTALLED_DISABLED);
            repository.put(restored);
            PluginRecord readBack = repository.get(restored.id);
            if (!restored.equals(readBack))
                throw new IOException("Previous disabled metadata could not be verified after rollback");

            journal.advance(tx.id, PluginPackageUpdateJournal.State.ROLLBACK_PENDING,
                    PluginPackageUpdateJournal.State.ROLLED_BACK);
            boolean removed = packages.removeInstalled(tx.candidateRecord, tx.candidatePackage);
            return new Result(restored, removed);
        }
    }

    /**
     * Startup reconciliation is rollback-only for interrupted transactions. A transaction
     * already marked COMPLETED is left untouched; an incomplete switch is restored to the
     * last verified disabled package. Ambiguous metadata or invalid trust fails closed.
     */
    public int recoverInterruptedUpdates() throws IOException {
        synchronized (PluginPermissionGate.LOCK) {
            int recovered = 0;
            List<PluginPackageUpdateJournal.Transaction> transactions = journal.list();
            for (PluginPackageUpdateJournal.Transaction tx : transactions) {
                if (tx.state == PluginPackageUpdateJournal.State.COMPLETED) continue;
                if (tx.state == PluginPackageUpdateJournal.State.ROLLED_BACK) {
                    cleanupCandidateIfSafe(tx);
                    continue;
                }
                PluginRecord current = repository.get(tx.previousRecord.id);
                boolean oldIsCurrent = tx.previousRecord.equals(current);
                boolean candidateIsCurrent = tx.candidateRecord.equals(current);
                if (!oldIsCurrent && !candidateIsCurrent)
                    throw new IOException("Interrupted update has ambiguous installed metadata; recovery stopped");

                verifyPreviousPackage(tx);
                if (candidateIsCurrent) verifyCandidatePackage(tx);
                if (tx.state != PluginPackageUpdateJournal.State.ROLLBACK_PENDING)
                    tx = journal.advance(tx.id, tx.state, PluginPackageUpdateJournal.State.ROLLBACK_PENDING);

                permissions.removeAll(tx.previousRecord.id);
                PluginRecord restored = tx.previousRecord.withState(PluginRecord.State.INSTALLED_DISABLED);
                if (!oldIsCurrent) repository.put(restored);
                PluginRecord readBack = repository.get(restored.id);
                if (!restored.equals(readBack))
                    throw new IOException("Interrupted update could not restore verified previous metadata");

                journal.advance(tx.id, PluginPackageUpdateJournal.State.ROLLBACK_PENDING,
                        PluginPackageUpdateJournal.State.ROLLED_BACK);
                cleanupCandidateIfSafe(tx);
                cancelPendingReviewIfNeeded(tx.reviewTransactionId);
                recovered++;
            }
            return recovered;
        }
    }

    private void verifyPublisherAndPackages(PluginPackageUpdateJournal.Transaction tx,
            boolean requireCandidate) throws IOException {
        PluginInstallTransactionJournal.Transaction review = reviewJournal.get(tx.reviewTransactionId);
        String expectedPublisher = review.binding.publisherId;
        String oldPublisher = verifyPreviousPackage(tx);
        if (!expectedPublisher.equals(oldPublisher))
            throw new IOException("Previous package publisher no longer matches the reviewed publisher");
        if (requireCandidate) {
            String newPublisher = verifyCandidatePackage(tx);
            if (!expectedPublisher.equals(newPublisher))
                throw new IOException("Candidate package publisher no longer matches the reviewed publisher");
        }
    }

    private String verifyPreviousPackage(PluginPackageUpdateJournal.Transaction tx) throws IOException {
        if (!packages.verifyInstalled(tx.previousRecord, tx.previousPackage))
            throw new IOException("Previous package digest verification failed");
        PluginPackagePreflightService.Result result = preflight.inspectInstalledPackage(
                packages.installedFile(tx.previousRecord, tx.previousPackage), tx.previousPackage,
                tx.previousRecord, supportedCapabilities, hostApiVersion, trustStore);
        if (!result.structurallyValid || result.publisherId == null)
            throw new IOException("Previous package signature or current publisher trust failed");
        return result.publisherId;
    }

    private String verifyCandidatePackage(PluginPackageUpdateJournal.Transaction tx) throws IOException {
        if (!packages.verifyInstalled(tx.candidateRecord, tx.candidatePackage))
            throw new IOException("Current candidate package digest verification failed");
        PluginPackagePreflightService.Result result = preflight.inspectInstalledPackage(
                packages.installedFile(tx.candidateRecord, tx.candidatePackage), tx.candidatePackage,
                tx.candidateRecord, supportedCapabilities, hostApiVersion, trustStore);
        if (!result.structurallyValid || result.publisherId == null)
            throw new IOException("Current candidate package signature or publisher trust failed");
        return result.publisherId;
    }

    private void cleanupCandidateIfSafe(PluginPackageUpdateJournal.Transaction tx) throws IOException {
        PluginRecord current = repository.get(tx.previousRecord.id);
        if (!tx.previousRecord.equals(current))
            throw new IOException("Refusing candidate cleanup while previous metadata is not authoritative");
        if (packages.verifyInstalled(tx.candidateRecord, tx.candidatePackage))
            packages.removeInstalled(tx.candidateRecord, tx.candidatePackage);
    }

    private void cancelPendingReviewIfNeeded(String reviewId) throws IOException {
        PluginInstallTransactionJournal.Transaction review = reviewJournal.get(reviewId);
        if (review.state == PluginInstallTransactionJournal.State.STAGED
                || review.state == PluginInstallTransactionJournal.State.PREFLIGHTED
                || review.state == PluginInstallTransactionJournal.State.CONSENTED
                || review.state == PluginInstallTransactionJournal.State.ADMISSION_REVIEW_PENDING) {
            reviewCoordinator.cancelReviewByTransactionId(reviewId, stagingStore, consentStore);
        }
    }
}
