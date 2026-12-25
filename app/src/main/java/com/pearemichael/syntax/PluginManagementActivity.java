package com.pearemichael.syntax;

import android.app.Activity;
import android.app.AlertDialog;
import android.graphics.Color;
import android.os.Bundle;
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
        getWindow().setStatusBarColor(BACKGROUND);
        getWindow().setNavigationBarColor(BACKGROUND);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(16), dp(12), dp(16), dp(12));
        root.setBackgroundColor(BACKGROUND);

        TextView title = text("PLUGIN MANAGEMENT", 21, GREEN);
        title.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
        root.addView(title, new LinearLayout.LayoutParams(-1, dp(48)));

        TextView subtitle = text("Installed and known plugin records", 13, MUTED_GREEN);
        root.addView(subtitle, new LinearLayout.LayoutParams(-1, dp(30)));

        status = text("", 13, MUTED_GREEN);
        root.addView(status, new LinearLayout.LayoutParams(-1, dp(34)));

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
                    + "\\n" + record.state.name().replace('_', ' '));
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
        String message = "Package: " + record.packageName
            + "\\nVersion: " + record.version
            + "\\nState: " + record.state.name()
            + "\\nCompatibility: " + (record.compatibility.isEmpty() ? "Not specified" : record.compatibility)
            + "\\nDescription: " + (record.description.isEmpty() ? "Not specified" : record.description)
            + "\\nDeclared capabilities: " + (record.declaredCapabilities.isEmpty()
                ? "None" : android.text.TextUtils.join(", ", record.declaredCapabilities))
            + "\\n\\nMetadata only. Plugin code is not executed by this screen.";
        AlertDialog.Builder dialog = new AlertDialog.Builder(this)
            .setTitle(record.displayName).setMessage(message)
            .setNegativeButton("Close", null);
        if (record.state == PluginRecord.State.INSTALLED_DISABLED) {
            dialog.setPositiveButton("Enable", (d, which) -> updateLifecycle(record, true));
        } else if (record.state == PluginRecord.State.ENABLED) {
            dialog.setPositiveButton("Disable", (d, which) -> updateLifecycle(record, false));
        }
        if (record.state != PluginRecord.State.INSTALL_PENDING) {
            dialog.setNeutralButton("Remove record", (d, which) ->
                new AlertDialog.Builder(this).setTitle("Remove plugin record?")
                    .setMessage("This removes only the PMS metadata record. It does not delete plugin package files or execute plugin code.")
                    .setNegativeButton("Cancel", null)
                    .setPositiveButton("Remove record", (confirm, choice) -> removeRecord(record))
                    .show());
        }
        dialog.show();
    }

    private void updateLifecycle(PluginRecord record, boolean enable) {
        try {
            com.pearemichael.syntax.plugin.PluginLifecycle lifecycle =
                new com.pearemichael.syntax.plugin.PluginLifecycle(
                    new LocalPluginRepository(this));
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
                new LocalPluginRepository(this)).removeRecord(record.id);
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
