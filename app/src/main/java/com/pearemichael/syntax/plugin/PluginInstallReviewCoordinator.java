package com.pearemichael.syntax.plugin;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Coordinates the host's preflight-to-consent review boundary.
 * This class never admits, installs, enables, executes, or grants capabilities.
 */
public final class PluginInstallReviewCoordinator {
    private final PluginInstallTransactionJournal journal;

    public PluginInstallReviewCoordinator(File privateJournalDirectory) {
        if (privateJournalDirectory == null) throw new IllegalArgumentException("journal directory required");
        journal = new PluginInstallTransactionJournal(privateJournalDirectory);
    }

    /** Call only after PluginPackagePreflightService has accepted the staged package. */
    public PluginInstallTransactionJournal.Transaction beginReview(
            PluginPackageStagingStore.StagedPackage staged, PluginPackageDescriptor descriptor,
            PluginRecord record, String publisherId, String hostApiVersion,
            String catalogueVersion, Map<String, Integer> supportedCapabilities) throws IOException {
        if (staged == null || descriptor == null || record == null || supportedCapabilities == null
                || publisherId == null) throw new IllegalArgumentException("review evidence required");
        if (!staged.isIntact() || !staged.sha256.equals(descriptor.sha256)
                || staged.sizeBytes != descriptor.sizeBytes || !record.id.equals(descriptor.pluginId)
                || !record.version.equals(descriptor.version)) {
            throw new IOException("Preflight package evidence does not match staged package");
        }
        List<String> requested = new ArrayList<>();
        for (String capability : record.declaredCapabilities) {
            Integer version = supportedCapabilities.get(capability);
            if (version == null || version < 1) {
                throw new IOException("Host capability catalogue does not support " + capability);
            }
            requested.add(capability + "@" + version);
        }
        PluginInstallTransactionJournal.Binding binding =
                new PluginInstallTransactionJournal.Binding(staged.stagingId, staged.sha256,
                        staged.sizeBytes, record.id, publisherId, record.version,
                        hostApiVersion, catalogueVersion, requested);
        PluginInstallTransactionJournal.Transaction created = journal.create(binding);
        try {
            return journal.markPreflighted(created.id);
        } catch (IOException failure) {
            try {
                journal.requestRollback(created.id);
                journal.completeRollback(created.id);
            } catch (IOException recoveryFailure) {
                failure.addSuppressed(recoveryFailure);
            }
            throw failure;
        }
    }

    /** Records the already-persisted explicit consent and stops at ADMISSION_REVIEW_PENDING. */
    public PluginInstallTransactionJournal.Transaction recordExplicitConsent(
            String transactionId, PluginPackageStagingStore.StagedPackage staged,
            LocalPluginInstallConsentStore consentStore) throws IOException {
        if (staged == null || consentStore == null) throw new IllegalArgumentException("review evidence required");
        PluginInstallTransactionJournal.Transaction current = journal.get(transactionId);
        verifyStagedBinding(current, staged);
        if (!staged.isIntact()) throw new IOException("Staged package integrity check failed");
        if (current.state == PluginInstallTransactionJournal.State.ADMISSION_REVIEW_PENDING) {
            requireExactConsent(current, consentStore);
            return current;
        }
        if (current.state == PluginInstallTransactionJournal.State.PREFLIGHTED) {
            current = journal.recordConsent(transactionId, consentStore);
        }
        if (current.state == PluginInstallTransactionJournal.State.CONSENTED) {
            requireExactConsent(current, consentStore);
            return journal.requestAdmissionReview(transactionId);
        }
        throw new IOException("Transaction is not awaiting explicit package consent");
    }

    /** Safe cancellation path; it only closes the review journal. The caller owns staged-byte cleanup. */
    public PluginInstallTransactionJournal.Transaction cancelReview(
            String transactionId, PluginPackageStagingStore.StagedPackage staged) throws IOException {
        if (staged == null) throw new IllegalArgumentException("staged package required");
        PluginInstallTransactionJournal.Transaction current = journal.get(transactionId);
        verifyStagedBinding(current, staged);
        if (current.state == PluginInstallTransactionJournal.State.ROLLED_BACK) return current;
        if (current.state == PluginInstallTransactionJournal.State.ROLLBACK_PENDING) {
            return journal.completeRollback(transactionId);
        }
        if (current.state != PluginInstallTransactionJournal.State.STAGED
                && current.state != PluginInstallTransactionJournal.State.PREFLIGHTED
                && current.state != PluginInstallTransactionJournal.State.CONSENTED
                && current.state != PluginInstallTransactionJournal.State.ADMISSION_REVIEW_PENDING) {
            throw new IOException("Transaction cannot be cancelled from " + current.state);
        }
        journal.requestRollback(transactionId);
        return journal.completeRollback(transactionId);
    }

