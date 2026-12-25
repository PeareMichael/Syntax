package com.pearemichael.syntax.plugin.runtime;

import android.content.Context;
import android.os.Build;

import androidx.annotation.RequiresApi;

/** Production factory for the dedicated AndroidX JavaScript sandbox. */
public final class AndroidPluginRuntimeFactory implements PluginLifecycleManager.RuntimeFactory {
    private final Context applicationContext;

    public AndroidPluginRuntimeFactory(Context context) {
        if (context == null) throw new IllegalArgumentException("Context is required");
        applicationContext = context.getApplicationContext();
    }

    @Override public PluginLifecycleManager.Runtime open() throws Exception {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
            throw new UnsupportedOperationException(
                "Dedicated plugin sandbox requires Android 10 or newer");
        }
        return new RuntimeAdapter(openDedicated());
    }

    @RequiresApi(Build.VERSION_CODES.Q)
    private IsolatedJavaScriptPluginRuntime openDedicated() throws Exception {
        return IsolatedJavaScriptPluginRuntime.open(applicationContext);
    }

    private static final class RuntimeAdapter implements PluginLifecycleManager.Runtime {
        private final IsolatedJavaScriptPluginRuntime runtime;
        RuntimeAdapter(IsolatedJavaScriptPluginRuntime runtime) { this.runtime = runtime; }
        @Override public String evaluate(String source, long timeoutMs) throws Exception {
            return runtime.evaluate(source, timeoutMs);
        }
        @Override public void close() { runtime.close(); }
    }
}
