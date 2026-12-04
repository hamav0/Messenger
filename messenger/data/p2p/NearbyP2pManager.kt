package com.hamav.messenger.data.p2p

import android.content.Context
import android.util.Log
import com.google.android.gms.nearby.Nearby
import com.google.android.gms.nearby.connection.AdvertisingOptions
import com.google.android.gms.nearby.connection.ConnectionInfo
import com.google.android.gms.nearby.connection.ConnectionLifecycleCallback
import com.google.android.gms.nearby.connection.ConnectionResolution
import com.google.android.gms.nearby.connection.ConnectionsStatusCodes
import com.google.android.gms.nearby.connection.DiscoveredEndpointInfo
import com.google.android.gms.nearby.connection.DiscoveryOptions
import com.google.android.gms.nearby.connection.EndpointDiscoveryCallback
import com.google.android.gms.nearby.connection.Payload
import com.google.android.gms.nearby.connection.PayloadCallback
import com.google.android.gms.nearby.connection.PayloadTransferUpdate
import com.google.android.gms.nearby.connection.Strategy
import com.hamav.messenger.crypto.P2pCryptoSession
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

@Serializable
sealed interface P2pPacket {
    @Serializable
    data class Handshake(
        val userId: String,
        val displayName: String,
        val publicKeyBase64: String
    ) : P2pPacket

    @Serializable
    data class ChatMessage(
        val messageId: String,
        val chatId: String,
        val senderId: String,
        val senderName: String,
        val cipherText: String,
        val baseHash: String,
        val timestampMillis: Long
    ) : P2pPacket

    @Serializable
    data class DeliveryAck(
        val messageId: String
    ) : P2pPacket
}

data class DiscoveredPeer(
    val endpointId: String,
    val endpointName: String,
    val isConnected: Boolean = false,
    val safetyEmojis: String? = null
)


