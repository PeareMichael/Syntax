package com.pearemichael.syntax.plugin.runtime;
import org.json.JSONObject;
/** Execution-engine boundary; production implementations must use an isolated JS runtime, never WebView bridges. */
public interface PluginRuntimeEngine {
    interface HostChannel { JSONObject request(JSONObject request); }
    /** Creates the channel/bootstrap only. It must not execute plugin entrypoint code. */
    void prepare(HostChannel host)throws Exception;
    /** Runs the admitted entrypoint after the host has activated its pending broker session. */
    void start(JSONObject lifecycleStart)throws Exception;
    void stop(JSONObject lifecycleStop)throws Exception;
    void terminate();
    boolean isTerminated();
    default void setTerminationListener(Runnable listener) { }
}
