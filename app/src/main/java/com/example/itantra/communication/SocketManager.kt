package com.example.itantra.communication

import android.content.Context
import android.net.nsd.NsdManager
import android.net.nsd.NsdServiceInfo
import android.net.wifi.WifiManager
import android.os.Build
import android.util.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.asExecutor
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.DataInputStream
import java.io.DataOutputStream
import java.io.IOException
import java.net.ServerSocket
import java.net.Socket
import java.util.UUID

class SocketManager private constructor() {

    companion object {

        private const val TAG = "SocketManager"

        // Use a project-specific NSD type.
        private const val SERVICE_TYPE = "_itantra._tcp."

        private const val SERVICE_PREFIX = "iTantra-"

        private const val DEFAULT_PORT = 5000

        private const val MAX_PACKET_SIZE = 255

        @Volatile
        private var instance: SocketManager? = null

        @JvmStatic
        fun getInstance(): SocketManager =
            instance ?: synchronized(this) {
                instance ?: SocketManager().also {
                    instance = it
                }
            }
    }

    private var context: Context? = null

    private var socket: Socket? = null

    private var serverSocket: ServerSocket? = null

    private var nsdManager: NsdManager? = null

    private var multicastLock: WifiManager.MulticastLock? = null

    private var registrationListener:
            NsdManager.RegistrationListener? = null

    private var discoveryListener:
            NsdManager.DiscoveryListener? = null

    private var registeredServiceName: String? = null

    private val deviceId =
        UUID.randomUUID().toString().take(8)

    private val serviceName =
        "$SERVICE_PREFIX$deviceId"

    private val ioScope =
        CoroutineScope(
            Dispatchers.IO + SupervisorJob()
        )

    private val _connectionStatus =
        MutableStateFlow<ConnectionState>(
            ConnectionState.Disconnected
        )

    val connectionStatus =
        _connectionStatus.asStateFlow()

    private val _receivedMessages =
        MutableSharedFlow<String>(
            extraBufferCapacity = 10
        )

    val receivedMessages =
        _receivedMessages.asSharedFlow()

    private val _receivedPackets =
        MutableSharedFlow<ByteArray>(
            extraBufferCapacity = 20
        )

    val receivedPackets =
        _receivedPackets.asSharedFlow()

    private val _discoveredDevices =
        MutableSharedFlow<NsdServiceInfo>(
            extraBufferCapacity = 20
        )

    val discoveredDevices =
        _discoveredDevices.asSharedFlow()

    sealed class ConnectionState {

        object Disconnected : ConnectionState()

        data class Connecting(
            val status: String
        ) : ConnectionState()

        data class Connected(
            val ip: String
        ) : ConnectionState()

        data class Error(
            val message: String
        ) : ConnectionState()
    }

    // ====================================================
    // INITIALIZATION
    // ====================================================

    fun init(context: Context) {

        this.context =
            context.applicationContext

        nsdManager =
            context.getSystemService(
                Context.NSD_SERVICE
            ) as NsdManager

        val wifi =
            context.applicationContext
                .getSystemService(
                    Context.WIFI_SERVICE
                ) as? WifiManager

        wifi?.let {

            multicastLock =
                it.createMulticastLock(
                    "itantra_multicast_lock"
                ).apply {
                    setReferenceCounted(true)
                }
        }

        Log.d(
            TAG,
            "Initialized. Service name = $serviceName"
        )
    }

    // ====================================================
    // START HOST
    // ====================================================

    fun startServer(
        port: Int = DEFAULT_PORT
    ) {

        ioScope.launch {

            try {

                // Don't start another server
                // if one is already running.
                if (
                    serverSocket != null &&
                    serverSocket?.isClosed == false
                ) {
                    Log.d(
                        TAG,
                        "Server already running"
                    )
                    return@launch
                }

                acquireMulticastLock()

                serverSocket = ServerSocket(port)

                registerService(port)

                updateConnecting("Host active - waiting for device...")

                Log.d(TAG, "Waiting for TCP client on port $port")

                val client = serverSocket?.accept()
                    ?: return@launch

                Log.d(
                    TAG,
                    "TCP client accepted: ${client.inetAddress.hostAddress}"
                )

                socket?.close()

                socket = client.apply {
                    tcpNoDelay = true
                    keepAlive = true
                }

                updateConnected(
                    client.inetAddress.hostAddress ?: "Unknown"
                )

                stopDiscovery()
                startListening()


            } catch (e: Exception) {

                Log.e(
                    TAG,
                    "Server error",
                    e
                )

                sendError(
                    "Server failed: ${e.message}"
                )
            }
        }
    }

