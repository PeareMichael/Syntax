package com.pearemichael.syntax.plugin;

import static org.junit.Assert.*;

import android.content.Context;
import android.util.Log;
import android.webkit.WebView;
import android.util.Log;

import org.bouncycastle.jce.provider.BouncyCastleProvider;

import androidx.javascriptengine.JavaScriptSandbox;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import org.junit.Assume;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.io.File;
import java.io.FileOutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.MessageDigest;
import java.security.Signature;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

/**
 * Exercises the production PMS composition root with a fully verified, ephemeral test package.
 * No production signing material, publisher enrollment or device installation is used.
 */
@RunWith(AndroidJUnit4.class)
public final class PluginRuntimeCompositionRootTest {
    private static final String VERSION = "1.0.0";
    private static final String PACKAGE_NAME = "com.example.pmsruntime";
    private static final String PUBLISHER_ID = "com.example.pmsruntime.publisher";
    private static final String KEY_ID = "pms-runtime-test-key";

    @Test public void verifiedInstalledPackageRequiresFreshRunAndHonorsRuntimeFeatureGate() throws Exception {
        Assume.assumeTrue("AndroidX JavaScriptSandbox provider is unavailable",
                AndroidXPluginRuntime.isRuntimeSupported());
        assertFalse("The isolated runtime must be idle before this test",
                AndroidXPluginRuntime.isRuntimeActive());

        Context context = InstrumentationRegistry.getInstrumentation().getTargetContext();
        String pluginId = "com.example.pmsruntime.t" + UUID.randomUUID().toString().replace("-", "");
        List<String> capabilities = Arrays.asList("health.summary.read", "ui.panel.present");
        File rootDirectory = new File(context.getCacheDir().getCanonicalFile(),
                "pms-composition-root-" + UUID.randomUUID().toString());
        assertTrue(rootDirectory.mkdirs());
        File installedDirectory = new File(rootDirectory, "installed");
        File trustDirectory = new File(rootDirectory, "trust");
        File consentDirectory = new File(rootDirectory, "consent");
        assertTrue(installedDirectory.mkdir());
        assertTrue(trustDirectory.mkdir());
        assertTrue(consentDirectory.mkdir());
        ownerOnly(rootDirectory, true);
        ownerOnly(installedDirectory, true);
        ownerOnly(trustDirectory, true);
        ownerOnly(consentDirectory, true);

        LocalPluginRepository repository = new LocalPluginRepository(context);
        PluginRuntimeCompositionRoot host = null;
        try {
            assertNull("Random test plugin ID must not already exist", repository.get(pluginId));
            PluginRecord record = new PluginRecord(pluginId, PACKAGE_NAME, "PMS runtime test",
                    VERSION, "Ephemeral composition-root integration fixture", "",
                    capabilities, PluginRecord.State.ENABLED);
            repository.put(record);

            BouncyCastleProvider testCryptoProvider = new BouncyCastleProvider();
            KeyPairGenerator generator = KeyPairGenerator.getInstance("Ed25519", testCryptoProvider);
            KeyPair publisherKey = generator.generateKeyPair();
            String publicKeyAlgorithm = publisherKey.getPublic().getAlgorithm();
            assertTrue("Fixture key must be Ed25519, not EC: " + publicKeyAlgorithm,
                    "Ed25519".equalsIgnoreCase(publicKeyAlgorithm)
                            || "EdDSA".equalsIgnoreCase(publicKeyAlgorithm));
            LocalPluginPublisherTrustStore trust = new LocalPluginPublisherTrustStore(trustDirectory);
            trust.recordExplicitEnrollment(PUBLISHER_ID, KEY_ID,
                    publisherKey.getPublic().getEncoded(), true);

            byte[] entrypoint = ("(async function () {"
                    + "const summary = await syntaxHost.request('health.summary.read', {});"
                    + "await syntaxHost.request('ui.panel.present', {"
                    + "title: 'PMS composition-root integration',"
                    + "body: summary.overallStatus, severity: 'info', actions: []"
                    + "});"
                    + "})();").getBytes(StandardCharsets.UTF_8);
            byte[] manifest = manifest(pluginId, entrypoint);
            byte[] statement = publisherStatement(pluginId, manifest, entrypoint);
            Signature signer = Signature.getInstance("Ed25519", testCryptoProvider);
            signer.initSign(publisherKey.getPrivate());
            signer.update(PluginPublisherStatementValidator.canonicalizeForSignature(statement));
            byte[] signature = signer.sign();

            File sourceArchive = new File(rootDirectory, "candidate.zip");
            try (ZipOutputStream zip = new ZipOutputStream(new FileOutputStream(sourceArchive))) {
                put(zip, "manifest.json", manifest);
                put(zip, "META-INF/syntax/publisher.json", statement);
                put(zip, "META-INF/syntax/publisher.sig", signature);
                put(zip, "plugin/main.js", entrypoint);
            }
            byte[] archiveBytes = Files.readAllBytes(sourceArchive.toPath());
            String archiveDigest = sha256(archiveBytes);
            File installedArchive = new File(installedDirectory,
                    pluginId + "-" + VERSION + "-" + archiveDigest + ".zip");
            Files.copy(sourceArchive.toPath(), installedArchive.toPath());
            ownerOnly(installedArchive, false);

            LocalPluginInstallConsentStore consents =
                    new LocalPluginInstallConsentStore(consentDirectory.getCanonicalFile());
            consents.recordExplicitConsent(pluginId, PUBLISHER_ID, VERSION,
                    archiveDigest, System.currentTimeMillis());
            assertTrue("Fixture carries exact package-bound consent",
                    consents.hasConsent(pluginId, PUBLISHER_ID, VERSION, archiveDigest));

            LocalPluginPermissionStore permissions = new LocalPluginPermissionStore(
                    new File(rootDirectory, "permissions"));
            permissions.put(new PluginPermissionStore.Decision(pluginId,
                    "health.summary.read", true, System.currentTimeMillis()));
            permissions.put(new PluginPermissionStore.Decision(pluginId,
                    "ui.panel.present", true, System.currentTimeMillis()));

            LocalInstalledPluginPackageVerifier verifier =
                    new LocalInstalledPluginPackageVerifier(installedDirectory, repository, trust,
                            PluginCapabilityCatalog.supportedVersions(), "1.0.0");
            assertTrue("Installed bytes, manifest, signature and current publisher trust verify",
                    verifier.verifyInstalledPackageAndCurrentPublisherTrust(record));
            VerifiedPluginEntrypoint verified = verifier.loadVerifiedEntrypoint(record);
            assertNotNull("Entrypoint must be issued only by the installed-package verifier", verified);

            PluginCapabilityEnforcer enforcer = new PluginCapabilityEnforcer(repository,
                    permissions, PluginCapabilityCatalog.supportedVersions(), verifier);
            CountDownLatch panelPresented = new CountDownLatch(1);
            AtomicReference<String> panelPlugin = new AtomicReference<>();
            AtomicReference<String> panelBody = new AtomicReference<>();
            PluginHostOperationRegistry.PanelPresenter panels = (id, title, body, severity) -> {
                panelPlugin.set(id);
                panelBody.set(body);
                panelPresented.countDown();
                return "pms-test-panel";
            };
            PluginHostOperationRegistry.HealthSummaryProvider health = id -> {
                Map<String, Object> subsystem = new LinkedHashMap<>();
                subsystem.put("id", "browser");
                subsystem.put("status", "ok");
                Map<String, Object> result = new LinkedHashMap<>();
                result.put("schemaVersion", 1);
                result.put("checkedAt", "2026-12-29T00:00:00Z");
                result.put("overallStatus", "ok");
                result.put("subsystems", Collections.singletonList(subsystem));
                return result;
            };
            OneShotPluginRunApproval approval = new OneShotPluginRunApproval();
            host = new PluginRuntimeCompositionRoot(context, enforcer, panels, health, approval);

            try {
                host.start(pluginId, verified);
                fail("A verified package must not run without a fresh explicit Run approval");
            } catch (SecurityException expected) {
                assertTrue(expected.getMessage().contains("explicit user Run approval"));
            }
            assertFalse("A denied Run must not start the AndroidX runtime",
                    AndroidXPluginRuntime.isRuntimeActive());

            approval.issueFromConfirmedRunAction(pluginId, VERSION);
            java.util.List<String> missingFeatures = missingRequiredRuntimeFeatures(context);
            if (!missingFeatures.isEmpty()) {
                String failClosed = "RESULT=FAIL_CLOSED; missingFeatures=" + missingFeatures
                        + "; runtimeActive=" + AndroidXPluginRuntime.isRuntimeActive();
                Log.i("SYNTAX_PMS_COMPOSITION", failClosed);
                System.out.println("SYNTAX_PMS_COMPOSITION " + failClosed);
                Log.i("SYNTAX_PMS_RUNTIME", "FAIL_CLOSED: missing mandatory features="
                        + missingFeatures + "; verified entrypoint and host broker were not executed.");
                try {
                    host.start(pluginId, verified);
                    fail("The production composition root must fail closed when required runtime features are missing");
                } catch (IllegalStateException expected) {
                    assertTrue(expected.getMessage().startsWith(
                            "Required isolated runtime features are unavailable"));
                    for (String feature : missingFeatures) {
                        assertTrue("Missing feature must be identified in the production diagnostic: " + feature,
                                expected.getMessage().contains(feature));
                    }
                }
                assertFalse("A rejected runtime must never become active",
                        AndroidXPluginRuntime.isRuntimeActive());
                return;
            }
            Log.i("SYNTAX_PMS_RUNTIME", "All four mandatory features are supported; executing the verified ephemeral entrypoint through the production composition root.");
            AndroidXPluginRuntime runtime = host.start(pluginId, verified);
            Log.i("SYNTAX_PMS_COMPOSITION", "RESULT=PRODUCTION_RUNTIME_STARTED");
            System.out.println("SYNTAX_PMS_COMPOSITION RESULT=PRODUCTION_RUNTIME_STARTED");
            assertNotNull(runtime);
            assertFalse("The production runtime should remain active after successful startup",
                    runtime.isClosed());
            assertTrue("The actual plugin entrypoint must call health and panel through the broker",
                    panelPresented.await(10, TimeUnit.SECONDS));
            assertEquals(pluginId, panelPlugin.get());
            assertEquals("ok", panelBody.get());
            Log.i("SYNTAX_PMS_COMPOSITION", "RESULT=HOST_BROKER_ROUND_TRIP_PASSED; operations=health.summary.read,ui.panel.present");
            System.out.println("SYNTAX_PMS_COMPOSITION RESULT=HOST_BROKER_ROUND_TRIP_PASSED; operations=health.summary.read,ui.panel.present");
            Log.i("SYNTAX_PMS_RUNTIME", "PASS: verified entrypoint completed the host-broker health-summary/panel round trip.");

            host.stop(pluginId, "user_disabled");
            assertTrue("Explicit stop must close the runtime", runtime.isClosed());
            Log.i("SYNTAX_PMS_COMPOSITION", "RESULT=RUNTIME_STOPPED; runtimeClosed=true");
            System.out.println("SYNTAX_PMS_COMPOSITION RESULT=RUNTIME_STOPPED; runtimeClosed=true");
            try {
                host.start(pluginId, verified);
                fail("A consumed one-shot Run approval must not be reusable");
            } catch (SecurityException expected) {
                assertTrue(expected.getMessage().contains("explicit user Run approval"));
            }
            Log.i("SYNTAX_PMS_RUNTIME", "PASS: runtime stop closed the session and consumed one-shot approval cannot be reused.");
        } finally {
            if (host != null) host.close();
            repository.remove(pluginId);
            deleteTree(rootDirectory);
        }
    }

