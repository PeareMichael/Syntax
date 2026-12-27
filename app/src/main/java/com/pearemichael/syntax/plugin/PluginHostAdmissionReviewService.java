package com.pearemichael.syntax.plugin;

import java.io.IOException;
import java.util.Map;
import java.util.HashMap;

/**
 * Read-only host admission evidence review. Re-runs package and publisher-signature
 * verification against the current host trust store before evaluating exact consent and
 * compatibility evidence. It never changes journal state or admits/installs a package.
 */
public final class PluginHostAdmissionReviewService {
    public static final class Result {
        public final boolean eligibleForExplicitHostDecision;
        public final String reason;
        private Result(boolean eligible, String reason) {
            this.eligibleForExplicitHostDecision = eligible;
            this.reason = reason;
        }
    }

    public Result review(
            PluginInstallTransactionJournal.Transaction transaction,
            PluginPackageStagingStore.StagedPackage staged,
            PluginRecord record,
            LocalPluginInstallConsentStore consentStore,
            PluginPublisherTrustStore trustStore,
            Map<String, Integer> supportedCapabilities,
            String supportedHostApiVersion,
            String currentCatalogueVersion) {
        if (transaction == null || staged == null || record == null || consentStore == null
                || trustStore == null || supportedCapabilities == null) {
            return denied("Required host admission evidence is unavailable");
        }
        if (supportedHostApiVersion == null || supportedHostApiVersion.trim().isEmpty()
                || currentCatalogueVersion == null || currentCatalogueVersion.trim().isEmpty()) {
            return denied("Current host compatibility evidence is unavailable");
        }
        for (Map.Entry<String, Integer> entry : supportedCapabilities.entrySet()) {
            if (entry.getKey() == null || entry.getKey().trim().isEmpty()
                    || entry.getValue() == null || entry.getValue() <= 0) {
                return denied("Host capability catalogue contains invalid evidence");
            }
        }
        PluginInstallTransactionJournal.Binding binding = transaction.binding;
        if (!binding.pluginId.equals(record.id) || !binding.version.equals(record.version)) {
            return denied("Current host plugin record does not match the reviewed package");
        }
        final PluginPackageDescriptor descriptor;
        try {
            descriptor = new PluginPackageDescriptor(binding.pluginId, record.packageName,
                    binding.version, binding.sha256, binding.sizeBytes);
        } catch (IllegalArgumentException invalid) {
            return denied("Package descriptor no longer matches valid host metadata");
        }

        // This path validates the exact staged bytes, manifest, publisher statement, signature,
        // and current host-enrolled publisher key. A stale trust result is never reused.
        PluginPackagePreflightService.Result preflight =
                new PluginPackagePreflightService().inspectStagedPackage(staged, descriptor,
                        record, supportedCapabilities, supportedHostApiVersion, trustStore);
        if (!preflight.structurallyValid || preflight.admitted
                || !binding.publisherId.equals(preflight.publisherId)) {
            return denied("Fresh package or publisher-trust verification failed: " + preflight.reason);
        }

        Map<String, String> capabilityVersions = new HashMap<>();
        for (Map.Entry<String, Integer> entry : supportedCapabilities.entrySet()) {
            capabilityVersions.put(entry.getKey(), String.valueOf(entry.getValue()));
        }
        PluginHostAdmissionDecision.Decision decision = PluginHostAdmissionDecision.evaluate(
                transaction, staged, consentStore, true, capabilityVersions,
                supportedHostApiVersion, currentCatalogueVersion);
        return new Result(decision.isEligible(), decision.reason);
    }

    private static Result denied(String reason) {
        return new Result(false, reason);
    }
}
