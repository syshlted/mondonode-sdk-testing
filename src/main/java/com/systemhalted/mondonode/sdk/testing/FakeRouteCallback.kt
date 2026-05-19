package com.systemhalted.mondonode.sdk.testing

import com.systemhalted.mondonode.sdk.IRouteCallback
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit

/**
 * Test double for [IRouteCallback]. Use in instrumented tests to inspect the routing
 * decision produced by a single [com.systemhalted.mondonode.sdk.IRouterPlugin.evaluate] call.
 *
 * After [awaitResult] returns, exactly one of [matchedIndicesJson], [noMatch], or
 * [errorCode] will be set.
 */
class FakeRouteCallback : IRouteCallback.Stub() {

    /** JSON array of matched case indices, e.g. `"[0]"` or `"[0, 2]"`. Null if not matched. */
    var matchedIndicesJson: String? = null
        private set
    var noMatch = false
        private set
    var errorCode: String? = null
        private set
    var errorMessage: String? = null
        private set

    private val latch = CountDownLatch(1)

    override fun onMatched(matchedIndicesJson: String) {
        this.matchedIndicesJson = matchedIndicesJson
        latch.countDown()
    }

    override fun onNoMatch() {
        noMatch = true
        latch.countDown()
    }

    override fun onError(errorCode: String, message: String) {
        this.errorCode = errorCode
        this.errorMessage = message
        latch.countDown()
    }

    fun awaitResult(timeoutSeconds: Long = 5): Boolean =
        latch.await(timeoutSeconds, TimeUnit.SECONDS)

    val matched: Boolean get() = matchedIndicesJson != null
    val failed: Boolean get() = errorCode != null
}