class NearbyP2pManager(
    context: Context,
    private val onIncomingPacket: (endpointId: String, packet: P2pPacket) -> Unit,
    private val onSessionReady: (endpointId: String) -> Unit = {}
) {
    private val connectionsClient = Nearby.getConnectionsClient(context.applicationContext)
    private val json = Json { ignoreUnknownKeys = true }

    private val sessionsByEndpoint = mutableMapOf<String, P2pCryptoSession>()

    private val _peers = MutableStateFlow<Map<String, DiscoveredPeer>>(emptyMap())
    val peers: StateFlow<Map<String, DiscoveredPeer>> = _peers.asStateFlow()

    private val _isScanning = MutableStateFlow(false)
    val isScanning: StateFlow<Boolean> = _isScanning.asStateFlow()

    private var localUserId: String = "user_local"
    private var localDisplayName: String = "User"

    fun startMesh(userId: String, displayName: String) {
        localUserId = userId
        localDisplayName = displayName
        _isScanning.value = true

        val advOptions = AdvertisingOptions.Builder()
            .setStrategy(Strategy.P2P_CLUSTER)
            .build()

        val discOptions = DiscoveryOptions.Builder()
            .setStrategy(Strategy.P2P_CLUSTER)
            .build()

        connectionsClient.startAdvertising(
            displayName,
            SERVICE_ID,
            connectionLifecycleCallback,
            advOptions
        ).addOnFailureListener { e ->
            Log.e(TAG, "Advertising failed", e)
        }

        connectionsClient.startDiscovery(
            SERVICE_ID,
            endpointDiscoveryCallback,
            discOptions
        ).addOnFailureListener { e ->
            Log.e(TAG, "Discovery failed", e)
        }
    }

    fun stopMesh() {
        _isScanning.value = false
        connectionsClient.stopAdvertising()
        connectionsClient.stopDiscovery()
        connectionsClient.stopAllEndpoints()
        sessionsByEndpoint.clear()
        _peers.value = emptyMap()
    }

    fun connectToPeer(endpointId: String) {
        // Останавливаем discovery на момент коннекта, чтобы Wi-Fi/BT не тратил ресурс на сканирование
        connectionsClient.stopDiscovery()
        connectionsClient.requestConnection(
            localDisplayName,
            endpointId,
            connectionLifecycleCallback
        ).addOnFailureListener { e ->
            Log.e(TAG, "requestConnection failed", e)
        }
    }

    fun sendPacket(endpointId: String, packet: P2pPacket): Boolean {
        val rawJson = json.encodeToString(packet)
        val payloadBytes = if (packet is P2pPacket.Handshake) {
            byteArrayOf(0x00) + rawJson.toByteArray(Charsets.UTF_8)
        } else {
            val session = sessionsByEndpoint[endpointId] ?: return false
            if (!session.isReady()) return false
            byteArrayOf(0x01) + session.encryptWirePayload(rawJson)
        }
        connectionsClient.sendPayload(endpointId, Payload.fromBytes(payloadBytes))
        return true
    }

    fun broadcastPacket(packet: P2pPacket): Boolean {
        var sentToAny = false
        _peers.value.values
            .filter { it.isConnected }
            .forEach { peer ->
                if (sendPacket(peer.endpointId, packet)) {
                    sentToAny = true
                }
            }
        return sentToAny
    }

    private val endpointDiscoveryCallback = object : EndpointDiscoveryCallback() {
        override fun onEndpointFound(endpointId: String, info: DiscoveredEndpointInfo) {
            _peers.update { current ->
                val existing = current[endpointId]
                current + (endpointId to DiscoveredPeer(
                    endpointId = endpointId,
                    endpointName = info.endpointName,
                    isConnected = existing?.isConnected ?: false
                ))
            }
        }

        override fun onEndpointLost(endpointId: String) {
            _peers.update { current ->
                val existing = current[endpointId]
                if (existing?.isConnected == true) current else current - endpointId
            }
        }
    }

    private val connectionLifecycleCallback = object : ConnectionLifecycleCallback() {
        override fun onConnectionInitiated(endpointId: String, info: ConnectionInfo) {
            sessionsByEndpoint[endpointId] = P2pCryptoSession()
            _peers.update { current ->
                current + (endpointId to DiscoveredPeer(endpointId, info.endpointName, false))
            }
            connectionsClient.acceptConnection(endpointId, payloadCallback)
        }

        override fun onConnectionResult(endpointId: String, result: ConnectionResolution) {
            if (result.status.statusCode == ConnectionsStatusCodes.STATUS_OK) {
                _peers.update { current ->
                    val existing = current[endpointId] ?: DiscoveredPeer(endpointId, endpointId)
                    current + (endpointId to existing.copy(isConnected = true))
                }
                val session = sessionsByEndpoint[endpointId] ?: return
                sendPacket(
                    endpointId,
                    P2pPacket.Handshake(
                        userId = localUserId,
                        displayName = localDisplayName,
                        publicKeyBase64 = session.getPublicKeyBase64()
                    )
                )
            } else {
                sessionsByEndpoint.remove(endpointId)
            }
        }

        override fun onDisconnected(endpointId: String) {
            sessionsByEndpoint.remove(endpointId)
            _peers.update { current ->
                val existing = current[endpointId] ?: return@update current
                current + (endpointId to existing.copy(isConnected = false))
            }
        }
    }

    private val payloadCallback = object : PayloadCallback() {
        override fun onPayloadReceived(endpointId: String, payload: Payload) {
            val bytes = payload.asBytes() ?: return
            if (bytes.size < 2) return

            val flag = bytes[0]
            val body = bytes.copyOfRange(1, bytes.size)

            val plainJson = if (flag == 0x00.toByte()) {
                String(body, Charsets.UTF_8)
            } else {
                sessionsByEndpoint[endpointId]?.decryptWirePayload(body) ?: return
            }

            val packet = runCatching { json.decodeFromString<P2pPacket>(plainJson) }.getOrNull() ?: return
            if (packet is P2pPacket.Handshake) {
                val session = sessionsByEndpoint[endpointId]
                if (session != null) {
                    session.deriveSharedSecret(packet.publicKeyBase64)
                    val emojis = session.getSafetyEmojiCode()
                    _peers.update { current ->
                        val existing = current[endpointId] ?: DiscoveredPeer(endpointId, packet.displayName, true)
                        current + (endpointId to existing.copy(isConnected = true, safetyEmojis = emojis))
                    }
                    onSessionReady(endpointId)
                }
            }
            onIncomingPacket(endpointId, packet)
        }

        override fun onPayloadTransferUpdate(endpointId: String, update: PayloadTransferUpdate) = Unit
    }

    companion object {
        private const val TAG = "NearbyP2pManager"
        private const val SERVICE_ID = "com.hamav.messenger.p2p"
    }
}
