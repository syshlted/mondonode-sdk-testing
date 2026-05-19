package com.systemhalted.mondonode.sdk.testing

import com.systemhalted.mondonode.sdk.IStorageQueryCallback
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit

/**
 * Test double for [IStorageQueryCallback]. Use in instrumented tests to capture the JSON
 * result of an [com.systemhalted.mondonode.sdk.IStoragePlugin.query] call.
 */
class FakeStorageQueryCallback : IStorageQueryCallback.Stub() {

    var result: String? = null
        private set
    var errorCode: String? = null
        private set
    var errorMessage: String? = null
        private set

    private val latch = CountDownLatch(1)

    override fun onResult(resultsJson: String) {
        result = resultsJson
        latch.countDown()
    }

    override fun onError(errorCode: String, message: String) {
        this.errorCode = errorCode
        this.errorMessage = message
        latch.countDown()
    }

    fun awaitResult(timeoutSeconds: Long = 5): Boolean =
        latch.await(timeoutSeconds, TimeUnit.SECONDS)

    val succeeded: Boolean get() = result != null
    val failed: Boolean get() = errorCode != null
}