    private static java.util.List<String> missingRequiredRuntimeFeatures(Context context)
            throws Exception {
        JavaScriptSandbox sandbox = JavaScriptSandbox.createConnectedInstanceAsync(
                context.getApplicationContext()).get(15, TimeUnit.SECONDS);
        try {
            java.util.List<String> missing = new java.util.ArrayList<>();
            String[] required = {
                    JavaScriptSandbox.JS_FEATURE_ISOLATE_MAX_HEAP_SIZE,
                    JavaScriptSandbox.JS_FEATURE_ISOLATE_TERMINATION,
                    JavaScriptSandbox.JS_FEATURE_MESSAGE_PORTS,
                    JavaScriptSandbox.JS_FEATURE_PROMISE_RETURN
            };
            java.util.List<String> supported = new java.util.ArrayList<>();
            for (String feature : required) {
                if (!sandbox.isFeatureSupported(feature)) missing.add(feature);
                else supported.add(feature);
            }
            android.content.pm.PackageInfo provider = WebView.getCurrentWebViewPackage();
            String providerLabel = provider == null ? "unavailable"
                    : provider.packageName + "@" + provider.versionName;
            String diagnostic = "provider=" + providerLabel + "; supported=" + supported
                    + "; missing=" + missing;
            Log.i("SYNTAX_PMS_FEATURE_PROBE", diagnostic);
            System.out.println("SYNTAX_PMS_FEATURE_PROBE " + diagnostic);
            return missing;
        } finally {
            sandbox.close();
        }
    }