    /**
     * User-confirmed cancellation for a persisted review when the original in-memory staged
     * handle is unavailable after process death. Active/rollback-pending reviews withdraw
     * exact consent before durable rollback. A ROLLED_BACK record is cleanup-only: it must not
     * revoke consent that may now belong to a newer active review of the same package.
     */
    public boolean cancelReviewByTransactionId(
            String transactionId, PluginPackageStagingStore stagingStore,
            LocalPluginInstallConsentStore consentStore) throws IOException {
        if (stagingStore == null || consentStore == null)
            throw new IllegalArgumentException("staging and consent stores required");
        PluginInstallTransactionJournal.Transaction current = null;
        for (PluginInstallTransactionJournal.Transaction candidate : journal.listTransactions()) {
            if (candidate.id.equals(transactionId)) current = candidate;
        }
        if (current == null) throw new IOException("No persisted review transaction exists");
        if (current.state == PluginInstallTransactionJournal.State.INSTALLED_DISABLED)
            throw new IOException("An installed-disabled package requires the separate uninstall path, not review cancellation");
        if (current.state != PluginInstallTransactionJournal.State.ROLLED_BACK) {
            consentStore.revoke(current.binding.pluginId, current.binding.publisherId,
                    current.binding.version, current.binding.sha256);
            if (consentStore.hasConsent(current.binding.pluginId, current.binding.publisherId,
                    current.binding.version, current.binding.sha256)) {
                throw new IOException("Exact package consent could not be withdrawn for cancellation");
            }
            if (current.state != PluginInstallTransactionJournal.State.ROLLBACK_PENDING) {
                journal.requestRollback(transactionId);
            }
            journal.completeRollback(transactionId);
        }
        return cleanupRolledBackReview(current.binding.stagingId, stagingStore);
    }

    /**
     * Safely discards a staged package after review setup fails. If a transaction was
     * durably created, rollback must complete before digest-bound cleanup; if no transaction
     * exists, only the store-issued staged handle may be deleted. Corrupt/ambiguous journals
     * fail closed and preserve the staged bytes.
     */
    public boolean rollbackAndCleanupReviewIfPresent(
            PluginPackageStagingStore.StagedPackage staged,
            PluginPackageStagingStore stagingStore) throws IOException {
        if (staged == null || stagingStore == null)
            throw new IllegalArgumentException("staged package and staging store required");
        PluginInstallTransactionJournal.Transaction transaction =
                journal.findByStagingId(staged.stagingId);
        if (transaction == null) return stagingStore.delete(staged);
        cancelReview(transaction.id, staged);
        return cleanupRolledBackReview(staged.stagingId, stagingStore);
    }

    /** Completes the journal only after package bytes and INSTALLED_DISABLED metadata are durable. */
    public PluginInstallTransactionJournal.Transaction markInstalledDisabled(
            String transactionId, PluginPackageStagingStore.StagedPackage staged) throws IOException {
        if (staged == null) throw new IllegalArgumentException("staged package required");
        PluginInstallTransactionJournal.Transaction current = journal.get(transactionId);
        verifyStagedBinding(current, staged);
        if (!staged.isIntact()) throw new IOException("Staged package integrity check failed");
        if (current.state == PluginInstallTransactionJournal.State.INSTALLED_DISABLED) return current;
        if (current.state != PluginInstallTransactionJournal.State.ADMISSION_REVIEW_PENDING)
            throw new IOException("Transaction is not awaiting the final host installation decision");
        return journal.markInstalledDisabled(transactionId);
    }

    /** Reopens durable records without changing state; retained for read-only inspection. */
    public PluginInstallTransactionJournal.Transaction recoverReview(
            String stagingId, PluginPackageStagingStore stagingStore) throws IOException {
        if (stagingStore == null) throw new IllegalArgumentException("staging store required");
        PluginPackageStagingStore.StagedPackage staged = stagingStore.recover(stagingId);
        PluginInstallTransactionJournal.Transaction transaction = journal.findByStagingId(stagingId);
        if (transaction == null) throw new IOException("No transaction is bound to staged package");
        verifyStagedBinding(transaction, staged);
        if (!staged.isIntact()) throw new IOException("Recovered staged package failed integrity validation");
        return transaction;
    }

