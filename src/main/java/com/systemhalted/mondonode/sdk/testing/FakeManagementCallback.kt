package com.systemhalted.mondonode.sdk.testing

import com.systemhalted.mondonode.sdk.IManagementCallback
import java.util.concurrent.CopyOnWriteArrayList
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit

/**
 * Test double for [IManagementCallback]. Use in instrumented tests to verify that a
 * management plugin (or [FakeMondoNodeHost]) correctly delivers plugin lifecycle and
 * metric events.
 *
 * [awaitEvent] blocks until any event arrives. All received events are preserved in the
 * typed lists for assertion.
 */
class FakeManagementCallback(expectedEvents: Int = 1) : IManagementCallback.Stub() {

    data class MetricEvent(val pluginId: String, val metricJson: String)
    data class ErrorEvent(val pluginId: String, val errorCode: String, val message: String)

    val connectedManifests: MutableList<String> = CopyOnWriteArrayList()
    val disconnectedIds: MutableList<String> = CopyOnWriteArrayList()
    val receivedMetrics: MutableList<MetricEvent> = CopyOnWriteArrayList()
    val errors: MutableList<ErrorEvent> = CopyOnWriteArrayList()

    private val latch = CountDownLatch(expectedEvents)

    override fun onPluginConnected(manifestJson: String) {
        connectedManifests += manifestJson
        latch.countDown()
    }

    override fun onPluginDisconnected(pluginId: String) {
        disconnectedIds += pluginId
        latch.countDown()
    }

    override fun onMetricReceived(pluginId: String, metricJson: String) {
        receivedMetrics += MetricEvent(pluginId, metricJson)
        latch.countDown()
    }

    override fun onPluginError(pluginId: String, errorCode: String, message: String) {
        errors += ErrorEvent(pluginId, errorCode, message)
        latch.countDown()
    }

    fun awaitEvent(timeoutSeconds: Long = 5): Boolean =
        latch.await(timeoutSeconds, TimeUnit.SECONDS)
}
