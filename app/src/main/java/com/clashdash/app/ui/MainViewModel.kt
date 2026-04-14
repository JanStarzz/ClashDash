package com.clashdash.app.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.clashdash.app.data.model.*
import com.clashdash.app.data.repository.ClashRepository
import com.clashdash.app.util.PreferencesManager
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val prefs = PreferencesManager(application)

    private val _serverConfig = MutableStateFlow(ServerConfig())
    val serverConfig: StateFlow<ServerConfig> = _serverConfig.asStateFlow()

    private var repository: ClashRepository? = null

    private val _isConnected = MutableStateFlow(false)
    val isConnected: StateFlow<Boolean> = _isConnected.asStateFlow()

    private val _version = MutableStateFlow<ClashVersion?>(null)
    val version: StateFlow<ClashVersion?> = _version.asStateFlow()

    private val _config = MutableStateFlow<ClashConfig?>(null)
    val config: StateFlow<ClashConfig?> = _config.asStateFlow()

    private val _proxyGroups = MutableStateFlow<List<ProxyGroup>>(emptyList())
    val proxyGroups: StateFlow<List<ProxyGroup>> = _proxyGroups.asStateFlow()

    private val _allProxies = MutableStateFlow<Map<String, ProxyGroup>>(emptyMap())
    val allProxies: StateFlow<Map<String, ProxyGroup>> = _allProxies.asStateFlow()

    private val _connections = MutableStateFlow<ConnectionsResponse?>(null)
    val connections: StateFlow<ConnectionsResponse?> = _connections.asStateFlow()

    private val _rules = MutableStateFlow<List<Rule>>(emptyList())
    val rules: StateFlow<List<Rule>> = _rules.asStateFlow()

    private val _logs = MutableStateFlow<List<LogEntry>>(emptyList())
    val logs: StateFlow<List<LogEntry>> = _logs.asStateFlow()

    private val _trafficUp = MutableStateFlow(0L)
    val trafficUp: StateFlow<Long> = _trafficUp.asStateFlow()

    private val _trafficDown = MutableStateFlow(0L)
    val trafficDown: StateFlow<Long> = _trafficDown.asStateFlow()

    private val _delayResults = MutableStateFlow<Map<String, Int>>(emptyMap())
    val delayResults: StateFlow<Map<String, Int>> = _delayResults.asStateFlow()

    private val _snackbarMessage = MutableSharedFlow<String>()
    val snackbarMessage: SharedFlow<String> = _snackbarMessage.asSharedFlow()

    private var trafficJob: Job? = null
    private var logsJob: Job? = null
    private var connectionsJob: Job? = null
    private var refreshJob: Job? = null

    init {
        viewModelScope.launch {
            prefs.serverConfig.collect { config ->
                _serverConfig.value = config
                if (config.host.isNotBlank()) {
                    connect(config)
                }
            }
        }
    }

    fun saveConfig(config: ServerConfig) {
        viewModelScope.launch {
            prefs.saveServerConfig(config)
            connect(config)
        }
    }

    private fun connect(config: ServerConfig) {
        // Cancel existing jobs
        trafficJob?.cancel()
        logsJob?.cancel()
        connectionsJob?.cancel()
        refreshJob?.cancel()

        repository = ClashRepository(config)
        _isConnected.value = false

        viewModelScope.launch {
            repository?.getVersion()?.onSuccess {
                _version.value = it
                _isConnected.value = true
                startStreams()
                refreshData()
            }?.onFailure {
                _isConnected.value = false
                _snackbarMessage.emit("连接失败: ${it.message}")
            }
        }
    }

    private fun startStreams() {
        val repo = repository ?: return

        trafficJob = viewModelScope.launch {
            repo.trafficFlow().collect { traffic ->
                _trafficUp.value = traffic.up
                _trafficDown.value = traffic.down
            }
        }

        logsJob = viewModelScope.launch {
            repo.logsFlow().collect { log ->
                _logs.value = (_logs.value + log).takeLast(500)
            }
        }

        connectionsJob = viewModelScope.launch {
            repo.connectionsFlow().collect { conns ->
                _connections.value = conns
            }
        }

        // Periodic refresh for proxies
        refreshJob = viewModelScope.launch {
            while (true) {
                refreshProxies()
                delay(10000)
            }
        }
    }

    private fun refreshData() {
        viewModelScope.launch {
            repository?.getConfigs()?.onSuccess { _config.value = it }
            repository?.getRules()?.onSuccess { _rules.value = it.rules }
            refreshProxies()
        }
    }

    private suspend fun refreshProxies() {
        repository?.getProxies()?.onSuccess { response ->
            _allProxies.value = response.proxies
            _proxyGroups.value = response.proxies.values
                .filter { it.type == "Selector" || it.type == "URLTest" || it.type == "Fallback" || it.type == "LoadBalance" }
                .sortedBy { it.name }
        }
    }

    fun changeMode(mode: String) {
        viewModelScope.launch {
            repository?.patchConfigs(ConfigPatch(mode = mode))?.onSuccess {
                repository?.getConfigs()?.onSuccess { _config.value = it }
                _snackbarMessage.emit("已切换到${when(mode) {
                    "rule" -> "规则模式"
                    "global" -> "全局模式"
                    "direct" -> "直连模式"
                    else -> mode
                }}")
            }
        }
    }

    fun selectProxy(group: String, proxy: String) {
        viewModelScope.launch {
            repository?.selectProxy(group, proxy)?.onSuccess {
                refreshProxies()
                _snackbarMessage.emit("已选择: $proxy")
            }?.onFailure {
                _snackbarMessage.emit("切换失败: ${it.message}")
            }
        }
    }

    fun testDelay(proxyName: String) {
        viewModelScope.launch {
            repository?.getProxyDelay(proxyName)?.onSuccess {
                _delayResults.value = _delayResults.value + (proxyName to it.delay)
            }?.onFailure {
                _delayResults.value = _delayResults.value + (proxyName to 0)
            }
        }
    }

    fun closeConnection(id: String) {
        viewModelScope.launch {
            repository?.closeConnection(id)
        }
    }

    fun closeAllConnections() {
        viewModelScope.launch {
            repository?.closeAllConnections()?.onSuccess {
                _snackbarMessage.emit("已关闭所有连接")
            }
        }
    }

    fun clearLogs() {
        _logs.value = emptyList()
    }

    fun reconnect() {
        val config = _serverConfig.value
        if (config.host.isNotBlank()) {
            connect(config)
        }
    }
}
