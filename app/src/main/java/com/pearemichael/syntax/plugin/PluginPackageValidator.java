package com.pearemichael.syntax.plugin;

/** Checks package descriptor shape and consistency with a previously declared plugin record. */
public final class PluginPackageValidator {
    public static final class Result {
        public final boolean valid;
        public final String reason;
        private Result(boolean valid, String reason) { this.valid = valid; this.reason = reason; }
    }

    private PluginPackageValidator() {}

    public static Result validate(PluginPackageDescriptor descriptor, PluginRecord record) {
        if (descriptor == null || record == null) return new Result(false, "missing-metadata");
        if (!descriptor.pluginId.equals(record.id)) return new Result(false, "plugin-id-mismatch");
        if (!descriptor.packageName.equals(record.packageName)) return new Result(false, "package-name-mismatch");
        if (!descriptor.version.equals(record.version)) return new Result(false, "version-mismatch");
        return new Result(true, "descriptor-consistent");
    }
}