    // ====================================================
    // REGISTER iTANTRA SERVICE
    // ====================================================

    private fun registerService(
        port: Int
    ) {

        val manager =
            nsdManager ?: return

        // Prevent duplicate registration.
        registrationListener?.let {
            runCatching {
                manager.unregisterService(it)
            }
        }

        val serviceInfo =
            NsdServiceInfo().apply {

                serviceName =
                    this@SocketManager.serviceName

                serviceType =
                    SERVICE_TYPE

                setPort(port)
            }

        registeredServiceName =
            serviceInfo.serviceName

        registrationListener =
            object :
                NsdManager.RegistrationListener {

                override fun onServiceRegistered(
                    registeredInfo: NsdServiceInfo
                ) {

                    registeredServiceName =
                        registeredInfo.serviceName

                    Log.d(
                        TAG,
                        "iTantra service registered: " +
                                registeredInfo.serviceName
                    )
                }

                override fun onRegistrationFailed(
                    serviceInfo: NsdServiceInfo,
                    errorCode: Int
                ) {

                    Log.e(
                        TAG,
                        "NSD registration failed: $errorCode"
                    )
                }

                override fun onServiceUnregistered(
                    serviceInfo: NsdServiceInfo
                ) {

                    Log.d(
                        TAG,
                        "iTantra service unregistered"
                    )
                }

                override fun onUnregistrationFailed(
                    serviceInfo: NsdServiceInfo,
                    errorCode: Int
                ) {

                    Log.e(
                        TAG,
                        "NSD unregistration failed: $errorCode"
                    )
                }
            }

        manager.registerService(
            serviceInfo,
            NsdManager.PROTOCOL_DNS_SD,
            registrationListener
        )
    }

    // ====================================================
    // DISCOVERY
    // ====================================================

    fun startDiscovery() {
        discoverDevices()
    }

    fun discoverDevices() {

        val manager =
            nsdManager ?: return

        stopDiscovery()

        acquireMulticastLock()

        updateConnecting(
            "Searching for nearby iTantra devices..."
        )

        discoveryListener =
            object :
                NsdManager.DiscoveryListener {

                override fun onDiscoveryStarted(
                    serviceType: String
                ) {

                    Log.d(
                        TAG,
                        "iTantra discovery started"
                    )
                }

                override fun onServiceFound(
                    serviceInfo: NsdServiceInfo
                ) {

                    Log.d(
                        TAG,
                        "Service found: " +
                                "${serviceInfo.serviceName} " +
                                "${serviceInfo.serviceType}"
                    )

                    /*
                     * Only accept:
                     *
                     * _itantra._tcp.
                     *
                     * and names beginning with:
                     *
                     * iTantra-
                     *
                     * This removes unrelated NSD services.
                     */
                    if (
                        serviceInfo.serviceType ==
                        SERVICE_TYPE &&
                        serviceInfo.serviceName
                            .startsWith(SERVICE_PREFIX)
                    ) {

                        /*
                         * Don't discover ourselves.
                         */
                        if (
                            serviceInfo.serviceName ==
                            serviceName
                        ) {
                            return
                        }

                        resolveService(
                            serviceInfo
                        )
                    }
                }

                override fun onServiceLost(
                    serviceInfo: NsdServiceInfo
                ) {

                    Log.d(
                        TAG,
                        "Service lost: " +
                                serviceInfo.serviceName
                    )
                }

                override fun onDiscoveryStopped(
                    serviceType: String
                ) {

                    Log.d(
                        TAG,
                        "Discovery stopped"
                    )

                    releaseMulticastLock()
                }

                override fun onStartDiscoveryFailed(
                    serviceType: String,
                    errorCode: Int
                ) {

                    Log.e(
                        TAG,
                        "Discovery failed: $errorCode"
                    )

                    sendError(
                        "Discovery failed: $errorCode"
                    )

                    stopDiscovery()
                }

                override fun onStopDiscoveryFailed(
                    serviceType: String,
                    errorCode: Int
                ) {

                    Log.e(
                        TAG,
                        "Stop discovery failed: $errorCode"
                    )
                }
            }

        manager.discoverServices(
            SERVICE_TYPE,
            NsdManager.PROTOCOL_DNS_SD,
            discoveryListener
        )
    }

