# mondonode-sdk-testing — Architecture

Test doubles for all SDK AIDL callback and host interfaces. Used in instrumented plugin tests (`androidTestImplementation`). No production code depends on this module.

```mermaid
classDiagram
    direction LR

    class FakeDataCallback {
        <<IDataCallback.Stub>>
        +receivedMetrics List~String~
        +receivedErrors List~Pair~String,String~~
        +onMetricReceived(metricJson)
        +onPluginError(code, message)
        +onPluginStatusChanged(status)
    }

    class FakeTransformCallback {
        <<ITransformCallback.Stub>>
        +result String?
        +errorCode String?
        +errorMessage String?
        +onResult(outputJson)
        +onError(errorCode, message)
    }

    class FakeRouteCallback {
        <<IRouteCallback.Stub>>
        +matchedIndices List~Int~?
        +noMatchCalled Boolean
        +errorCode String?
        +onMatched(matchedIndicesJson)
        +onNoMatch()
        +onError(errorCode, message)
    }

    class FakeOutputCallback {
        <<IOutputCallback.Stub>>
        +successCalled Boolean
        +errorCode String?
        +onSuccess()
        +onError(errorCode, message)
    }

    class FakeStorageWriteCallback {
        <<IStorageWriteCallback.Stub>>
        +successCalled Boolean
        +errorCode String?
        +onSuccess()
        +onError(errorCode, message)
    }

    class FakeStorageQueryCallback {
        <<IStorageQueryCallback.Stub>>
        +result String?
        +errorCode String?
        +onResult(resultsJson)
        +onError(errorCode, message)
    }

    class FakeStorageStreamCallback {
        <<IStorageStreamCallback.Stub>>
        +dataEvents List~String~
        +errorCode String?
        +endCalled Boolean
        +onData(dataJson)
        +onError(code, message)
        +onEnd()
    }

    class FakeManagementCallback {
        <<IManagementCallback.Stub>>
        +connectedPlugins List~String~
        +disconnectedPluginIds List~String~
        +receivedMetrics List~Triple~
        +onPluginConnected(manifestJson)
        +onPluginDisconnected(pluginId)
        +onMetricReceived(pluginId, metricJson)
        +onPluginError(pluginId, code, message)
    }

    class FakePluginDependencyCallback {
        <<IPluginDependencyCallback.Stub>>
        +results List~Pair~String,String~~
        +errors List~Triple~
        +onResult(sourcePluginId, metricJson)
        +onError(sourcePluginId, errorCode, message)
    }

    class FakePluginHostBridge {
        <<IPluginHostBridge.Stub>>
        +availablePlugins Set~String~
        +isDependencyAvailable(pluginId) Boolean
        +requestExecute(pluginId, configJson, callback)
    }

    class FakeMondoNodeHost {
        <<IMondoNodeHost.Stub>>
        +connectedPluginsJson String
        +connectedTransformersJson String
        +connectedRoutersJson String
        +connectedOutputPluginsJson String
        +connectedStoragesJson String
        +monitorsJson String
        +monitorResultsJson String
        +monitorHistoryJson String
        +pipelineGraphJson String
        +queryStorageResult String
        +configurePluginResult Boolean
        +setPipelineGraphResult Boolean
        +configurePluginCalls List~Pair~
        +setMonitorsCalls List~String~
        +setPipelineGraphCalls List~String~
        +queryStorageCalls List~Triple~
        +register(cb) / unregister(cb)
        +getConnectedPlugins/Transformers/Routers/OutputPlugins/Storages() String
        +getMonitors() / setMonitors(json)
        +getMonitorResults() / getMonitorHistory(monitorId, limit) String
        +getPipelineGraph() / setPipelineGraph(json) Boolean
        +configurePlugin(pluginId, configJson) Boolean
        +queryStorage(storageId, inputJson, configJson) String
        +subscribe/unsubscribeOutput(cb, monitorId, metricKey)
        +subscribe/unsubscribeMonitor(cb, monitorId)
        +firePluginConnected / firePluginDisconnected
        +fireMetricReceived / firePluginError
    }

    class FakeEventCallback {
        <<IEventCallback.Stub>>
        +events List~Triple~Int·String·Boolean~~
        +errors List~Triple~Int·Int·String~~
        +stoppedHandles List~Int~
        +onEvent(handle, portId, value)
        +onError(handle, code, message)
        +onStopped(handle)
        +awaitEvent(timeoutSeconds) Boolean
        +awaitStopped(timeoutSeconds) Boolean
    }

    class FakeEventPlugin {
        <<IEventPlugin.Stub>>
        +startedConfigs List~String~
        +stoppedHandles List~Int~
        +activeHandles Set~Int~
        +nextStartResult Int?
        +startEvent(configJson, callback) Int
        +stopEvent(handle)
        +emitEvent(handle, portId, value)
        +emitError(handle, code, message)
        note: nextStartResult=-1 forces startEvent failure
    }
```
