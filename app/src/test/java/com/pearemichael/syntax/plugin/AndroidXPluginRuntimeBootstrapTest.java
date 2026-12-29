package com.pearemichael.syntax.plugin;

import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Regression coverage for the production JavaScript host-bridge bootstrap source. */
public final class AndroidXPluginRuntimeBootstrapTest {
    @Test
    public void bootstrapEventHandlerHasBalancedFunctionClosures() throws Exception {
        Field field = AndroidXPluginRuntime.class.getDeclaredField("BOOTSTRAP");
        field.setAccessible(true);
        String bootstrap = (String) field.get(null);

        assertTrue(bootstrap.startsWith("(async function(){"));
        assertTrue(bootstrap.endsWith("})();"));
        assertTrue(bootstrap.contains("android.getNamedPort('syntaxPluginHostV1')"));
        assertTrue(bootstrap.contains("events.set(event,handler)"));
        assertTrue(bootstrap.contains("p.onmessage=e=>"));
        assertTrue("The on() callback and frozen host object must both close before descriptor fields",
                bootstrap.contains("catch(_){ }}}}}),writable:false"));
    }
}
