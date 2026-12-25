package com.pearemichael.syntax.plugin.runtime;

import android.content.Context;
import android.os.Build;

import androidx.annotation.RequiresApi;
import androidx.javascriptengine.JavaScriptIsolate;
import androidx.javascriptengine.JavaScriptSandbox;

import java.nio.charset.StandardCharsets;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

/**
 * Dedicated-process JavaScript runtime for a single plugin session.
 *
 * This class deliberately exposes no Java object bridge, Android Context, file descriptor,
 * network client, WebView, or host service. Plugin-to-host requests must be returned as
 * syntax.plugin/1 JSON and passed through CapabilityBroker by trusted host code.
 */
public final class IsolatedJavaScriptPluginRuntime implements AutoCloseable {
    public static final int MAX_SOURCE_BYTES = 256 * 1024;
    public static final int MAX_RESULT_BYTES = 64 * 1024;
    public static final long DEFAULT_TIMEOUT_MS = 5_000L;
    private static final long CONNECT_TIMEOUT_MS = 10_000L;

    private JavaScriptSandbox sandbox;
    private JavaScriptIsolate isolate;
    private boolean closed;

    private IsolatedJavaScriptPluginRuntime(JavaScriptSandbox sandbox, JavaScriptIsolate isolate) {
        this.sandbox = sandbox;
        this.isolate = isolate;
    }

    @RequiresApi(Build.VERSION_CODES.Q)
    public static IsolatedJavaScriptPluginRuntime open(Context context)
            throws Exception {
        if (context == null) throw new IllegalArgumentException("Application context is required");
        if (!JavaScriptSandbox.isSupported()) {
            throw new UnsupportedOperationException("Android JavaScript sandbox is unavailable");
        }
        JavaScriptSandbox sandbox = JavaScriptSandbox.createDedicatedSandboxAsync(
            context.getApplicationContext()).get(CONNECT_TIMEOUT_MS, TimeUnit.MILLISECONDS);
        try {
            if (!sandbox.isFeatureSupported(JavaScriptSandbox.JS_FEATURE_ISOLATE_TERMINATION)) {
                throw new UnsupportedOperationException(
                    "Runtime does not support deterministic isolate termination");
            }
            JavaScriptIsolate isolate = sandbox.createIsolate();
            return new IsolatedJavaScriptPluginRuntime(sandbox, isolate);
        } catch (Exception failure) {
            sandbox.close();
            throw failure;
        }
    }

    /** Evaluate bounded source. Call from a worker thread, never the Android main thread. */
    public synchronized String evaluate(String source) throws Exception {
        return evaluate(source, DEFAULT_TIMEOUT_MS);
    }

    public synchronized String evaluate(String source, long timeoutMs) throws Exception {
        ensureOpen();
        if (source == null || source.getBytes(StandardCharsets.UTF_8).length > MAX_SOURCE_BYTES) {
            throw new IllegalArgumentException("Plugin source exceeds the size limit");
        }
        if (timeoutMs < 100L || timeoutMs > 30_000L) {
            throw new IllegalArgumentException("Invalid execution deadline");
        }
        try {
            String result = isolate.evaluateJavaScriptAsync(source).get(timeoutMs, TimeUnit.MILLISECONDS);
            if (result == null) result = "";
            if (result.getBytes(StandardCharsets.UTF_8).length > MAX_RESULT_BYTES) {
                terminateSandbox();
                throw new IllegalStateException("Plugin result exceeds the size limit");
            }
            return result;
        } catch (TimeoutException timeout) {
            // Closing a dedicated sandbox terminates the isolated process and pending evaluations.
            terminateSandbox();
            throw timeout;
        } catch (ExecutionException failure) {
            Throwable cause = failure.getCause();
            if (cause instanceof Exception) throw (Exception) cause;
            throw new IllegalStateException("Plugin execution failed", cause);
        } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
            terminateSandbox();
            throw interrupted;
        }
    }

    private void ensureOpen() {
        if (closed || sandbox == null || isolate == null) {
            throw new IllegalStateException("Plugin runtime is closed");
        }
    }

    private void terminateSandbox() {
        if (closed) return;
        closed = true;
        JavaScriptSandbox current = sandbox;
        isolate = null;
        sandbox = null;
        if (current != null) current.close();
    }

    @Override public synchronized void close() {
        terminateSandbox();
    }
}
