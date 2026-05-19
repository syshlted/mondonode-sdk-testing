package com.systemhalted.mondonode.sdk.testing

import com.systemhalted.mondonode.sdk.IEventCallback
import com.systemhalted.mondonode.sdk.IEventPlugin
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.CopyOnWriteArrayList
import java.util.concurrent.atomic.AtomicInteger

/**
 * Test double for [IEventPlugin]. Use in instrumented tests when the *host* code is under
 * test (e.g. verifying that the executor activates EVENT nodes correctly) and you need a
 * controllable event-source stand-in.
 *
 * Each call to [startEvent] records the configJson and returns a fresh non-negative handle
 * (starting at 0). The associated [IEventCallback] is retained per handle so tests can
 * drive it from outside via [emitEvent] / [emitError].
 *
 * [stopEvent] records the handle, fires `onStopped(handle)` on the matching callback,
 * and forgets it. Subsequent [emitEvent] calls for that handle are no-ops.
 *
 * Set [nextStartResult] to a negative value to simulate a failed `startEvent` call.
 */
class FakeEventPlugin : IEventPlugin.Stub() {

    val startedConfigs: MutableList<String> = CopyOnWriteArrayList()
    val stoppedHandles: MutableList<Int> = CopyOnWriteArrayList()

    /** Override to force [startEvent] to fail (return -1). */
    var nextStartResult: Int? = null

    private val callbacks = ConcurrentHashMap<Int, IEventCallback>()
    private val nextHandle = AtomicInteger(0)

    override fun authenticate(nonce: ByteArray): String = ""
    override fun getPublicKey(): String = ""
    override fun getManifest(): String = "{}"

    override fun startEvent(configJson: String, callback: IEventCallback): Int {
        startedConfigs += configJson
        val forced = nextStartResult
        if (forced != null && forced < 0) return forced
        val handle = nextHandle.getAndIncrement()
        callbacks[handle] = callback
        return handle
    }

    override fun stopEvent(handle: Int) {
        stoppedHandles += handle
        val cb = callbacks.remove(handle) ?: return
        cb.onStopped(handle)
    }

    /** Simulate the plugin firing an event. No-op if [handle] is unknown or stopped. */
    fun emitEvent(handle: Int, portId: String = "output", value: Boolean = true) {
        callbacks[handle]?.onEvent(handle, portId, value)
    }

    /** Simulate a plugin error for [handle]. No-op if unknown. */
    fun emitError(handle: Int, code: Int, message: String) {
        callbacks[handle]?.onError(handle, code, message)
    }

    /** Currently active event handles. */
    val activeHandles: Set<Int> get() = callbacks.keys.toSet()
}
