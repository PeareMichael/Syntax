package com.pearemichael.syntax;

import static org.junit.Assert.assertThrows;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.util.Locale;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

public final class BrowserUpdateInstallerTest {
    private File archive;
    private byte[] trustedBytes;
    private String trustedDigest;

    @Before public void setUp() throws Exception {
        archive = Files.createTempFile("syntax-retained-update", ".apk").toFile();
        trustedBytes = "verified update package bytes".getBytes(StandardCharsets.UTF_8);
        Files.write(archive.toPath(), trustedBytes);
        trustedDigest = sha256(trustedBytes);
    }

    @After public void tearDown() throws Exception {
        Files.deleteIfExists(archive.toPath());
    }

    @Test public void acceptsRetainedFileOnlyWhenItsDigestStillMatches() throws Exception {
        BrowserUpdateInstaller.verifyRetainedFileDigest(archive, trustedDigest);
    }

    @Test public void rejectsRetainedFileModifiedAfterInitialVerification() throws Exception {
        Files.write(archive.toPath(),
            "modified update package bytes".getBytes(StandardCharsets.UTF_8));
        assertThrows(GeneralSecurityException.class,
            () -> BrowserUpdateInstaller.verifyRetainedFileDigest(archive, trustedDigest));
    }

    @Test public void rejectsMalformedExpectedDigest() {
        assertThrows(GeneralSecurityException.class,
            () -> BrowserUpdateInstaller.verifyRetainedFileDigest(archive, "not-a-sha256"));
    }

    @Test public void rejectsMissingOrEmptyRetainedFiles() throws Exception {
        Files.deleteIfExists(archive.toPath());
        assertThrows(IOException.class,
            () -> BrowserUpdateInstaller.verifyRetainedFileDigest(archive, trustedDigest));
        Files.write(archive.toPath(), new byte[0]);
        assertThrows(IOException.class,
            () -> BrowserUpdateInstaller.verifyRetainedFileDigest(archive, trustedDigest));
    }

    private static String sha256(byte[] bytes) throws Exception {
        byte[] digest = MessageDigest.getInstance("SHA-256").digest(bytes);
        StringBuilder hex = new StringBuilder(64);
        for (byte value : digest) hex.append(String.format(Locale.US, "%02x", value & 0xff));
        return hex.toString();
    }
}
