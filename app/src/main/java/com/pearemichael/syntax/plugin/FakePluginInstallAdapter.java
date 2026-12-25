package com.pearemichael.syntax.plugin;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

/** Deterministic test adapter. It never reads, writes, verifies or installs package bytes. */
public final class FakePluginInstallAdapter implements PluginInstallAdapter {
    private Status nextStatus = Status.SUCCEEDED;
    private String nextErrorCode = "";
    private final Set<String> pending = new HashSet<>();

    public void setNextResult(Status status, String errorCode) {
        if (status == null) throw new IllegalArgumentException("status is required");
        nextStatus = status;
        nextErrorCode = errorCode == null ? "" : errorCode;
    }

    @Override public Result install(PluginPackageDescriptor descriptor) {
        if (descriptor == null) throw new IllegalArgumentException("descriptor is required");
        String id = UUID.randomUUID().toString();
        if (nextStatus == Status.PENDING) pending.add(id);
        return new Result(nextStatus, id, nextErrorCode);
    }

    @Override public boolean cancel(String requestId) {
        return requestId != null && pending.remove(requestId);
    }
}
