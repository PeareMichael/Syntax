package com.pearemichael.syntax.plugin;

import java.io.File;
import java.io.IOException;
import java.util.Map;

/**
 * Final host decision for a plugin package. Installation copies verified bytes into private
 * storage and persists INSTALLED_DISABLED metadata; it never executes plugin code or grants
 * capabilities.
 */
public final class PluginPackageInstallCoordinator {
    public static final class Result {
        public final PluginRecord record;
        public final boolean stagedCopyRemoved;
        private Result(PluginRecord record, boolean removed) {
            this.record = record;
            stagedCopyRemoved = removed;
        }
    }

    private final PluginRepository repository;
    private final PluginPackageInstallStore packages;
    private final PluginInstallReviewCoordinator reviews;
    private final File transactionDirectory;

    public PluginPackageInstallCoordinator(File privateInstalledDirectory,
            File privateTransactionDirectory, PluginRepository repository) {
        if (privateInstalledDirectory == null || privateTransactionDirectory == null || repository == null)
            throw new IllegalArgumentException("private stores and repository are required");
        this.repository = repository;
        this.transactionDirectory = privateTransactionDirectory;
        packages = new PluginPackageInstallStore(privateInstalledDirectory);
        reviews = new PluginInstallReviewCoordinator(privateTransactionDirectory);
    }

    /**
     * Repairs the narrow process-death window between the installed package/metadata write
     * and journal completion. It only reconciles exact digest-bound INSTALLED_DISABLED records.
     */
    public int reconcileCompletedInstallations(PluginPackageStagingStore stagingStore) throws IOException {
        if (stagingStore == null) throw new IllegalArgumentException("staging store required");
        int recovered = 0;
        PluginInstallTransactionJournal journal = new PluginInstallTransactionJournal(transactionDirectory);
        for (PluginInstallTransactionJournal.Transaction transaction : journal.listTransactions()) {
            PluginInstallTransactionJournal.Binding binding = transaction.binding;
            PluginRecord record = repository.get(binding.pluginId);
            if (record == null || !record.id.equals(binding.pluginId)
                    || !record.version.equals(binding.version)) continue;
            PluginPackageDescriptor descriptor;
            try {
                descriptor = new PluginPackageDescriptor(binding.pluginId, record.packageName,
                        binding.version, binding.sha256, binding.sizeBytes);
            } catch (IllegalArgumentException invalid) {
                continue;
            }
            if (!packages.verifyInstalled(record, descriptor)) continue;
            if (transaction.state == PluginInstallTransactionJournal.State.ADMISSION_REVIEW_PENDING
                    && record.state == PluginRecord.State.INSTALLED_DISABLED) {
                PluginPackageStagingStore.StagedPackage staged = stagingStore.recover(binding.stagingId);
                reviews.markInstalledDisabled(transaction.id, staged);
                stagingStore.delete(staged);
                recovered++;
            } else if (transaction.state == PluginInstallTransactionJournal.State.INSTALLED_DISABLED
                    && record.state != PluginRecord.State.INSTALLED_DISABLED) {
                repository.put(record.withState(PluginRecord.State.INSTALLED_DISABLED));
                recovered++;
            } else if (transaction.state == PluginInstallTransactionJournal.State.INSTALLED_DISABLED
                    && record.state == PluginRecord.State.INSTALLED_DISABLED) {
                // The durable install is already complete. Reclaim only the exact staged object
                // still bound to this transaction after re-verifying installed bytes and staging
                // identity; damaged or mismatched evidence is preserved for safe manual recovery.
                PluginPackageStagingStore.StagedPackage staged;
                try {
                    staged = stagingStore.recover(binding.stagingId);
                } catch (IOException unavailableStagingEvidence) {
                    continue;
                }
                if (!staged.sha256.equals(binding.sha256)
                        || staged.sizeBytes != binding.sizeBytes || !staged.isIntact()) continue;
                if (stagingStore.delete(staged)) recovered++;
            }
        }
        return recovered;
    }

    /** Call only from the explicit final "Install disabled" confirmation action. */
    public Result installDisabled(PluginPackageStagingStore.StagedPackage staged,
            PluginPackageStagingStore stagingStore, PluginPackageDescriptor descriptor,
            PluginRecord record, LocalPluginInstallConsentStore consentStore,
            PluginPublisherTrustStore trustStore, Map<String, Integer> supportedCapabilities,
            String hostApiVersion, String catalogueVersion, boolean explicitHostConfirmation)
            throws IOException {
        if (!explicitHostConfirmation)
            throw new IOException("A separate explicit host installation confirmation is required");
        if (staged == null || stagingStore == null || descriptor == null || record == null
                || consentStore == null || trustStore == null || supportedCapabilities == null)
            throw new IllegalArgumentException("Complete host installation evidence is required");
        if (record.state != PluginRecord.State.AVAILABLE
                && record.state != PluginRecord.State.INSTALL_FAILED
                && record.state != PluginRecord.State.INSTALLED_DISABLED)
            throw new IOException("Plugin record is not eligible for installation");
        if (!record.id.equals(descriptor.pluginId) || !record.packageName.equals(descriptor.packageName)
                || !record.version.equals(descriptor.version))
            throw new IOException("Plugin record does not match the package descriptor");

        PluginRecord currentRecord = repository.get(record.id);
        if (currentRecord == null || !currentRecord.packageName.equals(record.packageName)
                || !currentRecord.version.equals(record.version)
                || !currentRecord.declaredCapabilities.equals(record.declaredCapabilities))
            throw new IOException("Current plugin metadata no longer matches the reviewed record");

        PluginInstallTransactionJournal.Transaction transaction =
                reviews.recoverReview(staged.stagingId, stagingStore);
        if (transaction.state == PluginInstallTransactionJournal.State.INSTALLED_DISABLED) {
            if (currentRecord.state != PluginRecord.State.INSTALLED_DISABLED
                    || !packages.verifyInstalled(currentRecord, descriptor))
                throw new IOException("Installed package state does not match the durable transaction");
            return new Result(currentRecord, stagingStore.delete(staged));
        }
        if (transaction.state != PluginInstallTransactionJournal.State.ADMISSION_REVIEW_PENDING)
            throw new IOException("Package transaction is not awaiting the final host decision");

        PluginHostAdmissionReviewService.Result eligibility = new PluginHostAdmissionReviewService().review(
                transaction, staged, record, consentStore, trustStore, supportedCapabilities,
                hostApiVersion, catalogueVersion);
        if (!eligibility.eligibleForExplicitHostDecision)
            throw new IOException("Final package admission review failed: " + eligibility.reason);

        packages.installDisabled(staged, descriptor, record);
        PluginRecord installedRecord = record.withState(PluginRecord.State.INSTALLED_DISABLED);
        if (currentRecord.state != PluginRecord.State.INSTALLED_DISABLED) {
            try {
                repository.put(installedRecord);
            } catch (IOException | RuntimeException persistenceFailure) {
                try {
                    packages.removeInstalled(record, descriptor);
                } catch (IOException cleanupFailure) {
                    persistenceFailure.addSuppressed(cleanupFailure);
                }
                throw persistenceFailure;
            }
        } else if (!packages.verifyInstalled(installedRecord, descriptor)) {
            throw new IOException("Installed package failed idempotent recovery verification");
        }

        PluginInstallTransactionJournal.Transaction completed =
                reviews.markInstalledDisabled(transaction.id, staged);
        if (completed.state != PluginInstallTransactionJournal.State.INSTALLED_DISABLED)
            throw new IOException("Installed package transaction did not reach durable completion");
        return new Result(installedRecord, stagingStore.delete(staged));
    }
}
