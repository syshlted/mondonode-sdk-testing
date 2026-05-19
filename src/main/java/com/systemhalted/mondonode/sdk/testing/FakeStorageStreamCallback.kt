package com.systemhalted.mondonode.sdk.testing

import com.systemhalted.mondonode.sdk.IStorageStreamCallback
import java.util.concurrent.CopyOnWriteArrayList
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit

/**
 * Test double for [IStorageStreamCallback]. Use in instrumented tests to collect streamed
 * data points from a [com.systemhalted.mondonode.sdk.IStoragePlugin.startStream] call.
 *
 * [awaitEnd] blocks until the stream terminates (either [onEnd] or [onError]).
 * Inspect [dataPoints] for the received `{"ts":…,"v":…}` payloads.
 */
class FakeStorageStreamCallback : IStorageStreamCallback.Stub() {

    val dataPoints: MutableList<String> = CopyOnWriteArrayList()
    var ended = false
        private set
    var errorCode: String? = null
        private set
    var errorMessage: String? = null
        private set

    private val endLatch = CountDownLatch(1)

    override fun onData(dataJson: String) {
        dataPoints += dataJson
    }

    override fun onError(code: String, message: String) {
        errorCode = code
        errorMessage = message
        endLatch.countDown()
    }

    override fun onEnd() {
        ended = true
        endLatch.countDown()
    }

    fun awaitEnd(timeoutSeconds: Long = 10): Boolean =
        endLatch.await(timeoutSeconds, TimeUnit.SECONDS)

    val failed: Boolean get() = errorCode != null
}
