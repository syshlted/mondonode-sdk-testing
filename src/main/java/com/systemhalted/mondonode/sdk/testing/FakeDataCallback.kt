package com.systemhalted.mondonode.sdk.testing

import com.systemhalted.mondonode.sdk.IDataCallback
import java.util.concurrent.CopyOnWriteArrayList
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit

/**
 * Test double for [IDataCallback]. Use in instrumented tests to capture metric data
 * delivered by a monitoring plugin service.
 *
 * Call [awaitMetric] to block until at least one metric or error arrives, then inspect
 * [receivedMetrics] and [receivedErrors].
 */
class FakeDataCallback(expectedMetrics: Int = 1) : IDataCallback.Stub() {

    val receivedMetrics: MutableList<String> = CopyOnWriteArrayList()
    val receivedErrors: MutableList<Pair<String, String>> = CopyOnWriteArrayList()
    val statusChanges: MutableList<String> = CopyOnWriteArrayList()

    private val latch = CountDownLatch(expectedMetrics)

    override fun onMetricReceived(metricJson: String) {
        receivedMetrics += metricJson
        latch.countDown()
    }

    override fun onPluginError(errorCode: String, message: String) {
        receivedErrors += errorCode to message
        latch.countDown()
    }

    override fun onPluginStatusChanged(status: String) {
        statusChanges += status
    }

    fun awaitMetric(timeoutSeconds: Long = 5): Boolean =
        latch.await(timeoutSeconds, TimeUnit.SECONDS)
}
