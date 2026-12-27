package com.pearemichael.syntax.plugin;

import org.junit.Test;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import static org.junit.Assert.*;

public final class PluginProtocolJsonTest {
    @Test public void parsesOnlyExactRequestEnvelope() {
        PluginProtocolJson.Request r=PluginProtocolJson.parseRequest(
                "{\"id\":\"r-1\",\"method\":\"storage.get\",\"params\":{\"key\":\"theme\"}}"
                .getBytes(StandardCharsets.UTF_8));
        assertEquals("r-1",r.id);assertEquals("storage.get",r.method);
        assertEquals("theme",r.params.get("key"));
    }
    @Test public void rejectsDuplicateKeysAtEveryDepth() {
        reject("{\"id\":\"a\",\"id\":\"b\",\"method\":\"storage.get\",\"params\":{}}");
        reject("{\"id\":\"a\",\"method\":\"storage.get\",\"params\":{\"key\":\"a\",\"key\":\"b\"}}");
    }
    @Test public void rejectsUnknownEnvelopeFieldsAndMissingFields() {
        reject("{\"id\":\"a\",\"method\":\"storage.get\",\"params\":{},\"pluginId\":\"evil\"}");
        reject("{\"id\":\"a\",\"method\":\"storage.get\"}");
    }
    @Test public void rejectsMalformedUtf8AndOversizedMessages() {
        try{PluginProtocolJson.parseRequest(new byte[]{(byte)0xc3,(byte)0x28});fail();}
        catch(IllegalArgumentException expected){}
        try{PluginProtocolJson.parseRequest(new byte[PluginProtocolJson.MAX_MESSAGE_BYTES+1]);fail();}
        catch(IllegalArgumentException expected){}
    }
    @Test public void rejectsTrailingDataAndInvalidSurrogates() {
        reject("{\"id\":\"a\",\"method\":\"storage.get\",\"params\":{}} false");
        reject("{\"id\":\"a\",\"method\":\"storage.get\",\"params\":{\"key\":\"\\uD800\"}}");
    }
    @Test public void rejectsNonFiniteAndInvalidNumbers() {
        reject("{\"id\":\"a\",\"method\":\"storage.put\",\"params\":{\"key\":\"x\",\"value\":1e999}}");
        reject("{\"id\":\"a\",\"method\":\"storage.put\",\"params\":{\"key\":\"x\",\"value\":01}}");
    }
    @Test public void rejectsWrongProtocolAndMessageType() {
        reject("{\"protocol\":\"syntax.plugin/2\",\"type\":\"request\",\"id\":\"a\",\"method\":\"storage.get\",\"params\":{}}");
        reject("{\"protocol\":\"syntax.plugin/1\",\"type\":\"event\",\"id\":\"a\",\"method\":\"storage.get\",\"params\":{}}");
    }
    private static void reject(String value){
        try{PluginProtocolJson.parseRequest(value.getBytes(StandardCharsets.UTF_8));fail("accepted invalid JSON");}
        catch(IllegalArgumentException expected){}
    }
}