    /**
     * Reconciles only already-persisted review evidence after process death. It can complete
     * STAGED->PREFLIGHTED because this journal is created only after successful host preflight;
     * it can consume an exact consent record already persisted by the explicit confirmation UI.
     * It never grants consent, evaluates publisher trust, admits, installs or grants capabilities.
     */
    public PluginInstallTransactionJournal.Transaction reconcileInterruptedReview(
            String stagingId, PluginPackageStagingStore stagingStore,
            LocalPluginInstallConsentStore consentStore) throws IOException {
        if (stagingStore == null || consentStore == null)
            throw new IllegalArgumentException("recovery stores required");
        PluginPackageStagingStore.StagedPackage staged = stagingStore.recover(stagingId);
        if (!staged.isIntact()) throw new IOException("Recovered staged package failed integrity validation");
        PluginInstallTransactionJournal.Transaction current = journal.findByStagingId(stagingId);
        if (current == null) throw new IOException("No transaction is bound to staged package");
        verifyStagedBinding(current, staged);
        if (current.state == PluginInstallTransactionJournal.State.ROLLBACK_PENDING)
            return journal.completeRollback(current.id);
        if (current.state == PluginInstallTransactionJournal.State.ROLLED_BACK) return current;
        if (current.state == PluginInstallTransactionJournal.State.STAGED)
            current = journal.markPreflighted(current.id);
        if (current.state == PluginInstallTransactionJournal.State.PREFLIGHTED) {
            if (!consentStore.hasConsent(current.binding.pluginId, current.binding.publisherId,
                    current.binding.version, current.binding.sha256)) return current;
            current = journal.recordConsent(current.id, consentStore);
        }
        if (current.state == PluginInstallTransactionJournal.State.CONSENTED) {
            requireExactConsent(current, consentStore);
            current = journal.requestAdmissionReview(current.id);
        }
        if (current.state == PluginInstallTransactionJournal.State.ADMISSION_REVIEW_PENDING) {
            requireExactConsent(current, consentStore);
        }
        return current;
    }

    /**
     * Completes interrupted rollback cleanup. Only a durable ROLLBACK_PENDING/ROLLED_BACK
     * transaction can authorize removal; active review states are never cleaned up here.
     */
    public boolean cleanupRolledBackReview(
            String stagingId, PluginPackageStagingStore stagingStore) throws IOException {
        if (stagingStore == null) throw new IllegalArgumentException("staging store required");
        PluginInstallTransactionJournal.Transaction transaction = journal.findByStagingId(stagingId);
        if (transaction == null) throw new IOException("No transaction is bound to staged package");
        if (transaction.state == PluginInstallTransactionJournal.State.ROLLBACK_PENDING)
            transaction = journal.completeRollback(transaction.id);
        if (transaction.state != PluginInstallTransactionJournal.State.ROLLED_BACK)
            throw new IOException("Staged package cleanup requires a durable rollback");
        return stagingStore.deleteAfterRollback(transaction.binding.stagingId,
                transaction.binding.sha256, transaction.binding.sizeBytes);
    }

    /** Result of safe startup reconciliation for active review transactions. */
    public static final class StartupReviewRecoveryResult {
        public final int preflightTransitionsRecovered;
        public final int consentTransitionsRecovered;
        public final int awaitingExplicitConsent;
        public final int awaitingHostDecision;
        public final int consentRevalidationFailures;
        public final int recoveryFailures;

        private StartupReviewRecoveryResult(int preflight, int consent, int awaitingConsent,
                int awaitingDecision, int consentFailures, int failures) {
            preflightTransitionsRecovered = preflight;
            consentTransitionsRecovered = consent;
            awaitingExplicitConsent = awaitingConsent;
            awaitingHostDecision = awaitingDecision;
            consentRevalidationFailures = consentFailures;
            recoveryFailures = failures;
        }
    }