    // ====================================================
    // RESOLVE DEVICE
    // ====================================================

    private fun resolveService(serviceInfo: NsdServiceInfo) {

        val manager = nsdManager ?: return

        Log.d(
            TAG,
            "Resolving service: ${serviceInfo.serviceName}"
        )

        manager.resolveService(
            serviceInfo,
            object : NsdManager.ResolveListener {

                override fun onResolveFailed(
                    serviceInfo: NsdServiceInfo,
                    errorCode: Int
                ) {
                    Log.e(
                        TAG,
                        "Resolve failed: " +
                                "${serviceInfo.serviceName}, error=$errorCode"
                    )

                    _connectionStatus.value =
                        ConnectionState.Error(
                            "Could not resolve device"
                        )
                }

                override fun onServiceResolved(
                    resolvedInfo: NsdServiceInfo
                ) {

                    Log.d(
                        TAG,
                        "Service resolved: " +
                                "${resolvedInfo.serviceName}, " +
                                "host=${resolvedInfo.host}, " +
                                "port=${resolvedInfo.port}"
                    )

                    handleDeviceFound(resolvedInfo)
                }
            }
        )
    }

    private fun handleDeviceFound(
        serviceInfo: NsdServiceInfo
    ) {

        if (
            serviceInfo.serviceName ==
            serviceName
        ) {
            return
        }

        ioScope.launch {

            _discoveredDevices.emit(
                serviceInfo
            )
        }

        Log.d(
            TAG,
            "iTantra device available: " +
                    serviceInfo.serviceName +
                    " @ " +
                    serviceInfo.host?.hostAddress
        )
    }

    // ====================================================
    // CONNECT
    // ====================================================

    fun connectToDevice(serviceInfo: NsdServiceInfo) {

        Log.d(
            TAG,
            "Connect requested: name=${serviceInfo.serviceName}, " +
                    "host=${serviceInfo.host}, " +
                    "port=${serviceInfo.port}"
        )

        val host = serviceInfo.host?.hostAddress
        val port = serviceInfo.port

        if (host.isNullOrBlank()) {
            Log.e(TAG, "Device host address is NULL. Service was not resolved.")

            _connectionStatus.value =
                ConnectionState.Error("Device address not resolved")

            return
        }

        if (port <= 0) {
            Log.e(TAG, "Invalid device port: $port")

            _connectionStatus.value =
                ConnectionState.Error("Invalid device port")

            return
        }

        Log.d(
            TAG,
            "Connecting to resolved device: $host:$port"
        )

        connect(host, port)
    }

    fun connect(ip: String, port: Int) {
        ioScope.launch {
            try {
                updateConnecting("Connecting to $ip:$port...")

                Log.d(TAG, "Trying TCP connection to $ip:$port")

                socket?.close()

                val newSocket = Socket()
                newSocket.tcpNoDelay = true
                newSocket.keepAlive = true

                newSocket.connect(
                    java.net.InetSocketAddress(ip, port),
                    5000
                )

                socket = newSocket

                Log.d(TAG, "TCP connection SUCCESS: $ip:$port")

                updateConnected(ip)

                stopDiscovery()
                startListening()

            } catch (e: Exception) {
                Log.e(TAG, "TCP CONNECTION FAILED", e)

                socket?.close()
                socket = null

                sendError(
                    "Connection failed: ${e.javaClass.simpleName}: ${e.message}"
                )
            }
        }
    }
    // ====================================================
    // LISTEN
    // ====================================================

