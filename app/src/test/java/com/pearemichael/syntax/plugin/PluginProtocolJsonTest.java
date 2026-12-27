package com.pearemichael.syntax.plugin;

import org.junit.Test;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.Map;
import static org.junit.Assert.*;

public final class PluginProtocolJsonTest {
    private static final String VALID = "{\"protocol\":\"syntax.plugin/1\",\"type\":\"request\",\"id\":\"r-1\",\"method\":\"storage.get\",\"params\":{\"key\":\"theme\"}}";

    @Test public void parsesExactProtocolV1Request() {
        PluginProtocolJson.Request request=PluginProtocolJson.parseRequest(VALID.getBytes(StandardCharsets.UTF_8));
        assertEquals("r-1",request.id);
        assertEquals("storage.get",request.method);
        assertEquals("theme",request.params.get("key"));
    }
    @Test public void rejectsDuplicateKeysAtEveryDepth() {
        reject(VALID.replace("\"id\":\"r-1\"","\"id\":\"r-1\",\"id\":\"r-2\""));
        reject(VALID.replace("\"key\":\"theme\"","\"key\":\"theme\",\"key\":\"other\""));
    }
    @Test public void rejectsUnknownAndMissingEnvelopeFields() {
        reject(VALID.replace("\"params\":{","\"pluginId\":\"attacker\",\"params\":{"));
        reject(VALID.replace(",\"type\":\"request\"",""));
    }
    @Test public void rejectsUnsupportedProtocolAndWrongType() {
        reject(VALID.replace("syntax.plugin/1","syntax.plugin/2"));
        reject(VALID.replace("\"request\"","\"event\""));
    }
    @Test public void rejectsMalformedUtf8AndOversizedMessages() {
        try { PluginProtocolJson.parseRequest(new byte[]{(byte)0xc3,(byte)0x28}); fail(); }
        catch(IllegalArgumentException expected) {}
        try { PluginProtocolJson.parseRequest(new byte[PluginProtocolJson.MAX_MESSAGE_BYTES+1]); fail(); }
        catch(IllegalArgumentException expected) {}
    }
    @Test public void rejectsTrailingDataAndInvalidSurrogates() {
        reject(VALID+" false");
        reject(VALID.replace("theme","\\uD800"));
    }
    @Test public void rejectsNonFiniteAndMalformedNumbers() {
        reject(VALID.replace("\"theme\"","1e999"));
        reject(VALID.replace("\"theme\"","01"));
    }
    @Test public void lifecycleEventsUseExactProtocolEnvelope() {
        Map<String,Object> params=Collections.<String,Object>singletonMap("reason","host_shutdown");
        String event=PluginProtocolJson.encodeEvent("lifecycle.stop",params);
        assertTrue(event.contains("\"protocol\":\"syntax.plugin/1\""));
        assertTrue(event.contains("\"type\":\"event\""));
        assertTrue(event.contains("\"event\":\"lifecycle.stop\""));
        try { PluginProtocolJson.encodeEvent("lifecycle.unknown",params); fail(); }
        catch(IllegalArgumentException expected) {}
    }
    @Test public void rejectsNestingBeyondTheProtocolDepthLimit() {
        StringBuilder value = new StringBuilder();
        for (int i = 0; i < 18; i++) value.append("{\"x\":");
        value.append("0");
        for (int i = 0; i < 18; i++) value.append("}");
        reject("{\"protocol\":\"syntax.plugin/1\",\"type\":\"request\","
                + "\"id\":\"r-depth\",\"method\":\"storage.put\","
                + "\"params\":{\"key\":\"x\",\"value\":" + value + "}}");
    }

    @Test public void rejectsArraysBeyondTheProtocolMemberLimit() {
        StringBuilder values = new StringBuilder("[");
        for (int i = 0; i < 257; i++) {
            if (i > 0) values.append(',');
            values.append('0');
        }
        values.append(']');
        reject("{\"protocol\":\"syntax.plugin/1\",\"type\":\"request\","
                + "\"id\":\"r-array\",\"method\":\"storage.put\","
                + "\"params\":{\"key\":\"x\",\"value\":" + values + "}}");
    }


    @Test public void rejectsOversizedLifecycleEventBeforeTransportWrite() {
        StringBuilder payload = new StringBuilder(PluginProtocolJson.MAX_MESSAGE_BYTES + 1);
        for (int i = 0; i <= PluginProtocolJson.MAX_MESSAGE_BYTES; i++) payload.append('x');
        try {
            PluginProtocolJson.encodeEvent("lifecycle.start",
                    Collections.<String,Object>singletonMap("payload", payload.toString()));
            fail("accepted an event larger than the protocol message ceiling");
        } catch (IllegalArgumentException expected) {}
    }

    @Test public void rejectsLifecycleEventsBeyondDepthAndMemberBounds() {
        Map<String,Object> nested = Collections.<String,Object>singletonMap("leaf", "x");
        for (int i = 0; i < 17; i++) {
            nested = Collections.<String,Object>singletonMap("child", nested);
        }
        try {
            PluginProtocolJson.encodeEvent("lifecycle.start",
                    Collections.<String,Object>singletonMap("nested", nested));
            fail("accepted an event beyond the nesting ceiling");
        } catch (IllegalArgumentException expected) {}

        java.util.List<Object> values = new java.util.ArrayList<>();
        for (int i = 0; i < 257; i++) values.add(i);
        try {
            PluginProtocolJson.encodeEvent("lifecycle.start",
                    Collections.<String,Object>singletonMap("values", values));
            fail("accepted an event beyond the member ceiling");
        } catch (IllegalArgumentException expected) {}
    }

    private static void reject(String value) {
        try { PluginProtocolJson.parseRequest(value.getBytes(StandardCharsets.UTF_8)); fail("accepted invalid request"); }
        catch(IllegalArgumentException expected) {}
    }
}
