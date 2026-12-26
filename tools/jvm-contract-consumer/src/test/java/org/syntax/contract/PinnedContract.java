package org.syntax.contract;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.Map;
import java.util.LinkedHashMap;

final class PinnedContract {
    static final String PIN = "d2ad1276fc4633f06011c1a1e254c1870d80bc8d";
    static final Map<String, String> BLOBS = Map.of(
        "contracts/host-contract.json", "c51570073d5c203ca487093b20516d99e6742e97",
        "contracts/plugin-capabilities.json", "e19afc4901904523f428f039ab697fdc62e4c095",
        "contracts/fixtures/fixture-set.json", "6cd090451842b570551f11acedbfa0e1605712de",
        "schemas/plugin-protocol.schema.json", "08988e57d58188472b9187315e78401aa0d803e0",
        "schemas/plugin-capability-catalogue.schema.json", "304502f5aecf701f39c58439dfda49576a1b7a7c"
    );
    static final ObjectMapper JSON = new ObjectMapper();
    private static final Path ROOT = findGitRoot();

    private PinnedContract() {}

    static Path root() { return ROOT; }

    private static Path findGitRoot() {
        Path p = Path.of(System.getProperty("user.dir")).toAbsolutePath();
        while (p != null) {
            if (p.resolve(".git").toFile().exists()) return p;
            p = p.getParent();
        }
        throw new IllegalStateException("Run Maven from a full Git checkout; .git directory not found");
    }

    static byte[] git(String... args) {
        try {
            var command = new java.util.ArrayList<String>();
            command.add("git"); command.add("-C"); command.add(ROOT.toString());
            command.addAll(java.util.List.of(args));
            Process process = new ProcessBuilder(command).redirectErrorStream(true).start();
            byte[] output = process.getInputStream().readAllBytes();
            int exit = process.waitFor();
            if (exit != 0) throw new IllegalStateException("git " + String.join(" ", args) + " failed: " + new String(output, StandardCharsets.UTF_8));
            return output;
        } catch (IOException e) {
            throw new IllegalStateException("Git executable is required to read the immutable contract snapshot", e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Interrupted while reading pinned Git object", e);
        }
    }

    static String text(String path) {
        return new String(git("show", PIN + ":" + path), StandardCharsets.UTF_8);
    }

    static JsonNode json(String path) {
        try { return JSON.readTree(text(path)); }
        catch (IOException e) { throw new IllegalStateException("Invalid JSON in pinned artifact " + path, e); }
    }

    static Map<String, String> verifyPins() {
        Map<String, String> observed = new LinkedHashMap<>();
        git("cat-file", "-e", PIN + "^{commit}");
        for (var entry : BLOBS.entrySet()) {
            String actual = new String(git("rev-parse", PIN + ":" + entry.getKey()), StandardCharsets.UTF_8).trim();
            if (!entry.getValue().equals(actual)) {
                throw new IllegalStateException("Immutable blob pin mismatch for " + entry.getKey()
                    + ": expected " + entry.getValue() + ", got " + actual);
            }
            observed.put(entry.getKey(), actual);
        }
        return observed;
    }
}
