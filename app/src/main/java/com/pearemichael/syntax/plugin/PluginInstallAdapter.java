package com.pearemichael.syntax.plugin;

/** PMS-owned plugin-package adapter contract. It is separate from the host APK updater. */
public interface PluginInstallAdapter {
    enum Status { PENDING, SUCCEEDED, FAILED, CANCELLED }

    final class Result {
        public final Status status;
        public final String requestId;
        public final String errorCode;

        public Result(Status status, String requestId, String errorCode) {
            if (status == null) throw new IllegalArgumentException("status is required");
            this.status = status;
            this.requestId = requestId == null ? "" : requestId;
            this.errorCode = errorCode == null ? "" : errorCode;
        }
    }

    Result install(PluginPackageDescriptor descriptor);
    boolean cancel(String requestId);
}
