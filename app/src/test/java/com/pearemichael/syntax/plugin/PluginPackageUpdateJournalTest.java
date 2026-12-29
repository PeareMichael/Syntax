package com.pearemichael.syntax.plugin;

import static org.junit.Assert.*;

import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;
import org.json.JSONObject;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.Collections;

public final class PluginPackageUpdateJournalTest {
    @Rule public TemporaryFolder temporary = new TemporaryFolder();

    private static PluginRecord record(String version) {
        return new PluginRecord("com.example.plugin", "org.example.plugin", "Example Plugin",
                version, "description", "1.0.0", Collections.singletonList("storage.private"),
                PluginRecord.State.INSTALLED_DISABLED);
    }

    private static PluginPackageDescriptor descriptor(String version, String digest) {
        return new PluginPackageDescriptor("com.example.plugin", "org.example.plugin",
                version, digest, 128L);
    }

    private static final String OLD_HASH = "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa";
    private static final String NEW_HASH = "bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb";
    private static final String REVIEW_ID = "00000000-0000-0000-0000-000000000001";

    @Test public void persistsBothVersionsAndEveryCrashRecoveryBoundary() throws Exception {
        File directory = new File(temporary.newFolder("update-journal"), "updates");
        PluginPackageUpdateJournal journal = new PluginPackageUpdateJournal(directory);
        PluginPackageUpdateJournal.Transaction created = journal.begin(record("1.0.0"),
                descriptor("1.0.0", OLD_HASH), record("1.1.0"),
                descriptor("1.1.0", NEW_HASH), REVIEW_ID);

        assertEquals(PluginPackageUpdateJournal.State.PREPARED, created.state);
        PluginPackageUpdateJournal reopened = new PluginPackageUpdateJournal(directory);
        PluginPackageUpdateJournal.Transaction recovered = reopened.get(created.id);
        assertEquals("1.0.0", recovered.previousRecord.version);
        assertEquals(OLD_HASH, recovered.previousPackage.sha256);
        assertEquals("1.1.0", recovered.candidateRecord.version);
        assertEquals(NEW_HASH, recovered.candidatePackage.sha256);
        assertEquals(REVIEW_ID, recovered.reviewTransactionId);

        assertEquals(PluginPackageUpdateJournal.State.CANDIDATE_STORED,
                reopened.advance(created.id, PluginPackageUpdateJournal.State.PREPARED,
                        PluginPackageUpdateJournal.State.CANDIDATE_STORED).state);
        assertEquals(PluginPackageUpdateJournal.State.PERMISSIONS_CLEARED,
                reopened.advance(created.id, PluginPackageUpdateJournal.State.CANDIDATE_STORED,
                        PluginPackageUpdateJournal.State.PERMISSIONS_CLEARED).state);
        assertEquals(PluginPackageUpdateJournal.State.METADATA_SWITCHED,
                reopened.advance(created.id, PluginPackageUpdateJournal.State.PERMISSIONS_CLEARED,
                        PluginPackageUpdateJournal.State.METADATA_SWITCHED).state);
        assertEquals(PluginPackageUpdateJournal.State.COMPLETED,
                reopened.advance(created.id, PluginPackageUpdateJournal.State.METADATA_SWITCHED,
                        PluginPackageUpdateJournal.State.COMPLETED).state);
        assertEquals(1, reopened.list().size());
    }

