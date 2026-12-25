package com.pearemichael.syntax;

import android.app.Activity;
import android.app.AlertDialog;
import android.graphics.Color;
import android.os.Bundle;
import android.os.Build;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import com.pearemichael.syntax.plugin.LocalPluginRepository;
import com.pearemichael.syntax.plugin.PluginRecord;

import java.io.IOException;
import java.util.List;

/** Built-in metadata manager. It does not load, execute or install plugin code. */
public final class PluginManagementActivity extends Activity {
    private static final int BACKGROUND = Color.BLACK;
    private static final int GREEN = Color.rgb(57, 255, 20);
    private static final int MUTED_GREEN = Color.rgb(145, 190, 140);
    private LinearLayout content;
    private TextView status;

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        if (Build.VERSION.SDK_INT >= 35) {
            getWindow().setStatusBarColor(Color.TRANSPARENT);
            getWindow().setNavigationBarColor(Color.TRANSPARENT);
        } else {
            getWindow().setStatusBarColor(BACKGROUND);
            getWindow().setNavigationBarColor(BACKGROUND);
        }
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(16), dp(12), dp(16), dp(12));
        root.setBackgroundColor(BACKGROUND);
        if (Build.VERSION.SDK_INT >= 30) {
            getWindow().setDecorFitsSystemWindows(false);
            getWindow().setStatusBarContrastEnforced(false);
            getWindow().setNavigationBarContrastEnforced(false);
            root.setOnApplyWindowInsetsListener((view, insets) -> {
                android.graphics.Insets safe = insets.getInsets(
                    android.view.WindowInsets.Type.systemBars()
                        | android.view.WindowInsets.Type.displayCutout());
                view.setPadding(dp(16) + safe.left, dp(12) + safe.top,
                    dp(16) + safe.right, dp(12) + safe.bottom);
                return insets;
            });
        }

        TextView title = text("PLUGIN MANAGEMENT", 21, GREEN);
        title.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
        root.addView(title, new LinearLayout.LayoutParams(-1, dp(48)));

        TextView subtitle = text("Installed and known plugin records", 13, MUTED_GREEN);
        root.addView(subtitle, new LinearLayout.LayoutParams(-1, dp(30)));

        status = text("", 13, MUTED_GREEN);
        root.addView(status, new LinearLayout.LayoutParams(-1, dp(34)));

        Button simulate = button("Simulate package flow · TEST ONLY");
        simulate.setOnClickListener(view -> new AlertDialog.Builder(this)
            .setTitle("Run test-only plugin simulation?")
            .setMessage("This uses a fake adapter and sample metadata only. It does not download, verify, extract, install or execute plugin code.")
            .setNegativeButton("Cancel", null)
            .setPositiveButton("Run simulation", (dialog, which) -> runSimulatedInstall())
            .show());
        root.addView(simulate, new LinearLayout.LayoutParams(-1, dp(48)));

        ScrollView scroll = new ScrollView(this);
        content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        scroll.addView(content);
        root.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1f));

        Button back = button("Back to browser");
        back.setOnClickListener(view -> finish());
        root.addView(back, new LinearLayout.LayoutParams(-1, dp(48)));
        setContentView(root);
        refresh();
    }

    @Override protected void onResume() {
        super.onResume();
        if (content != null) refresh();
    }

    private void runSimulatedInstall() {
        try {
            LocalPluginRepository repository = new LocalPluginRepository(this);
            String id = "syntax.demo.sample";
            PluginRecord record = repository.get(id);
            if (record == null) {
                record = new PluginRecord(id, "com.pearemichael.syntax.demo.sample",
                    "SYNTAX Demo Plugin (Test)", "0.1.0",
                    "Sample metadata used only to exercise the fake PMS adapter.",
                    "SYNTAX baseline", java.util.Collections.singletonList("demo.read"),
                    PluginRecord.State.AVAILABLE);
                repository.put(record);
            }
            if (record.state == PluginRecord.State.INSTALLED_DISABLED
                    || record.state == PluginRecord.State.ENABLED
                    || record.state == PluginRecord.State.INSTALL_PENDING) {
                status.setText("Test record already exists in state: " + record.state);
                refresh();
                return;
            }
            com.pearemichael.syntax.plugin.PluginPackageDescriptor descriptor =
                new com.pearemichael.syntax.plugin.PluginPackageDescriptor(id,
                    record.packageName, record.version,
                    "0000000000000000000000000000000000000000000000000000000000000000", 1L);
            com.pearemichael.syntax.plugin.PluginInstallCoordinator coordinator =
                new com.pearemichael.syntax.plugin.PluginInstallCoordinator(repository,
                    new com.pearemichael.syntax.plugin.FakePluginInstallAdapter());
            com.pearemichael.syntax.plugin.PluginInstallCoordinator.Outcome outcome =
                coordinator.install(descriptor);
            status.setText("TEST ONLY · simulated result: " + outcome.status
                + " · no package bytes installed");
            refresh();
        } catch (IOException | IllegalArgumentException error) {
            status.setText("Test-only simulation failed safely");
        }
    }

    private void refresh() {
        content.removeAllViews();
        try {
            List<PluginRecord> records = new LocalPluginRepository(this).list();
            status.setText(records.size() + " plugin record(s)");
            if (records.isEmpty()) {
                TextView empty = text("No plugins yet", 18, GREEN);
                empty.setGravity(Gravity.CENTER);
                content.addView(empty, new LinearLayout.LayoutParams(-1, dp(160)));
                TextView guidance = text(
                    "Plugin records will appear here when added through the SYNTAX plugin manager.",
                    14, MUTED_GREEN);
                guidance.setGravity(Gravity.CENTER);
                content.addView(guidance, new LinearLayout.LayoutParams(-1, dp(72)));
                return;
            }
            for (PluginRecord record : records) {
                Button item = button(record.displayName + "  ·  " + record.version
                    + "\n" + record.state.name().replace('_', ' '));
                item.setGravity(Gravity.CENTER_VERTICAL | Gravity.START);
                item.setOnClickListener(view -> showDetails(record));
                LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, dp(68));
                params.bottomMargin = dp(8);
                content.addView(item, params);
            }
        } catch (IOException error) {
            status.setText("Plugin records could not be read");
            TextView failure = text("The local metadata store is invalid or unavailable. "
                + "No records were changed.", 14, MUTED_GREEN);
            content.addView(failure);
        }
    }

    private void showDetails(PluginRecord record) {
        List<String> actions = new java.util.ArrayList<>();
        if (!record.declaredCapabilities.isEmpty()) actions.add("Manage permissions");
        if (record.state == PluginRecord.State.INSTALLED_DISABLED) actions.add("Mark enabled");
        else if (record.state == PluginRecord.State.ENABLED) actions.add("Mark disabled");
        if (record.state != PluginRecord.State.INSTALL_PENDING) actions.add("Remove record");
        actions.add("Close");

        String message = "Package: " + record.packageName
            + "\nVersion: " + record.version
            + "\nState: " + record.state.name()
            + "\nCompatibility: " + (record.compatibility.isEmpty() ? "Not specified" : record.compatibility)
            + "\nDescription: " + (record.description.isEmpty() ? "Not specified" : record.description)
            + "\nDeclared capabilities: " + (record.declaredCapabilities.isEmpty()
                ? "None" : android.text.TextUtils.join(", ", record.declaredCapabilities))
            + "\n\nCapabilities are denied until explicitly granted. Mark enabled/disabled only changes the PMS metadata flag; no plugin code is started or stopped by this screen.";
        new AlertDialog.Builder(this).setTitle(record.displayName).setMessage(message)
            .setItems(actions.toArray(new String[0]), (dialog, which) -> {
                String action = actions.get(which);
                if ("Manage permissions".equals(action)) showPermissionManager(record);
                else if ("Mark enabled".equals(action)) updateLifecycle(record, true);
                else if ("Mark disabled".equals(action)) updateLifecycle(record, false);
                else if ("Remove record".equals(action)) confirmRemoveRecord(record);
            }).setNegativeButton("Close", null).show();
    }

    private void showPermissionManager(PluginRecord record) {
        LinearLayout panel = new LinearLayout(this);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setPadding(dp(12), dp(4), dp(12), dp(4));
        try {
            for (String capability : record.declaredCapabilities) {
                com.pearemichael.syntax.plugin.PluginPermissionStore.Decision decision =
                    new com.pearemichael.syntax.plugin.LocalPluginPermissionStore(getFilesDir())
                        .get(record.id, capability);
                String state = decision == null ? "Denied by default"
                    : (decision.granted ? "Allowed by user" : "Denied by user")
                        + " · recorded " + decision.decidedAt;
                Button item = button(capability + "\n" + state);
                item.setGravity(Gravity.CENTER_VERTICAL | Gravity.START);
                item.setOnClickListener(view -> showPermissionChoice(record, capability));
                panel.addView(item, new LinearLayout.LayoutParams(-1, dp(58)));
            }
            new AlertDialog.Builder(this).setTitle("Plugin permissions")
                .setView(panel).setNegativeButton("Close", null).show();
        } catch (IOException error) {
            status.setText("Permission decisions could not be read");
        }
    }

    private void showPermissionChoice(PluginRecord record, String capability) {
        String[] choices = {"Allow capability", "Deny capability", "Revoke decision"};
        new AlertDialog.Builder(this).setTitle(capability)
            .setItems(choices, (dialog, which) -> {
                if (which == 0) {
                    new AlertDialog.Builder(this).setTitle("Grant capability?")
                        .setMessage("Allow " + record.displayName + " to request " + capability
                            + "? This records your explicit decision; it does not execute plugin code.")
                        .setNegativeButton("Cancel", null)
                        .setPositiveButton("Grant", (confirm, choice) ->
                            savePermissionDecision(record, capability, true))
                        .show();
                } else if (which == 1) {
                    savePermissionDecision(record, capability, false);
                } else {
                    try {
                        new com.pearemichael.syntax.plugin.PluginPermissionManager(
                            new LocalPluginRepository(this),
                            new com.pearemichael.syntax.plugin.LocalPluginPermissionStore(getFilesDir()))
                            .revoke(record.id, capability);
                        showPermissionManager(record);
                    } catch (IOException error) {
                        status.setText("Could not revoke capability decision");
                    }
                }
            }).setNegativeButton("Cancel", null).show();
    }

    private void savePermissionDecision(PluginRecord record, String capability, boolean granted) {
        try {
            new com.pearemichael.syntax.plugin.PluginPermissionManager(
                new LocalPluginRepository(this),
                new com.pearemichael.syntax.plugin.LocalPluginPermissionStore(getFilesDir()))
                .recordExplicitDecision(record.id, capability, granted);
            showPermissionManager(record);
        } catch (IOException | IllegalArgumentException error) {
            status.setText("Could not save capability decision");
        }
    }

    private void confirmRemoveRecord(PluginRecord record) {
        new AlertDialog.Builder(this).setTitle("Remove plugin record?")
            .setMessage("This removes only the PMS metadata record. It does not delete plugin package files or execute plugin code.")
            .setNegativeButton("Cancel", null)
            .setPositiveButton("Remove record", (confirm, choice) -> removeRecord(record))
            .show();
    }

    private void updateLifecycle(PluginRecord record, boolean enable) {
        try {
            com.pearemichael.syntax.plugin.PluginLifecycle lifecycle =
                new com.pearemichael.syntax.plugin.PluginLifecycle(
                    new LocalPluginRepository(this),
                    new com.pearemichael.syntax.plugin.LocalPluginPermissionStore(getFilesDir()));
            boolean changed = enable ? lifecycle.enable(record.id) : lifecycle.disable(record.id);
            status.setText(changed ? "Plugin state saved" : "Plugin state was not changed");
            refresh();
        } catch (IOException error) {
            status.setText("Could not save plugin state");
        }
    }

    private void removeRecord(PluginRecord record) {
        try {
            boolean removed = new com.pearemichael.syntax.plugin.PluginLifecycle(
                new LocalPluginRepository(this),
                new com.pearemichael.syntax.plugin.LocalPluginPermissionStore(getFilesDir()))
                .removeRecord(record.id);
            status.setText(removed ? "Plugin record removed" : "Plugin record was not removed");
            refresh();
        } catch (IOException error) {
            status.setText("Could not remove plugin record");
        }
    }

    private TextView text(String value, float size, int color) {
        TextView view = new TextView(this);
        view.setText(value);
        view.setTextSize(size);
        view.setTextColor(color);
        return view;
    }

    private Button button(String value) {
        Button button = new Button(this);
        button.setText(value);
        button.setTextColor(GREEN);
        button.setAllCaps(false);
        button.setTextSize(14);
        button.setBackgroundTintList(android.content.res.ColorStateList.valueOf(
            Color.rgb(8, 14, 9)));
        button.setPadding(dp(12), dp(4), dp(12), dp(4));
        return button;
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}
