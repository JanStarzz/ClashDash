package com.clashdash.app.data.model

import com.google.gson.annotations.SerializedName

// Clash version info
data class ClashVersion(
    val meta: Boolean = false,
    val version: String = ""
)

// Clash config
data class ClashConfig(
    val port: Int = 0,
    @SerializedName("socks-port") val socksPort: Int = 0,
    @SerializedName("redir-port") val redirPort: Int = 0,
    @SerializedName("tproxy-port") val tproxyPort: Int = 0,
    @SerializedName("mixed-port") val mixedPort: Int = 0,
    @SerializedName("allow-lan") val allowLan: Boolean = false,
    val mode: String = "rule",
    @SerializedName("log-level") val logLevel: String = "info"
)

data class ConfigPatch(
    val mode: String? = null,
    @SerializedName("allow-lan") val allowLan: Boolean? = null,
    @SerializedName("log-level") val logLevel: String? = null
)

// Proxy models
data class ProxiesResponse(
    val proxies: Map<String, ProxyGroup> = emptyMap()
)

data class ProxyGroup(
    val name: String = "",
    val type: String = "",
    val now: String? = null,
    val all: List<String>? = null,
    val history: List<ProxyHistory> = emptyList(),
    val udp: Boolean = false
)

data class ProxyHistory(
    val time: String = "",
    val delay: Int = 0
)

data class DelayResult(
    val delay: Int = 0
)

// Traffic
data class TrafficData(
    val up: Long = 0,
    val down: Long = 0
)

// Connections
data class ConnectionsResponse(
    val downloadTotal: Long = 0,
    val uploadTotal: Long = 0,
    val connections: List<Connection> = emptyList(),
    val memory: Long = 0
)

data class Connection(
    val id: String = "",
    val metadata: ConnectionMetadata = ConnectionMetadata(),
    val upload: Long = 0,
    val download: Long = 0,
    val start: String = "",
    val chains: List<String> = emptyList(),
    val rule: String = "",
    val rulePayload: String = ""
)

data class ConnectionMetadata(
    val network: String = "",
    val type: String = "",
    val sourceIP: String = "",
    val destinationIP: String = "",
    val sourcePort: String = "",
    val destinationPort: String = "",
    val host: String = "",
    val dnsMode: String = "",
    val processPath: String = ""
)

// Rules
data class RulesResponse(
    val rules: List<Rule> = emptyList()
)

data class Rule(
    val type: String = "",
    val payload: String = "",
    val proxy: String = ""
)

// Log
data class LogEntry(
    val type: String = "",
    val payload: String = ""
)

// Provider
data class ProvidersResponse(
    val providers: Map<String, Provider> = emptyMap()
)

data class Provider(
    val name: String = "",
    val type: String = "",
    val vehicleType: String = "",
    val updatedAt: String? = null,
    val subscriptionInfo: SubscriptionInfo? = null
)

data class SubscriptionInfo(
    val upload: Long = 0,
    val download: Long = 0,
    val total: Long = 0,
    val expire: Long = 0
)

// Server config saved by user
data class ServerConfig(
    val name: String = "My Clash",
    val host: String = "192.168.1.1",
    val port: Int = 9090,
    val secret: String = "",
    val https: Boolean = false
) {
    val baseUrl: String
        get() = "${if (https) "https" else "http"}://$host:$port"
}