    private static byte[] manifest(String pluginId, byte[] entrypoint) throws Exception {
        String capabilities = "["
                + "{\"id\":\"health.summary.read\",\"version\":1,\"reason\":\"Read the host health summary\"},"
                + "{\"id\":\"ui.panel.present\",\"version\":1,\"reason\":\"Present the host-owned result\"}"
                + "]";
        String json = "{"
                + "\"manifestVersion\":1,"
                + "\"id\":\"" + pluginId + "\","
                + "\"version\":\"" + VERSION + "\","
                + "\"name\":\"PMS runtime integration fixture\","
                + "\"description\":\"Ephemeral production composition-root test package\","
                + "\"publisher\":{\"id\":\"" + PUBLISHER_ID + "\",\"displayName\":\"Test publisher\"},"
                + "\"entry\":\"plugin/main.js\","
                + "\"runtime\":{\"name\":\"syntax-js-sandbox\",\"version\":\"1\"},"
                + "\"hostApi\":{\"minimum\":\"1.0.0\",\"maximumExclusive\":\"2.0.0\"},"
                + "\"requestedCapabilities\":" + capabilities + ","
                + "\"dependencies\":[],"
                + "\"files\":[{\"path\":\"plugin/main.js\",\"size\":" + entrypoint.length
                + ",\"sha256\":\"" + sha256(entrypoint) + "\"}],"
                + "\"dataSchemaVersion\":1}";
        return json.getBytes(StandardCharsets.UTF_8);
    }

