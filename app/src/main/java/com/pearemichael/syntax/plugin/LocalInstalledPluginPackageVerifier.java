package com.pearemichael.syntax.plugin;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.util.Map;
import java.util.zip.ZipFile;
import java.util.zip.ZipEntry;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.CodingErrorAction;
import java.nio.ByteBuffer;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * Concrete read-only verifier for installed packages. It resolves the exact host-private
 * package file, rechecks its digest/size/private storage, validates its manifest and payload
 * inventory, and verifies the publisher signature against the current host-owned trust store.
 *
 * It does not enroll keys, change plugin state, grant permissions, or execute package code.
 */
public final class LocalInstalledPluginPackageVerifier
        implements PluginCapabilityEnforcer.InstalledPackageVerifier {
    private static final int MAX_DIRECTORY_ENTRIES = 512;

    private final File packageDirectory;
    private final PluginRepository plugins;
    private final PluginPublisherTrustStore trustStore;
    private final Map<String, Integer> supportedCapabilities;
    private final String hostApiVersion;

    public LocalInstalledPluginPackageVerifier(File packageDirectory, PluginRepository plugins,
            PluginPublisherTrustStore trustStore, Map<String, Integer> supportedCapabilities,
            String hostApiVersion) {
        if (packageDirectory == null || plugins == null || trustStore == null
                || supportedCapabilities == null || hostApiVersion == null
                || hostApiVersion.trim().isEmpty()) {
            throw new IllegalArgumentException("Installed package, repository, trust and compatibility services are required");
        }
        this.packageDirectory = packageDirectory;
        this.plugins = plugins;
        this.trustStore = trustStore;
        this.supportedCapabilities = java.util.Collections.unmodifiableMap(
                new java.util.HashMap<>(supportedCapabilities));
        this.hostApiVersion = hostApiVersion;
    }

    /** Read-only trust/integrity summary for the PMS details screen; never executes code. */
    public static final class ManagementStatus {
        public final boolean packageBytesVerified;
        public final boolean publisherTrusted;
        public final String publisherId;
        public final String publisherKeyId;
        public final String sha256;
        public final String reason;

        private ManagementStatus(boolean bytesVerified, boolean trusted, String publisherId,
                String publisherKeyId, String sha256, String reason) {
            this.packageBytesVerified = bytesVerified;
            this.publisherTrusted = trusted;
            this.publisherId = publisherId;
            this.publisherKeyId = publisherKeyId;
            this.sha256 = sha256;
            this.reason = reason;
        }
    }

    /**
     * Verifies an installed disabled or enabled package for display in PMS. It checks the exact
     * immutable package bytes, manifest/inventory, publisher signature and current host trust.
     * It does not inspect or change capability grants, consent, lifecycle metadata or runtime state.
     */
    public ManagementStatus inspectInstalledPackageForManagement(PluginRecord requested)
            throws IOException {
        if (requested == null
                || (requested.state != PluginRecord.State.INSTALLED_DISABLED
                    && requested.state != PluginRecord.State.ENABLED)) {
            return new ManagementStatus(false, false, null, null, null, "record-not-installed");
        }
        PluginRecord current = plugins.get(requested.id);
        if (current == null || !current.equals(requested)) {
            return new ManagementStatus(false, false, null, null, null, "installed-metadata-mismatch");
        }
        if (!packageDirectory.exists()
                || java.nio.file.Files.isSymbolicLink(packageDirectory.toPath())
                || !java.nio.file.Files.isDirectory(packageDirectory.toPath(),
                        java.nio.file.LinkOption.NOFOLLOW_LINKS)) {
            return new ManagementStatus(false, false, null, null, null,
                    "installed-package-directory-unavailable");
        }
        PluginPackageInstallStore installed = new PluginPackageInstallStore(packageDirectory);
        PluginPackageDescriptor descriptor = installed.findInstalledDescriptor(current);
        File archive = installed.installedFile(current, descriptor);
        PluginPackagePreflightService.Result review =
                new PluginPackagePreflightService().inspectInstalledPackage(archive, descriptor,
                        current, supportedCapabilities, hostApiVersion, trustStore);
        boolean trusted = review.structurallyValid && review.publisherId != null
                && "publisher-signature-valid-user-consent-required".equals(review.reason);
        return new ManagementStatus(true, trusted, review.publisherId, review.publisherKeyId,
                descriptor.sha256, review.reason);
    }

    /**
     * Returns executable source only after rechecking current host metadata, package bytes,
     * manifest inventory and current publisher trust. The token cannot be constructed by callers
     * outside this package; it binds the source to the verified plugin ID/version.
     */
    public VerifiedPluginEntrypoint loadVerifiedEntrypoint(PluginRecord requested) throws IOException {
        if (requested == null || requested.state != PluginRecord.State.ENABLED) return null;
        if (!verifyInstalledPackageAndCurrentPublisherTrust(requested)) return null;
        PluginRecord current = plugins.get(requested.id);
        if (current == null || !current.equals(requested)) return null;
        File[] entries = packageDirectory.listFiles();
        if (entries == null || entries.length > MAX_DIRECTORY_ENTRIES) throw new IOException("Installed package directory unavailable");
        String prefix = current.id + "-" + current.version + "-";
        File candidate = null;
        String digest = null;
        for (File entry : entries) {
            String name = entry.getName();
            if (!name.startsWith(prefix) || !name.endsWith(".zip")) continue;
            String possible = name.substring(prefix.length(), name.length() - 4);
            if (!possible.matches("[a-f0-9]{64}")) continue;
            if (candidate != null) throw new IOException("Ambiguous installed package");
            candidate = entry; digest = possible;
        }
        if (candidate == null || Files.isSymbolicLink(candidate.toPath())
                || !Files.isRegularFile(candidate.toPath(), LinkOption.NOFOLLOW_LINKS)) return null;
        PluginPackageDescriptor descriptor = new PluginPackageDescriptor(current.id,current.packageName,
                current.version,digest,Files.size(candidate.toPath()));
        byte[] manifestBytes = readUnique(candidate,"manifest.json",
                PluginStrictZipArchiveInspector.MAX_MANIFEST_BYTES);
        PluginPackageManifestValidator.Result manifest = PluginPackageManifestValidator.validate(
                manifestBytes,current,supportedCapabilities,hostApiVersion);
        if (!manifest.valid) throw new IOException("Installed manifest failed validation");
        PluginStrictZipArchiveInspector.ExpectedFile expected=manifest.inventory.get(manifest.entryPath);
        if(expected==null||expected.size>AndroidXPluginRuntime.MAX_ENTRY_BYTES)
            throw new IOException("Installed entrypoint exceeds runtime bounds");
        byte[] source=readUnique(candidate,manifest.entryPath,AndroidXPluginRuntime.MAX_ENTRY_BYTES);
        if(source.length!=expected.size||!expected.sha256.equals(sha256(source)))
            throw new IOException("Installed entrypoint digest mismatch");
        try{
            String decoded=StandardCharsets.UTF_8.newDecoder()
                    .onMalformedInput(CodingErrorAction.REPORT)
                    .onUnmappableCharacter(CodingErrorAction.REPORT)
                    .decode(ByteBuffer.wrap(source)).toString();
            return new VerifiedPluginEntrypoint(current.id,current.version,decoded);
        }catch(CharacterCodingException invalid){throw new IOException("Installed entrypoint is not valid UTF-8",invalid);}
    }

    private static byte[] readUnique(File archive,String name,int maxBytes)throws IOException{
        try(ZipFile zip=new ZipFile(archive)){
            ZipEntry selected=null;java.util.Enumeration<? extends ZipEntry> all=zip.entries();
            while(all.hasMoreElements()){ZipEntry item=all.nextElement();if(name.equals(item.getName())){
                if(selected!=null||item.isDirectory()||item.getSize()<0||item.getSize()>maxBytes)
                    throw new IOException("Ambiguous or oversized package entry");
                selected=item;
            }}
            if(selected==null)throw new IOException("Required package entry missing");
            try(InputStream in=zip.getInputStream(selected);ByteArrayOutputStream out=new ByteArrayOutputStream()){
                byte[] buffer=new byte[4096];int n;
                while((n=in.read(buffer))!=-1){if(out.size()+n>maxBytes)throw new IOException("Package entry size limit");out.write(buffer,0,n);}
                if(out.size()!=selected.getSize())throw new IOException("Package entry length mismatch");
                return out.toByteArray();
            }
        }
    }
    private static String sha256(byte[] bytes)throws IOException{
        try{byte[] digest=MessageDigest.getInstance("SHA-256").digest(bytes);StringBuilder out=new StringBuilder(64);
            for(byte b:digest)out.append(String.format(java.util.Locale.ROOT,"%02x",b&255));return out.toString();}
        catch(NoSuchAlgorithmException unavailable){throw new IOException("SHA-256 unavailable",unavailable);}
    }

    @Override public boolean verifyInstalledPackageAndCurrentPublisherTrust(PluginRecord requested)
            throws IOException {
        if (requested == null || requested.state != PluginRecord.State.ENABLED) return false;

        // Re-read host metadata rather than trusting a stale record supplied by a caller.
        PluginRecord current = plugins.get(requested.id);
        if (current == null || !current.equals(requested)
                || current.state != PluginRecord.State.ENABLED) return false;

        if (Files.isSymbolicLink(packageDirectory.toPath())
                || !Files.isDirectory(packageDirectory.toPath(), LinkOption.NOFOLLOW_LINKS)
                || !packageDirectory.getAbsoluteFile().toPath().normalize()
                        .equals(packageDirectory.getCanonicalFile().toPath())) {
            throw new IOException("Installed package directory is not a private canonical directory");
        }

        File[] entries = packageDirectory.listFiles();
        if (entries == null || entries.length > MAX_DIRECTORY_ENTRIES) {
            throw new IOException("Installed package directory is unavailable or exceeds its entry limit");
        }

        String prefix = current.id + "-" + current.version + "-";
        File candidate = null;
        String digest = null;
        for (File entry : entries) {
            String name = entry.getName();
            if (!name.startsWith(prefix) || !name.endsWith(".zip")) continue;
            String possibleDigest = name.substring(prefix.length(), name.length() - 4);
            if (!possibleDigest.matches("[a-f0-9]{64}")) continue;
            if (candidate != null) {
                throw new IOException("More than one installed package matches the current plugin version");
            }
            candidate = entry;
            digest = possibleDigest;
        }
        if (candidate == null || Files.isSymbolicLink(candidate.toPath())
                || !Files.isRegularFile(candidate.toPath(), LinkOption.NOFOLLOW_LINKS)) return false;

        long size = Files.size(candidate.toPath());
        final PluginPackageDescriptor descriptor;
        try {
            descriptor = new PluginPackageDescriptor(current.id, current.packageName,
                    current.version, digest, size);
        } catch (IllegalArgumentException invalid) {
            return false;
        }

        PluginPackageInstallStore installed = new PluginPackageInstallStore(packageDirectory);
        if (!installed.verifyInstalled(current, descriptor)) return false;

        PluginPackagePreflightService.Result review =
                new PluginPackagePreflightService().inspectInstalledPackage(candidate, descriptor,
                        current, supportedCapabilities, hostApiVersion, trustStore);
        return review.structurallyValid && !review.admitted
                && "publisher-signature-valid-user-consent-required".equals(review.reason);
    }
}
