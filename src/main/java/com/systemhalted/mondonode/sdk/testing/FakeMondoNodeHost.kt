package com.systemhalted.mondonode.sdk.testing

import com.systemhalted.mondonode.sdk.IManagementCallback
import com.systemhalted.mondonode.sdk.IMondoNodeHost
import java.util.concurrent.CopyOnWriteArrayList

/**
 * Test double for [IMondoNodeHost]. Use in instrumented tests to drive a management plugin
 * ([com.systemhalted.mondonode.sdk.ManagementServiceBase] subclass) without a running host
 * process.
 *
 * Set the `*Json` properties to control what query methods return, then use the
 * `fire*` helpers to push events to any registered [IManagementCallback]s.
 *
 * All calls made by the plugin under test are recorded in the `*Calls` lists for assertion.
 *
 * Usage:
 * ```kotlin
 * val host = FakeMondoNodeHost()
 * host.connectedPluginsJson = Json.encodeToString(listOf(myManifest))
 * myManagementBinder.onHostConnected(host)   // drives ManagementServiceBase
 *
 * host.fireMetricReceived("com.example.plugin", metricJson)
 * ```
 */
class FakeMondoNodeHost : IMondoNodeHost.Stub() {

    // --- Configurable responses -----------------------------------------------

    var connectedPluginsJson: String = "[]"
    var connectedTransformersJson: String = "[]"
    var connectedRoutersJson: String = "[]"
    var connectedOutputPluginsJson: String = "[]"
    var connectedStoragesJson: String = "[]"
    var monitorsJson: String = "[]"
    var monitorResultsJson: String = "[]"
    var monitorHistoryJson: String = "[]"
    var pipelineGraphJson: String = """{"id":"fake","nodes":[],"edges":[]}"""
    var configurePluginResult: Boolean = true
    var setPipelineGraphResult: Boolean = true
    var queryStorageResult: String = "{}"

    // --- Recorded calls -------------------------------------------------------

    val configurePluginCalls: MutableList<Pair<String, String>> = CopyOnWriteArrayList()
    val setMonitorsCalls: MutableList<String> = CopyOnWriteArrayList()
    val setPipelineGraphCalls: MutableList<String> = CopyOnWriteArrayList()
    val queryStorageCalls: MutableList<Triple<String, String, String>> = CopyOnWriteArrayList()

    // --- AIDL implementation --------------------------------------------------

    private val callbacks: MutableList<IManagementCallback> = CopyOnWriteArrayList()

    override fun register(callback: IManagementCallback) {
        callbacks += callback
    }

    override fun unregister(callback: IManagementCallback) {
        callbacks -= callback
    }

    override fun getConnectedPlugins(): String = connectedPluginsJson

    override fun configurePlugin(pluginId: String, configJson: String): Boolean {
        configurePluginCalls += pluginId to configJson
        return configurePluginResult
    }

    override fun setMonitors(monitorsJson: String) {
        setMonitorsCalls += monitorsJson
        this.monitorsJson = monitorsJson
    }

    override fun getMonitors(): String = monitorsJson

    override fun getMonitorResults(): String = monitorResultsJson

    override fun getMonitorHistory(monitorId: String, limit: Int): String = monitorHistoryJson

    override fun getConnectedTransformers(): String = connectedTransformersJson

    override fun getConnectedRouters(): String = connectedRoutersJson

    override fun getConnectedOutputPlugins(): String = connectedOutputPluginsJson

    override fun getConnectedStorages(): String = connectedStoragesJson

    override fun queryStorage(storageId: String, inputJson: String, configJson: String): String {
        queryStorageCalls += Triple(storageId, inputJson, configJson)
        return queryStorageResult
    }

    override fun getPipelineGraph(): String = pipelineGraphJson

    override fun setPipelineGraph(graphJson: String): Boolean {
        setPipelineGraphCalls += graphJson
        if (setPipelineGraphResult) pipelineGraphJson = graphJson
        return setPipelineGraphResult
    }

    override fun subscribeOutput(callback: IManagementCallback, monitorId: String, metricKey: String) {}
    override fun unsubscribeOutput(callback: IManagementCallback, monitorId: String, metricKey: String) {}
    override fun subscribeMonitor(callback: IManagementCallback, monitorId: String) {}
    override fun unsubscribeMonitor(callback: IManagementCallback, monitorId: String) {}

    // --- Event helpers --------------------------------------------------------

    fun firePluginConnected(manifestJson: String) =
        callbacks.forEach { it.onPluginConnected(manifestJson) }

    fun firePluginDisconnected(pluginId: String) =
        callbacks.forEach { it.onPluginDisconnected(pluginId) }

    fun fireMetricReceived(pluginId: String, metricJson: String) =
        callbacks.forEach { it.onMetricReceived(pluginId, metricJson) }

    fun firePluginError(pluginId: String, errorCode: String, message: String) =
        callbacks.forEach { it.onPluginError(pluginId, errorCode, message) }
}
