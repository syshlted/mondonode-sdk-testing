package com.systemhalted.mondonode.sdk.testing

import com.systemhalted.mondonode.sdk.IPluginDependencyCallback
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit

/**
 * Test double for [IPluginDependencyCallback]. Use in instrumented tests to capture the
 * result of a cross-plugin [com.systemhalted.mondonode.sdk.IPluginHostBridge.requestExecute]
 * call.
 */
class FakePluginDependencyCallback : IPluginDependencyCallback.Stub() {

    var sourcePluginId: String? = null
        private set
    var metricJson: String? = null
        private set
    var errorCode: String? = null
        private set
    var errorMessage: String? = null
        private set

    private val latch = CountDownLatch(1)

    override fun onResult(sourcePluginId: String, metricJson: String) {
        this.sourcePluginId = sourcePluginId
        this.metricJson = metricJson
        latch.countDown()
    }

    override fun onError(sourcePluginId: String, errorCode: String, message: String) {
        this.sourcePluginId = sourcePluginId
        this.errorCode = errorCode
        this.errorMessage = message
        latch.countDown()
    }

    fun awaitResult(timeoutSeconds: Long = 5): Boolean =
        latch.await(timeoutSeconds, TimeUnit.SECONDS)

    val succeeded: Boolean get() = metricJson != null
    val failed: Boolean get() = errorCode != null
}
