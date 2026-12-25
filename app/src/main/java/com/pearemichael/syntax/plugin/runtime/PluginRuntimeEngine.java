package com.pearemichael.syntax.plugin.runtime;
import org.json.JSONObject;
/** Execution-engine boundary; production implementations must use an isolated JS runtime, never WebView bridges. */
public interface PluginRuntimeEngine {
    interface HostChannel { JSONObject request(JSONObject request); }
    void start(HostChannel host,JSONObject lifecycleStart)throws Exception;
    void stop(JSONObject lifecycleStop)throws Exception;
    void terminate();
    boolean isTerminated();
    default void setTerminationListener(Runnable listener) { }
}
