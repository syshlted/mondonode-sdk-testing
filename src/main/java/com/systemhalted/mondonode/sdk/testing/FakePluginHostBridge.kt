package com.systemhalted.mondonode.sdk.testing

import com.systemhalted.mondonode.sdk.IPluginDependencyCallback
import com.systemhalted.mondonode.sdk.IPluginHostBridge

/**
 * Test double for [IPluginHostBridge]. Inject into [com.systemhalted.mondonode.sdk.PluginServiceBase]
 * via the AIDL [com.systemhalted.mondonode.sdk.IMondoPlugin.setHostBridge] path in instrumented
 * tests to control cross-plugin dependency behaviour.
 *
 * Usage:
 * ```kotlin
 * val bridge = FakePluginHostBridge()
 * bridge.setAvailable("com.example.dep")
 * bridge.onRequestExecute("com.example.dep") { configJson, cb ->
 *     cb.onResult("com.example.dep", """{"values":{"rtt":"42"}}""")
 * }
 * myPluginBinder.setHostBridge(bridge)
 * ```
 */
class FakePluginHostBridge : IPluginHostBridge.Stub() {

    private val available = mutableSetOf<String>()
    private val handlers =
        mutableMapOf<String, (configJson: String, callback: IPluginDependencyCallback) -> Unit>()

    val requestExecuteCalls: MutableList<Pair<String, String>> = mutableListOf()

    fun setAvailable(pluginId: String) {
        available += pluginId
    }

    fun setUnavailable(pluginId: String) {
        available -= pluginId
    }

    /**
     * Register a handler for [requestExecute] calls targeting [pluginId]. The handler
     * must call exactly one of [IPluginDependencyCallback.onResult] or
     * [IPluginDependencyCallback.onError].
     */
    fun onRequestExecute(
        pluginId: String,
        handler: (configJson: String, callback: IPluginDependencyCallback) -> Unit,
    ) {
        handlers[pluginId] = handler
    }

    override fun isDependencyAvailable(targetPluginId: String): Boolean =
        targetPluginId in available

    override fun requestExecute(
        targetPluginId: String,
        configJson: String,
        callback: IPluginDependencyCallback,
    ) {
        requestExecuteCalls += targetPluginId to configJson
        val handler = handlers[targetPluginId]
        if (handler != null) {
            handler(configJson, callback)
        } else {
            callback.onError(targetPluginId, "NO_HANDLER", "No test handler for $targetPluginId")
        }
    }
}