    /**
     * Reconciles active review transactions after process death. Recovery reopens and verifies
     * each staged package, advances only transitions justified by already-durable evidence, and
     * never deletes staged bytes or creates consent. Rollback transactions remain the separate
     * responsibility of recoverInterruptedRollbackCleanup().
     */
    public StartupReviewRecoveryResult recoverInterruptedReviewStates(
            PluginPackageStagingStore stagingStore,
            LocalPluginInstallConsentStore consentStore) throws IOException {
        if (stagingStore == null || consentStore == null)
            throw new IllegalArgumentException("recovery stores required");
        List<PluginInstallTransactionJournal.Transaction> transactions = journal.listTransactions();
        java.util.Set<String> stagingIds = new java.util.HashSet<>();
        for (PluginInstallTransactionJournal.Transaction tx : transactions) {
            if (!stagingIds.add(tx.binding.stagingId)) {
                throw new IOException("Multiple transactions reference one staged package; review recovery is ambiguous");
            }
        }
        int preflightRecovered = 0;
        int consentRecovered = 0;
        int awaitingConsent = 0;
        int awaitingDecision = 0;
        int consentFailures = 0;
        int recoveryFailures = 0;
        for (PluginInstallTransactionJournal.Transaction tx : transactions) {
            if (tx.state == PluginInstallTransactionJournal.State.ROLLBACK_PENDING
                    || tx.state == PluginInstallTransactionJournal.State.ROLLED_BACK
                    || tx.state == PluginInstallTransactionJournal.State.INSTALLED_DISABLED) continue;
            PluginInstallTransactionJournal.Transaction recovered;
            try {
                recovered = reconcileInterruptedReview(tx.binding.stagingId, stagingStore, consentStore);
            } catch (IOException failure) {
                String message = failure.getMessage();
                if (message != null && message.startsWith("Exact package consent")) {
                    consentFailures++;
                } else {
                    recoveryFailures++;
                }
                // A single unavailable/revoked review must not prevent independent transactions
                // from reconciling. The failed transaction remains in its durable state.
                continue;
            }
            if (tx.state == PluginInstallTransactionJournal.State.STAGED
                    && recovered.state != PluginInstallTransactionJournal.State.STAGED) {
                preflightRecovered++;
            }
            if (tx.state != PluginInstallTransactionJournal.State.ADMISSION_REVIEW_PENDING
                    && recovered.state == PluginInstallTransactionJournal.State.ADMISSION_REVIEW_PENDING) {
                consentRecovered++;
            }
            if (recovered.state == PluginInstallTransactionJournal.State.PREFLIGHTED) awaitingConsent++;
            if (recovered.state == PluginInstallTransactionJournal.State.ADMISSION_REVIEW_PENDING) awaitingDecision++;
        }
        return new StartupReviewRecoveryResult(preflightRecovered, consentRecovered,
                awaitingConsent, awaitingDecision, consentFailures, recoveryFailures);
    }

    /** Result of bounded startup cleanup; counts are diagnostic only and confer no authority. */
    public static final class StartupRecoveryResult {
        public final int rollbackTransactionsCompleted;
        public final int stagedPackagesRemoved;
        public final int recoveryFailures;
        private StartupRecoveryResult(int completed, int removed, int failures) {
            rollbackTransactionsCompleted = completed;
            stagedPackagesRemoved = removed;
            recoveryFailures = failures;
        }
    }

    /**
     * Reconciles only durable rollback transactions during host startup. Active review states
     * are ignored. Every deletion remains bound to the transaction's staging ID, digest and size.
     */
    public StartupRecoveryResult recoverInterruptedRollbackCleanup(
            PluginPackageStagingStore stagingStore) throws IOException {
        if (stagingStore == null) throw new IllegalArgumentException("staging store required");
        int completed = 0;
        int removed = 0;
        int failures = 0;
        List<PluginInstallTransactionJournal.Transaction> transactions = journal.listTransactions();
        java.util.Set<String> stagingIds = new java.util.HashSet<>();
        for (PluginInstallTransactionJournal.Transaction tx : transactions) {
            if (!stagingIds.add(tx.binding.stagingId)) {
                throw new IOException("Multiple transactions reference one staged package; rollback cleanup is ambiguous");
            }
        }
        for (PluginInstallTransactionJournal.Transaction tx : transactions) {
            if (tx.state != PluginInstallTransactionJournal.State.ROLLBACK_PENDING
                    && tx.state != PluginInstallTransactionJournal.State.ROLLED_BACK) continue;
            try {
                PluginInstallTransactionJournal.Transaction durable = tx;
                if (durable.state == PluginInstallTransactionJournal.State.ROLLBACK_PENDING) {
                    durable = journal.completeRollback(durable.id);
                    completed++;
                }
                if (stagingStore.deleteAfterRollback(durable.binding.stagingId,
                        durable.binding.sha256, durable.binding.sizeBytes)) removed++;
            } catch (IOException isolatedFailure) {
                // Preserve this transaction for retry, but do not let one unavailable staging
                // artifact delay cleanup of independent, unambiguous rollback transactions.
                failures++;
            }
        }
        return new StartupRecoveryResult(completed, removed, failures);
    }

    private static void requireExactConsent(
            PluginInstallTransactionJournal.Transaction transaction,
            LocalPluginInstallConsentStore consentStore) throws IOException {
        PluginInstallTransactionJournal.Binding binding = transaction.binding;
        if (!consentStore.hasConsent(binding.pluginId, binding.publisherId,
                binding.version, binding.sha256)) {
            throw new IOException("Exact package consent is no longer present");
        }
    }

    private static void verifyStagedBinding(PluginInstallTransactionJournal.Transaction transaction,
            PluginPackageStagingStore.StagedPackage staged) throws IOException {
        if (transaction == null || !transaction.binding.stagingId.equals(staged.stagingId)
                || !transaction.binding.sha256.equals(staged.sha256)
                || transaction.binding.sizeBytes != staged.sizeBytes) {
            throw new IOException("Staged package does not match transaction journal");
        }
    }
}