    @Test public void roundTripsInvalidatedCapabilitiesAndSupportsLegacyAbsentField() throws Exception {
        File directory = new File(temporary.newFolder("update-journal-invalidation"), "updates");
        PluginPackageUpdateJournal journal = new PluginPackageUpdateJournal(directory);
        PluginRecord previous = record("1.0.0").withInvalidatedCapability("storage.private");
        PluginPackageUpdateJournal.Transaction tx = journal.begin(previous, descriptor("1.0.0", OLD_HASH),
                record("1.1.0"), descriptor("1.1.0", NEW_HASH), REVIEW_ID);
        assertEquals(Collections.singletonList("storage.private"),
                new PluginPackageUpdateJournal(directory).get(tx.id).previousRecord.invalidatedCapabilities);
        File recordFile = new File(directory, "syntax-plugin-update-" + tx.id + ".json");
        JSONObject legacy = new JSONObject(new String(Files.readAllBytes(recordFile.toPath()), StandardCharsets.UTF_8));
        legacy.getJSONObject("previousRecord").remove("invalidatedCapabilities");
        legacy.getJSONObject("candidateRecord").remove("invalidatedCapabilities");
        Files.write(recordFile.toPath(), legacy.toString().getBytes(StandardCharsets.UTF_8));
        assertTrue("Legacy records without the marker field remain readable",
                new PluginPackageUpdateJournal(directory).get(tx.id).previousRecord.invalidatedCapabilities.isEmpty());
    }

    @Test public void rejectsMalformedPresentInvalidationMarkerValues() throws Exception {
        Object[] malformedValues = new Object[] { "storage.private", JSONObject.NULL,
                new JSONObject().put("capability", "storage.private"), new org.json.JSONArray().put(7) };
        for (int caseIndex = 0; caseIndex < malformedValues.length; caseIndex++) {
            Object malformed = malformedValues[caseIndex];
            File directory = new File(temporary.newFolder("bad-update-marker-" + caseIndex), "updates");
            PluginPackageUpdateJournal journal = new PluginPackageUpdateJournal(directory);
            PluginPackageUpdateJournal.Transaction tx = journal.begin(record("1.0.0"),
                    descriptor("1.0.0", OLD_HASH), record("1.1.0"), descriptor("1.1.0", NEW_HASH), REVIEW_ID);
            File recordFile = new File(directory, "syntax-plugin-update-" + tx.id + ".json");
            JSONObject root = new JSONObject(new String(Files.readAllBytes(recordFile.toPath()), StandardCharsets.UTF_8));
            root.getJSONObject("previousRecord").put("invalidatedCapabilities", malformed);
            Files.write(recordFile.toPath(), root.toString().getBytes(StandardCharsets.UTF_8));
            try { journal.get(tx.id); fail("Malformed marker must fail closed: " + malformed); }
            catch (java.io.IOException expected) { assertTrue(expected.getMessage().contains("corrupt")); }
        }
    }

    @Test public void rollbackCanBeRequestedFromEveryCommittedUpdatePhase() throws Exception {
        for (PluginPackageUpdateJournal.State phase : new PluginPackageUpdateJournal.State[] {
                PluginPackageUpdateJournal.State.PREPARED,
                PluginPackageUpdateJournal.State.CANDIDATE_STORED,
                PluginPackageUpdateJournal.State.PERMISSIONS_CLEARED,
                PluginPackageUpdateJournal.State.METADATA_SWITCHED,
                PluginPackageUpdateJournal.State.COMPLETED }) {
            File directory = new File(temporary.newFolder("rollback-" + phase), "updates");
            PluginPackageUpdateJournal journal = new PluginPackageUpdateJournal(directory);
            PluginPackageUpdateJournal.Transaction tx = journal.begin(record("1.0.0"),
                    descriptor("1.0.0", OLD_HASH), record("1.1.0"),
                    descriptor("1.1.0", NEW_HASH), REVIEW_ID);
            PluginPackageUpdateJournal.State current = PluginPackageUpdateJournal.State.PREPARED;
            if (phase != current) {
                for (PluginPackageUpdateJournal.State next : new PluginPackageUpdateJournal.State[] {
                        PluginPackageUpdateJournal.State.CANDIDATE_STORED,
                        PluginPackageUpdateJournal.State.PERMISSIONS_CLEARED,
                        PluginPackageUpdateJournal.State.METADATA_SWITCHED,
                        PluginPackageUpdateJournal.State.COMPLETED }) {
                    if (next.ordinal() > phase.ordinal()) break;
                    journal.advance(tx.id, current, next);
                    current = next;
                }
            }
            assertEquals(PluginPackageUpdateJournal.State.ROLLBACK_PENDING,
                    journal.advance(tx.id, phase, PluginPackageUpdateJournal.State.ROLLBACK_PENDING).state);
            assertEquals(PluginPackageUpdateJournal.State.ROLLED_BACK,
                    journal.advance(tx.id, PluginPackageUpdateJournal.State.ROLLBACK_PENDING,
                            PluginPackageUpdateJournal.State.ROLLED_BACK).state);
        }
    }

