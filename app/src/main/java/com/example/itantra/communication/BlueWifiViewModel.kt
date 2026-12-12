package com.example.itantra.communication

import android.app.Application
import android.net.nsd.NsdServiceInfo
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * Example ViewModel for iTantra project to consume the BlueWifi module.
 */
class BlueWifiViewModel(application: Application) : AndroidViewModel(application) {

    private val socketManager = SocketManager.getInstance()

    val connectionState = socketManager.connectionStatus
    val receivedMessages = socketManager.receivedMessages

    private val _discoveredDevices =
        MutableStateFlow<List<NsdServiceInfo>>(emptyList())

    val discoveredDevices: StateFlow<List<NsdServiceInfo>> =
        _discoveredDevices.asStateFlow()

    init {
        socketManager.init(application)

        viewModelScope.launch {
            socketManager.discoveredDevices.collect { device ->
                val currentList = _discoveredDevices.value.toMutableList()

                if (currentList.none {
                        it.serviceName == device.serviceName
                    }) {
                    currentList.add(device)
                    _discoveredDevices.value = currentList
                }
            }
        }
    }

    fun startNearbyDevices() {
        _discoveredDevices.value = emptyList()

        socketManager.startServer()
        socketManager.discoverDevices()
    }

    fun connectToDevice(device: NsdServiceInfo) {

        android.util.Log.d(
            "BlueWifiViewModel",
            "CONNECT BUTTON -> ${device.serviceName}"
        )

        android.util.Log.d(
            "BlueWifiViewModel",
            "HOST=${device.host}, PORT=${device.port}"
        )

        socketManager.connectToDevice(device)
    }

    fun disconnect() {
        socketManager.disconnect()
    }

    override fun onCleared() {
        super.onCleared()
        socketManager.disconnect()
    }
}