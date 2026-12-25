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
            String safeRequestId = requestId == null ? "" : requestId;
            String safeErrorCode = errorCode == null ? "" : errorCode;
            if (safeRequestId.length() > 128
                    || (!safeRequestId.isEmpty() && !safeRequestId.matches("[A-Za-z0-9._-]+"))) {
                throw new IllegalArgumentException("Invalid install request ID");
            }
            if (status == Status.PENDING && safeRequestId.isEmpty()) {
                throw new IllegalArgumentException("Pending install requires a request ID");
            }
            if (safeErrorCode.length() > 80
                    || (!safeErrorCode.isEmpty() && !safeErrorCode.matches("[a-z0-9-]+"))) {
                throw new IllegalArgumentException("Invalid install error code");
            }
            this.status = status;
            this.requestId = safeRequestId;
            this.errorCode = safeErrorCode;
        }
    }

    Result install(PluginPackageDescriptor descriptor);
    boolean cancel(String requestId);
}
