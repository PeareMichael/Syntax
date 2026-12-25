package com.pearemichael.syntax;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import android.content.Context;

import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import com.pearemichael.syntax.plugin.LocalPluginPermissionStore;
import com.pearemichael.syntax.plugin.LocalPluginRepository;
import com.pearemichael.syntax.plugin.PluginPermissionManager;
import com.pearemichael.syntax.plugin.PluginRecord;

import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.Collections;

/** Exercises the real app-private PMS permission stores on Android; no plugin code is run. */
@RunWith(AndroidJUnit4.class)
public final class PluginPermissionManagerTest {
    @Test public void explicitGrantDenyAndRevokePersistOnAndroid() throws Exception {
        Context context = InstrumentationRegistry.getInstrumentation().getTargetContext();
        String id = "syntax.instrumentation.permissiontest";
        LocalPluginRepository repository = new LocalPluginRepository(context);
        LocalPluginPermissionStore store = new LocalPluginPermissionStore(context.getFilesDir());
        PluginPermissionManager manager = new PluginPermissionManager(repository, store);

        // Isolate this test from an interrupted prior instrumentation run.
        store.removeAll(id);
        repository.remove(id);
        repository.put(new PluginRecord(id, "com.pearemichael.syntax.permissiontest",
            "Permission Store Instrumentation Test", "1.0.0",
            "Temporary metadata for Android permission-store validation.",
            "SYNTAX instrumentation", Collections.singletonList("tabs.read"),
            PluginRecord.State.INSTALLED_DISABLED));

        try {
            assertFalse("Undecided capabilities must be denied by default",
                manager.isGranted(id, "tabs.read"));
            assertThrows("Undeclared capabilities cannot be granted",
                IllegalArgumentException.class,
                () -> manager.recordExplicitDecision(id, "history.read", true));

            manager.recordExplicitDecision(id, "tabs.read", true);
            assertTrue("An explicit grant should be persisted",
                new PluginPermissionManager(repository,
                    new LocalPluginPermissionStore(context.getFilesDir()))
                    .isGranted(id, "tabs.read"));
            assertNotNull("The explicit decision should be auditable",
                store.get(id, "tabs.read"));

            manager.recordExplicitDecision(id, "tabs.read", false);
            assertFalse("An explicit denial must override a prior grant",
                manager.isGranted(id, "tabs.read"));

            assertTrue("Revocation should remove the explicit decision",
                manager.revoke(id, "tabs.read"));
            assertFalse("Revocation returns the capability to deny-by-default",
                manager.isGranted(id, "tabs.read"));
        } finally {
            store.removeAll(id);
            repository.remove(id);
        }
    }
}
