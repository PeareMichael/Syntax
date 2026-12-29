package com.pearemichael.syntax.plugin;

import android.app.Activity;
import android.app.AlertDialog;
import android.os.Looper;

import java.io.IOException;
import java.lang.ref.WeakReference;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

/** Renders protocol-v1 plain-text panels using native host UI only. */
public final class PluginHostPanelPresenter implements PluginHostOperationRegistry.PanelPresenter {
    private final WeakReference<Activity> activity;

    public PluginHostPanelPresenter(Activity activity) {
        if (activity == null) throw new IllegalArgumentException("activity required");
        this.activity = new WeakReference<>(activity);
    }

    @Override public String present(String pluginId, String title, String body, String severity)
            throws Exception {
        return present(pluginId, title, body, severity, null);
    }

    @Override public String present(String pluginId, String title, String body, String severity,
            PluginHostOperationBroker.Cancellation cancellation) throws Exception {
        if (pluginId == null || title == null || body == null || severity == null
                || !java.util.Arrays.asList("info", "success", "warning", "error").contains(severity)) {
            throw new IOException("Invalid host panel request");
        }
        Activity host = activity.get();
        if (host == null || host.isFinishing() || host.isDestroyed()) {
            throw new IOException("PMS panel host is unavailable");
        }
        PluginHostPanelRequestGate gate = new PluginHostPanelRequestGate(cancellation);
        String panelId = "p-" + UUID.randomUUID().toString();
        CountDownLatch displayed = new CountDownLatch(1);
        AtomicReference<RuntimeException> failure = new AtomicReference<>();
        Runnable render = () -> {
            try {
                if (!gate.isActive()) return;
                Activity current = activity.get();
                if (current == null || current.isFinishing() || current.isDestroyed()
                        || !gate.isActive()) {
                    throw new IllegalStateException("PMS panel host is no longer active");
                }
                String heading = "SYNTAX · " + pluginId + " · "
                        + severity.toUpperCase(java.util.Locale.ROOT) + " · " + title;
                AlertDialog dialog = new AlertDialog.Builder(current)
                        .setTitle(heading)
                        .setMessage(body)
                        .setPositiveButton("Close", null)
                        .create();
                // The UI thread may have been queued while the plugin request timed out or its
                // session closed. Recheck immediately before the only visible side effect.
                if (gate.isActive()) dialog.show();
            } catch (RuntimeException error) {
                failure.set(error);
            } finally {
                displayed.countDown();
            }
        };
        if (Looper.myLooper() == Looper.getMainLooper()) render.run();
        else {
            host.runOnUiThread(render);
            if (!displayed.await(5, TimeUnit.SECONDS)) {
                gate.invalidate();
                throw new IOException("PMS panel presentation timed out");
            }
        }
        if (failure.get() != null) throw new IOException("PMS panel could not be displayed");
        if (!gate.isActive()) throw new IOException("PMS panel request was cancelled");
        return panelId;
    }
}
