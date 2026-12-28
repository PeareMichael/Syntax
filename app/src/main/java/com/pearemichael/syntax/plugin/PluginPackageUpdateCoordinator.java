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
    private final PluginPackagePreflightService preflight = new PluginPackagePreflightService();

    public PluginPackageUpdateCoordinator(java.io.File privateInstalledDirectory,
            java.io.File privateTransactionDirectory, PluginRepository repository) {
        if (privateInstalledDirectory == null || privateTransactionDirectory == null
                || repository == null) {
            throw new IllegalArgumentException("private stores and repository are required");
        }
        this.repository = repository;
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
    public synchronized Result updateDisabled(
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
        java.io.File previousFile = new java.io.File(
                packagesDirectoryPath(previousDescriptor, previousRecord), packageFileName(previousDescriptor, previousRecord));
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

        packages.installDisabled(staged, candidateDescriptor, candidateRecord);

        // Remove all old grants before changing the authoritative version. If this fails, the
        // previous record and package remain authoritative; the candidate copy is discarded.
        try {
            permissionStore.removeAll(previousRecord.id);
        } catch (IOException | RuntimeException failure) {
            try {
                packages.removeInstalled(candidateRecord, candidateDescriptor);
            } catch (IOException cleanupFailure) {
                failure.addSuppressed(cleanupFailure);
            }
            throw failure;
        }

        PluginRecord updated = candidateRecord.withState(PluginRecord.State.INSTALLED_DISABLED);
        try {
            repository.put(updated);
        } catch (IOException | RuntimeException failure) {
            try {
                packages.removeInstalled(candidateRecord, candidateDescriptor);
            } catch (IOException cleanupFailure) {
                failure.addSuppressed(cleanupFailure);
            }
            throw failure;
        }

        // From this point the new metadata and package are authoritative. If journal completion
        // fails, leave both package versions intact; startup recovery can reconcile the pending
        // admission-review transaction without destroying the previous rollback package.
        PluginInstallTransactionJournal.Transaction completed =
                reviews.markInstalledDisabled(transaction.id, staged);
        if (completed.state != PluginInstallTransactionJournal.State.INSTALLED_DISABLED) {
            throw new IOException("Update transaction did not reach durable completion");
        }
        boolean stagedRemoved = stagingStore.delete(staged);
        return new Result(updated, packages.verifyInstalled(previousRecord, previousDescriptor),
                stagedRemoved);
    }

    private java.io.File packagesDirectoryPath(PluginPackageDescriptor descriptor, PluginRecord record)
            throws IOException {
        // Resolve through the store's canonical private directory without exposing a writable path.
        java.lang.reflect.Field field;
        try {
            field = PluginPackageInstallStore.class.getDeclaredField("directory");
            field.setAccessible(true);
            return (java.io.File) field.get(packages);
        } catch (ReflectiveOperationException failure) {
            throw new IOException("Installed package directory is unavailable", failure);
        }
    }

    private static String packageFileName(PluginPackageDescriptor descriptor, PluginRecord record) {
        return record.id + "-" + record.version + "-" + descriptor.sha256 + ".zip";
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
