package com.pearemichael.syntax;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;

public final class BrowserUpdateInstallerCacheDirectoryTest {
    @Rule public final TemporaryFolder temporary = new TemporaryFolder();

    @Test
    public void acceptsOnlyTheExpectedVerifiedUpdatesDirectory() throws Exception {
        File cache = temporary.newFolder("cache");
        File expected = new File(cache, "verified-updates");
        assertTrue(expected.mkdir());

        assertTrue(BrowserUpdateInstaller.isExpectedVerifiedUpdateDirectory(cache, expected));
    }

    @Test
    public void rejectsVerifiedUpdatesDirectoryRedirectedBySymlink() throws Exception {
        File cache = temporary.newFolder("cache");
        File external = temporary.newFolder("external");
        Path redirected = new File(cache, "verified-updates").toPath();
        Files.createSymbolicLink(redirected, external.toPath());

        assertFalse(BrowserUpdateInstaller.isExpectedVerifiedUpdateDirectory(
                cache, redirected.toFile()));
    }

    @Test
    public void rejectsAnUnrelatedDirectoryEvenWhenItIsNotASymlink() throws Exception {
        File cache = temporary.newFolder("cache");
        File unrelated = temporary.newFolder("unrelated");

        assertFalse(BrowserUpdateInstaller.isExpectedVerifiedUpdateDirectory(cache, unrelated));
        assertFalse(BrowserUpdateInstaller.isExpectedVerifiedUpdateDirectory(cache, null));
        assertFalse(BrowserUpdateInstaller.isExpectedVerifiedUpdateDirectory(null, unrelated));
    }
}