    private fun startListening() {

        ioScope.launch {

            val currentSocket =
                socket ?: return@launch

            try {

                val input =
                    DataInputStream(
                        currentSocket.getInputStream()
                    )

                while (
                    !currentSocket.isClosed
                ) {

                    val length =
                        input.readInt()

                    if (
                        length <= 0 ||
                        length > MAX_PACKET_SIZE
                    ) {

                        throw IOException(
                            "Invalid packet length: $length"
                        )
                    }

                    val packet =
                        ByteArray(length)

                    input.readFully(packet)

                    _receivedPackets.emit(
                        packet
                    )

                    Log.d(
                        TAG,
                        "Packet received: ${packet.size} bytes"
                    )
                }

            } catch (e: Exception) {

                if (
                    !currentSocket.isClosed
                ) {

                    Log.e(
                        TAG,
                        "Connection lost",
                        e
                    )

                    socket = null

                    updateDisconnected()
                }
            }
        }
    }

    // ====================================================
    // SEND PACKET
    // ====================================================

    fun sendPacket(
        packet: ByteArray
    ) {

        if (packet.isEmpty()) {
            return
        }

        if (
            packet.size >
            MAX_PACKET_SIZE
        ) {

            sendError(
                "Packet too large: ${packet.size} bytes"
            )

            return
        }

        ioScope.launch {

            try {

                val currentSocket =
                    socket

                if (
                    currentSocket == null ||
                    currentSocket.isClosed
                ) {

                    sendError(
                        "Not connected"
                    )

                    return@launch
                }

                val output =
                    DataOutputStream(
                        currentSocket.getOutputStream()
                    )

                output.writeInt(
                    packet.size
                )

                output.write(packet)

                output.flush()

                Log.d(
                    TAG,
                    "Packet sent: ${packet.size} bytes"
                )

            } catch (e: Exception) {

                Log.e(
                    TAG,
                    "Packet send failed",
                    e
                )

                sendError(
                    "Packet send failed: ${e.message}"
                )
            }
        }
    }

    // ====================================================
    // TEXT MESSAGE
    // ====================================================

    fun sendMessage(
        message: String
    ) {

        sendPacket(
            message.toByteArray(
                Charsets.UTF_8
            )
        )
    }

    // ====================================================
    // DISCONNECT
    // ====================================================

    fun disconnect() {

        ioScope.launch {

            try {

                stopDiscovery()

                registrationListener?.let {
                    runCatching {
                        nsdManager?.unregisterService(it)
                    }
                }

                registrationListener = null
                registeredServiceName = null

                socket?.close()
                socket = null

                serverSocket?.close()
                serverSocket = null

                updateDisconnected()

                Log.d(
                    TAG,
                    "Disconnected"
                )

            } catch (e: Exception) {

                Log.e(
                    TAG,
                    "Disconnect error",
                    e
                )
            }
        }
    }

    // ====================================================
    // STOP DISCOVERY
    // ====================================================

    fun stopDiscovery() {

        discoveryListener?.let {

            runCatching {
                nsdManager?.stopServiceDiscovery(it)
            }

            discoveryListener = null
        }

        releaseMulticastLock()
    }

    // ====================================================
    // STATE
    // ====================================================

    private fun updateConnecting(
        status: String
    ) {

        _connectionStatus.value =
            ConnectionState.Connecting(
                status
            )

        Log.d(
            TAG,
            "CONNECTING: $status"
        )
    }

    private fun updateConnected(
        ip: String
    ) {

        _connectionStatus.value =
            ConnectionState.Connected(
                ip
            )

        Log.d(
            TAG,
            "CONNECTED: $ip"
        )
    }

    private fun updateDisconnected() {

        _connectionStatus.value =
            ConnectionState.Disconnected

        Log.d(
            TAG,
            "DISCONNECTED"
        )
    }

    private fun sendError(
        error: String
    ) {

        _connectionStatus.value =
            ConnectionState.Error(
                error
            )

        Log.e(
            TAG,
            error
        )
    }

    // ====================================================
    // MULTICAST
    // ====================================================

    private fun acquireMulticastLock() {

        if (
            multicastLock?.isHeld == false
        ) {

            runCatching {
                multicastLock?.acquire()
            }
        }
    }

    private fun releaseMulticastLock() {

        if (
            multicastLock?.isHeld == true
        ) {

            runCatching {
                multicastLock?.release()
            }
        }
    }

    // ====================================================
    // CONNECTION CHECK
    // ====================================================

    fun isConnected(): Boolean {

        return socket?.let {
            it.isConnected &&
                    !it.isClosed
        } == true
    }
}