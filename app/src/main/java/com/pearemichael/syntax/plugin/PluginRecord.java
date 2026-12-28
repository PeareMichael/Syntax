package com.pearemichael.syntax.plugin;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.regex.Pattern;

/** Validated, non-executable metadata for one SYNTAX plugin. */
public final class PluginRecord {
    public enum State {
        AVAILABLE,
        INSTALL_PENDING,
        INSTALL_FAILED,
        INSTALLED_DISABLED,
        ENABLED
    }

    private static final Pattern ID = Pattern.compile("[a-z][a-z0-9]*(?:[._-][a-z0-9]+)*");
    private static final Pattern PACKAGE = Pattern.compile(
        "[A-Za-z][A-Za-z0-9_]*(?:\\.[A-Za-z][A-Za-z0-9_]*)+");
    private static final Pattern CAPABILITY = Pattern.compile("[a-z][a-z0-9]*(?:[._-][a-z0-9]+)*");
    public static final int MAX_RECORDS = 256;

    public final String id;
    public final String packageName;
    public final String displayName;
    public final String version;
    public final String description;
    public final String compatibility;
    public final List<String> declaredCapabilities;
    /** Durable deny marker; an older permission-store Allow cannot override it. */
    public final List<String> invalidatedCapabilities;
    public final State state;

    public PluginRecord(String id, String packageName, String displayName, String version,
            String description, String compatibility, List<String> declaredCapabilities,
            State state) {
        this(id, packageName, displayName, version, description, compatibility,
            declaredCapabilities, Collections.emptyList(), state);
    }

    public PluginRecord(String id, String packageName, String displayName, String version,
            String description, String compatibility, List<String> declaredCapabilities,
            List<String> invalidatedCapabilities, State state) {
        this.id = requireMatch(id, ID, "id", 128);
        this.packageName = requireMatch(packageName, PACKAGE, "packageName", 255);
        this.displayName = requireText(displayName, "displayName", 80);
        this.version = requireMatch(version,
            Pattern.compile("[A-Za-z0-9][A-Za-z0-9.+_-]*"), "version", 64);
        this.description = optionalText(description, "description", 500);
        this.compatibility = optionalText(compatibility, "compatibility", 64);
        this.declaredCapabilities = immutableCapabilities(declaredCapabilities);
        this.invalidatedCapabilities = immutableInvalidatedCapabilities(
            invalidatedCapabilities, this.declaredCapabilities);
        this.state = Objects.requireNonNull(state, "state");
    }

    public PluginRecord withState(State next) {
        return new PluginRecord(id, packageName, displayName, version, description,
            compatibility, declaredCapabilities, invalidatedCapabilities, next);
    }

    public boolean isCapabilityInvalidated(String capability) {
        return invalidatedCapabilities.contains(capability);
    }

    public PluginRecord withInvalidatedCapability(String capability) {
        if (!declaredCapabilities.contains(capability)) {
            throw new IllegalArgumentException("Capability is not declared by this plugin");
        }
        if (invalidatedCapabilities.contains(capability)) return this;
        List<String> next = new ArrayList<>(invalidatedCapabilities);
        next.add(capability);
        return new PluginRecord(id, packageName, displayName, version, description,
            compatibility, declaredCapabilities, next, state);
    }

    public PluginRecord withoutInvalidatedCapability(String capability) {
        if (!invalidatedCapabilities.contains(capability)) return this;
        List<String> next = new ArrayList<>(invalidatedCapabilities);
        next.remove(capability);
        return new PluginRecord(id, packageName, displayName, version, description,
            compatibility, declaredCapabilities, next, state);
    }

    private static String requireMatch(String value, Pattern pattern, String field, int max) {
        if (value == null || value.length() == 0 || value.length() > max
                || !pattern.matcher(value).matches()) {
            throw new IllegalArgumentException("Invalid " + field);
        }
        return value;
    }

    private static String requireText(String value, String field, int max) {
        if (value == null) throw new IllegalArgumentException("Invalid " + field);
        String trimmed = value.trim();
        if (trimmed.isEmpty() || trimmed.length() > max) {
            throw new IllegalArgumentException("Invalid " + field);
        }
        return trimmed;
    }

    private static String optionalText(String value, String field, int max) {
        if (value == null) return "";
        String trimmed = value.trim();
        if (trimmed.length() > max) throw new IllegalArgumentException("Invalid " + field);
        return trimmed;
    }

    private static List<String> immutableInvalidatedCapabilities(List<String> values,
            List<String> declared) {
        if (values == null || values.size() > 32) {
            throw new IllegalArgumentException("Invalid invalidatedCapabilities");
        }
        Set<String> unique = new LinkedHashSet<>();
        for (String value : values) {
            if (value == null || !declared.contains(value) || !unique.add(value)) {
                throw new IllegalArgumentException("Invalid invalidated capability");
            }
        }
        return Collections.unmodifiableList(new ArrayList<>(unique));
    }

    private static List<String> immutableCapabilities(List<String> values) {
        if (values == null) throw new IllegalArgumentException("Invalid declaredCapabilities");
        if (values.size() > 32) throw new IllegalArgumentException("Too many capabilities");
        Set<String> unique = new LinkedHashSet<>();
        for (String value : values) {
            if (value == null || value.length() > 64 || !CAPABILITY.matcher(value).matches()) {
                throw new IllegalArgumentException("Invalid capability");
            }
            if (!unique.add(value)) throw new IllegalArgumentException("Duplicate capability");
        }
        return Collections.unmodifiableList(new ArrayList<>(unique));
    }

    @Override public boolean equals(Object other) {
        if (this == other) return true;
        if (!(other instanceof PluginRecord)) return false;
        PluginRecord that = (PluginRecord) other;
        return id.equals(that.id) && packageName.equals(that.packageName)
            && displayName.equals(that.displayName) && version.equals(that.version)
            && description.equals(that.description) && compatibility.equals(that.compatibility)
            && declaredCapabilities.equals(that.declaredCapabilities)
            && invalidatedCapabilities.equals(that.invalidatedCapabilities) && state == that.state;
    }

    @Override public int hashCode() {
        return Objects.hash(id, packageName, displayName, version, description,
            compatibility, declaredCapabilities, invalidatedCapabilities, state);
    }
}
