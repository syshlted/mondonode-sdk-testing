package com.systemhalted.mondonode.sdk.testing

import com.systemhalted.mondonode.sdk.IEventCallback
import java.util.concurrent.CopyOnWriteArrayList
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit

/**
 * Test double for [IEventCallback]. Use in instrumented tests to capture events emitted
 * by a [com.systemhalted.mondonode.sdk.IEventPlugin.startEvent] instance.
 *
 * [awaitEvent] blocks until at least one [onEvent] has fired (or the timeout elapses).
 * [awaitStopped] blocks until [onStopped] has fired for any handle.
 */
class FakeEventCallback(expectedEvents: Int = 1) : IEventCallback.Stub() {

    /** Each emitted event: (handle, portId, value). */
    val events: MutableList<Triple<Int, String, Boolean>> = CopyOnWriteArrayList()

    /** Each reported error: (handle, code, message). */
    val errors: MutableList<Triple<Int, Int, String>> = CopyOnWriteArrayList()

    val stoppedHandles: MutableList<Int> = CopyOnWriteArrayList()

    private val eventLatch = CountDownLatch(expectedEvents)
    private val stoppedLatch = CountDownLatch(1)

    override fun onEvent(handle: Int, portId: String, value: Boolean) {
        events += Triple(handle, portId, value)
        eventLatch.countDown()
    }

    override fun onError(handle: Int, code: Int, message: String) {
        errors += Triple(handle, code, message)
    }

    override fun onStopped(handle: Int) {
        stoppedHandles += handle
        stoppedLatch.countDown()
    }

    fun awaitEvent(timeoutSeconds: Long = 5): Boolean =
        eventLatch.await(timeoutSeconds, TimeUnit.SECONDS)

    fun awaitStopped(timeoutSeconds: Long = 5): Boolean =
        stoppedLatch.await(timeoutSeconds, TimeUnit.SECONDS)
}
