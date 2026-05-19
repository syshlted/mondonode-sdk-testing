package com.systemhalted.mondonode.sdk.testing

import com.systemhalted.mondonode.sdk.IOutputCallback
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit

/**
 * Test double for [IOutputCallback]. Use in instrumented tests to verify whether an
 * [com.systemhalted.mondonode.sdk.IOutputPlugin.write] call succeeded or failed.
 */
class FakeOutputCallback : IOutputCallback.Stub() {

    var succeeded = false
        private set
    var errorCode: String? = null
        private set
    var errorMessage: String? = null
        private set

    private val latch = CountDownLatch(1)

    override fun onSuccess() {
        succeeded = true
        latch.countDown()
    }

    override fun onError(errorCode: String, message: String) {
        this.errorCode = errorCode
        this.errorMessage = message
        latch.countDown()
    }

    fun awaitResult(timeoutSeconds: Long = 5): Boolean =
        latch.await(timeoutSeconds, TimeUnit.SECONDS)

    val failed: Boolean get() = errorCode != null
}
