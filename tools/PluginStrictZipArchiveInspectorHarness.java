package com.pearemichael.syntax.plugin;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.security.MessageDigest;
import java.util.HashMap;
import java.util.Map;

public final class PluginStrictZipArchiveInspectorHarness {
    public static void main(String[] args) throws Exception {
        if (args.length != 2) throw new IllegalArgumentException("archive and payload paths are required");
        byte[] payload = Files.readAllBytes(Paths.get(args[1]));
        byte[] digest = MessageDigest.getInstance("SHA-256").digest(payload);
        StringBuilder hex = new StringBuilder(64);
        for (byte value : digest) hex.append(String.format("%02x", value & 255));

        Map<String, PluginStrictZipArchiveInspector.ExpectedFile> expected = new HashMap<>();
        expected.put("plugin/main.js",
                new PluginStrictZipArchiveInspector.ExpectedFile(payload.length, hex.toString()));
        PluginStrictZipArchiveInspector.Result result =
                PluginStrictZipArchiveInspector.inspect(new File(args[0]), expected);
        if (!result.valid) {
            System.err.println("FAIL: strict ZIP inspector rejected package: " + result.reason);
            System.exit(1);
        }
        System.out.println("PASS: strict ZIP inspector accepted package structure and payload inventory");
    }
}