    @Test public void refusesConflictingOrSkippedStateTransitions() throws Exception {
        File directory = new File(temporary.newFolder("invalid-update-transition"), "updates");
        PluginPackageUpdateJournal journal = new PluginPackageUpdateJournal(directory);
        PluginPackageUpdateJournal.Transaction tx = journal.begin(record("1.0.0"),
                descriptor("1.0.0", OLD_HASH), record("1.1.0"),
                descriptor("1.1.0", NEW_HASH), REVIEW_ID);
        try {
            journal.advance(tx.id, PluginPackageUpdateJournal.State.PREPARED,
                    PluginPackageUpdateJournal.State.COMPLETED);
            fail("Skipped durability phases must be rejected");
        } catch (IllegalArgumentException expected) {
            assertTrue(expected.getMessage().contains("transition"));
        }
        try {
            journal.advance(tx.id, PluginPackageUpdateJournal.State.CANDIDATE_STORED,
                    PluginPackageUpdateJournal.State.PERMISSIONS_CLEARED);
            fail("Stale expected state must be rejected");
        } catch (java.io.IOException expected) {
            assertTrue(expected.getMessage().contains("conflict"));
        }
        assertEquals(PluginPackageUpdateJournal.State.PREPARED, journal.get(tx.id).state);
    }

    @Test public void oneAdmissionReviewCannotBeBoundToMultipleUpdateRecords() throws Exception {
        File directory = new File(temporary.newFolder("duplicate-update-review"), "updates");
        PluginPackageUpdateJournal journal = new PluginPackageUpdateJournal(directory);
        PluginPackageUpdateJournal.Transaction tx = journal.begin(record("1.0.0"),
                descriptor("1.0.0", OLD_HASH), record("1.1.0"),
                descriptor("1.1.0", NEW_HASH), REVIEW_ID);
        journal.advance(tx.id, PluginPackageUpdateJournal.State.PREPARED,
                PluginPackageUpdateJournal.State.ROLLBACK_PENDING);
        journal.advance(tx.id, PluginPackageUpdateJournal.State.ROLLBACK_PENDING,
                PluginPackageUpdateJournal.State.ROLLED_BACK);
        try {
            journal.begin(record("1.0.0"), descriptor("1.0.0", OLD_HASH),
                    record("1.2.0"), descriptor("1.2.0",
                            "cccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccc"),
                    REVIEW_ID);
            fail("A review transaction must never bind to more than one update journal");
        } catch (java.io.IOException expected) {
            assertTrue(expected.getMessage().contains("already bound"));
        }
        assertEquals(1, journal.list().size());
    }

    @Test public void corruptAndLinkedRecordsFailClosed() throws Exception {
        File directory = new File(temporary.newFolder("invalid-update-journal"), "updates");
        PluginPackageUpdateJournal journal = new PluginPackageUpdateJournal(directory);
        PluginPackageUpdateJournal.Transaction tx = journal.begin(record("1.0.0"),
                descriptor("1.0.0", OLD_HASH), record("1.1.0"),
                descriptor("1.1.0", NEW_HASH), REVIEW_ID);
        File recordFile = new File(directory, "syntax-plugin-update-" + tx.id + ".json");
        byte[] valid = Files.readAllBytes(recordFile.toPath());
        Files.write(recordFile.toPath(), "{broken".getBytes(StandardCharsets.UTF_8));
        try {
            journal.get(tx.id);
            fail("Corrupt update journal must fail closed");
        } catch (java.io.IOException expected) {
            assertTrue(expected.getMessage().contains("corrupt"));
        }
        Files.write(recordFile.toPath(), valid);
        File target = new File(directory, "outside.json");
        Files.move(recordFile.toPath(), target.toPath());
        Files.createSymbolicLink(recordFile.toPath(), target.toPath());
        try {
            journal.get(tx.id);
            fail("Linked update journal must fail closed");
        } catch (java.io.IOException expected) {
            assertTrue(expected.getMessage().contains("unavailable"));
        }
        assertTrue(Files.isSymbolicLink(recordFile.toPath()));
    }

