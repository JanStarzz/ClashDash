package com.clashdash.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.viewmodel.compose.viewModel
import com.clashdash.app.ui.MainViewModel
import com.clashdash.app.ui.screens.*
import com.clashdash.app.ui.theme.ClashDashTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ClashDashTheme {
                ClashDashApp()
            }
        }
    }
}

enum class Screen(
    val title: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    Overview("概览", Icons.Filled.Dashboard, Icons.Outlined.Dashboard),
    Proxies("代理", Icons.Filled.Lan, Icons.Outlined.Lan),
    Connections("连接", Icons.Filled.Cable, Icons.Outlined.Cable),
    Rules("规则", Icons.Filled.Rule, Icons.Outlined.Rule),
    Logs("日志", Icons.Filled.Terminal, Icons.Outlined.Terminal),
    Settings("设置", Icons.Filled.Settings, Icons.Outlined.Settings)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ClashDashApp(viewModel: MainViewModel = viewModel()) {
    var currentScreen by remember { mutableStateOf(Screen.Overview) }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    val serverConfig by viewModel.serverConfig.collectAsState()
    val isConnected by viewModel.isConnected.collectAsState()
    val version by viewModel.version.collectAsState()
    val config by viewModel.config.collectAsState()
    val proxyGroups by viewModel.proxyGroups.collectAsState()
    val allProxies by viewModel.allProxies.collectAsState()
    val connections by viewModel.connections.collectAsState()
    val rules by viewModel.rules.collectAsState()
    val logs by viewModel.logs.collectAsState()
    val trafficUp by viewModel.trafficUp.collectAsState()
    val trafficDown by viewModel.trafficDown.collectAsState()
    val delayResults by viewModel.delayResults.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.snackbarMessage.collect { message ->
            snackbarHostState.showSnackbar(message, duration = SnackbarDuration.Short)
        }
    }

    // If no server configured, go to settings
    LaunchedEffect(serverConfig) {
        if (serverConfig.host.isBlank()) {
            currentScreen = Screen.Settings
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = currentScreen.title,
                        style = MaterialTheme.typography.titleLarge
                    )
                },
                actions = {
                    if (currentScreen != Screen.Settings) {
                        IconButton(onClick = { viewModel.reconnect() }) {
                            Icon(Icons.Default.Refresh, contentDescription = "刷新")
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface
            ) {
                Screen.entries.forEach { screen ->
                    NavigationBarItem(
                        selected = currentScreen == screen,
                        onClick = { currentScreen = screen },
                        icon = {
                            Icon(
                                if (currentScreen == screen) screen.selectedIcon else screen.unselectedIcon,
                                contentDescription = screen.title
                            )
                        },
                        label = { Text(screen.title, style = MaterialTheme.typography.labelSmall) }
                    )
                }
            }
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            when (currentScreen) {
                Screen.Overview -> OverviewScreen(
                    version = version,
                    config = config,
                    trafficUp = trafficUp,
                    trafficDown = trafficDown,
                    connections = connections,
                    onModeChange = viewModel::changeMode,
                    isConnected = isConnected
                )
                Screen.Proxies -> ProxiesScreen(
                    proxyGroups = proxyGroups,
                    allProxies = allProxies,
                    onSelectProxy = viewModel::selectProxy,
                    onTestDelay = viewModel::testDelay,
                    delayResults = delayResults
                )
                Screen.Connections -> ConnectionsScreen(
                    connections = connections,
                    onCloseConnection = viewModel::closeConnection,
                    onCloseAll = viewModel::closeAllConnections
                )
                Screen.Rules -> RulesScreen(rules = rules)
                Screen.Logs -> LogsScreen(
                    logs = logs,
                    onClearLogs = viewModel::clearLogs
                )
                Screen.Settings -> SettingsScreen(
                    currentConfig = serverConfig,
                    onSave = { config ->
                        viewModel.saveConfig(config)
                        scope.launch {
                            snackbarHostState.showSnackbar("配置已保存")
                        }
                        currentScreen = Screen.Overview
                    }
                )
            }
        }
    }
}
