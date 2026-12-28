package com.pearemichael.syntax.plugin;

import android.content.Context;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;
import org.junit.Test;
import org.junit.runner.RunWith;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import static org.junit.Assert.*;

@RunWith(AndroidJUnit4.class)
public final class PluginHostHealthSummaryProviderTest {
    @Test public void summaryUsesOnlyTheFixedPrivacyFilteredProtocolV1Shape() {
        Context context = InstrumentationRegistry.getInstrumentation().getTargetContext();
        Map<String, Object> summary =
                new PluginHostHealthSummaryProvider(context).readSummary("example.plugin");
        assertEquals(new HashSet<>(Arrays.asList(
                "schemaVersion", "checkedAt", "overallStatus", "subsystems")), summary.keySet());
        assertEquals(1, summary.get("schemaVersion"));
        assertTrue(((String) summary.get("checkedAt"))
                .matches("\\d{4}-\\d{2}-\\d{2}T\\d{2}:\\d{2}:\\d{2}Z"));
        assertTrue(Arrays.asList("ok", "degraded", "unavailable", "unknown")
                .contains(summary.get("overallStatus")));
        List<Map<String, Object>> subsystems =
                (List<Map<String, Object>>) summary.get("subsystems");
        assertEquals(5, subsystems.size());
        Set<String> ids = new HashSet<>();
        for (Map<String, Object> item : subsystems) {
            assertEquals(new HashSet<>(Arrays.asList("id", "status")), item.keySet());
            ids.add((String) item.get("id"));
            assertTrue(Arrays.asList("ok", "degraded", "unavailable", "unknown")
                    .contains(item.get("status")));
        }
        assertEquals(new HashSet<>(Arrays.asList(
                "browser", "update", "plugin_runtime", "plugin_storage", "network")), ids);
    }
}