    @Test public void rejectsMismatchedPackageSnapshotsAndActivePendingUpdate() throws Exception {
        File directory = new File(temporary.newFolder("mismatched-update-journal"), "updates");
        PluginPackageUpdateJournal journal = new PluginPackageUpdateJournal(directory);
        try {
            journal.begin(record("1.0.0"), descriptor("1.0.0", OLD_HASH),
                    record("1.1.0"), descriptor("1.2.0", NEW_HASH), REVIEW_ID);
            fail("Candidate metadata and package version must match exactly");
        } catch (java.io.IOException expected) {
            assertTrue(expected.getMessage().contains("evidence"));
        }
        PluginPackageUpdateJournal.Transaction tx = journal.begin(record("1.0.0"),
                descriptor("1.0.0", OLD_HASH), record("1.1.0"),
                descriptor("1.1.0", NEW_HASH), REVIEW_ID);
        try {
            journal.begin(record("1.0.0"), descriptor("1.0.0", OLD_HASH),
                    record("1.2.0"), descriptor("1.2.0", "cccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccc"),
                    "00000000-0000-0000-0000-000000000002");
            fail("A second active update for one plugin must be rejected");
        } catch (java.io.IOException expected) {
            assertTrue(expected.getMessage().contains("pending"));
        }
        assertEquals(PluginPackageUpdateJournal.State.PREPARED, journal.get(tx.id).state);
    }
    @Test public void unfinishedUpdateBlocksUninstallAndCompletedHistoryCanBeCleared() throws Exception {
        File directory = new File(temporary.newFolder("uninstall-history"), "updates");
        PluginPackageUpdateJournal journal = new PluginPackageUpdateJournal(directory);
        PluginPackageUpdateJournal.Transaction tx = journal.begin(record("1.0.0"),
                descriptor("1.0.0", OLD_HASH), record("1.1.0"),
                descriptor("1.1.0", NEW_HASH), REVIEW_ID);

        try {
            journal.assertNoPendingForPlugin("com.example.plugin");
            fail("Unfinished update must block uninstall");
        } catch (java.io.IOException expected) {
            assertTrue(expected.getMessage().contains("unfinished"));
        }
        try {
            journal.removeCompletedForPlugin("com.example.plugin");
            fail("Unfinished update history must not be removed");
        } catch (java.io.IOException expected) {
            assertTrue(expected.getMessage().contains("unfinished"));
        }
        assertEquals(1, journal.list().size());

        journal.advance(tx.id, PluginPackageUpdateJournal.State.PREPARED,
                PluginPackageUpdateJournal.State.CANDIDATE_STORED);
        journal.advance(tx.id, PluginPackageUpdateJournal.State.CANDIDATE_STORED,
                PluginPackageUpdateJournal.State.PERMISSIONS_CLEARED);
        journal.advance(tx.id, PluginPackageUpdateJournal.State.PERMISSIONS_CLEARED,
                PluginPackageUpdateJournal.State.METADATA_SWITCHED);
        journal.advance(tx.id, PluginPackageUpdateJournal.State.METADATA_SWITCHED,
                PluginPackageUpdateJournal.State.COMPLETED);

        journal.assertNoPendingForPlugin("com.example.plugin");
        assertEquals(1, journal.removeCompletedForPlugin("com.example.plugin"));
        assertTrue(journal.list().isEmpty());
    }

}
