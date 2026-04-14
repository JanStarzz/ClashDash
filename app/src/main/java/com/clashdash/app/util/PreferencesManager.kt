package com.clashdash.app.util

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import com.clashdash.app.data.model.ServerConfig
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "clash_dash_prefs")

class PreferencesManager(private val context: Context) {

    companion object {
        val KEY_SERVER_NAME = stringPreferencesKey("server_name")
        val KEY_SERVER_HOST = stringPreferencesKey("server_host")
        val KEY_SERVER_PORT = intPreferencesKey("server_port")
        val KEY_SERVER_SECRET = stringPreferencesKey("server_secret")
        val KEY_SERVER_HTTPS = booleanPreferencesKey("server_https")
    }

    val serverConfig: Flow<ServerConfig> = context.dataStore.data.map { prefs ->
        ServerConfig(
            name = prefs[KEY_SERVER_NAME] ?: "My Clash",
            host = prefs[KEY_SERVER_HOST] ?: "",
            port = prefs[KEY_SERVER_PORT] ?: 9090,
            secret = prefs[KEY_SERVER_SECRET] ?: "",
            https = prefs[KEY_SERVER_HTTPS] ?: false
        )
    }

    suspend fun saveServerConfig(config: ServerConfig) {
        context.dataStore.edit { prefs ->
            prefs[KEY_SERVER_NAME] = config.name
            prefs[KEY_SERVER_HOST] = config.host
            prefs[KEY_SERVER_PORT] = config.port
            prefs[KEY_SERVER_SECRET] = config.secret
            prefs[KEY_SERVER_HTTPS] = config.https
        }
    }
}