    private static byte[] publisherStatement(String pluginId, byte[] manifest,
            byte[] entrypoint) throws Exception {
        String inventory = "[{\"path\":\"plugin/main.js\",\"sha256\":\""
                + sha256(entrypoint) + "\",\"size\":" + entrypoint.length + "}]";
        String json = "{"
                + "\"format\":\"syntax-publisher-statement/1\","
                + "\"pluginId\":\"" + pluginId + "\","
                + "\"pluginVersion\":\"" + VERSION + "\","
                + "\"publisherId\":\"" + PUBLISHER_ID + "\","
                + "\"manifestSha256\":\"" + sha256(manifest) + "\","
                + "\"payloadInventorySha256\":\"" + sha256(inventory.getBytes(StandardCharsets.UTF_8)) + "\","
                + "\"packageFormat\":\"syntax-plugin-zip/1\","
                + "\"keyId\":\"" + KEY_ID + "\","
                + "\"createdAt\":\"2026-12-29T00:00:00Z\","
                + "\"signatureAlgorithm\":\"Ed25519\"}";
        return json.getBytes(StandardCharsets.UTF_8);
    }

    private static void put(ZipOutputStream zip, String name, byte[] bytes) throws Exception {
        zip.putNextEntry(new ZipEntry(name));
        zip.write(bytes);
        zip.closeEntry();
    }

    private static String sha256(byte[] bytes) throws Exception {
        byte[] digest = MessageDigest.getInstance("SHA-256").digest(bytes);
        StringBuilder result = new StringBuilder(64);
        for (byte value : digest) result.append(String.format(java.util.Locale.ROOT,
                "%02x", value & 255));
        return result.toString();
    }

    private static void ownerOnly(File file, boolean directory) {
        assertTrue(file.setReadable(false, false));
        assertTrue(file.setWritable(false, false));
        assertTrue(file.setExecutable(false, false));
        assertTrue(file.setReadable(true, true));
        assertTrue(file.setWritable(true, true));
        if (directory) assertTrue(file.setExecutable(true, true));
    }

    private static void deleteTree(File file) throws Exception {
        if (file == null || !file.exists()) return;
        File[] children = file.listFiles();
        if (children != null) {
            for (File child : children) deleteTree(child);
        }
        if (!file.delete() && file.exists()) throw new java.io.IOException("Could not remove test fixture");
    }
}
