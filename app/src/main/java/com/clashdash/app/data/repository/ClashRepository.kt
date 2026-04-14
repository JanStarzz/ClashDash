package com.clashdash.app.data.repository

import com.clashdash.app.data.api.ClashApi
import com.clashdash.app.data.model.*
import com.google.gson.Gson
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.delay
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

class ClashRepository(private val config: ServerConfig) {

    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .apply {
            if (config.secret.isNotBlank()) {
                addInterceptor { chain ->
                    val request = chain.request().newBuilder()
                        .addHeader("Authorization", "Bearer ${config.secret}")
                        .build()
                    chain.proceed(request)
                }
            }
        }
        .build()

    private val retrofit = Retrofit.Builder()
        .baseUrl(config.baseUrl + "/")
        .client(okHttpClient)
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    val api: ClashApi = retrofit.create(ClashApi::class.java)

    private val gson = Gson()

    suspend fun getVersion() = runCatching { api.getVersion() }
    suspend fun getConfigs() = runCatching { api.getConfigs() }
    suspend fun patchConfigs(patch: ConfigPatch) = runCatching { api.patchConfigs(patch) }
    suspend fun getProxies() = runCatching { api.getProxies() }
    suspend fun selectProxy(group: String, proxy: String) = runCatching {
        api.selectProxy(group, mapOf("name" to proxy))
    }
    suspend fun getProxyDelay(name: String) = runCatching { api.getProxyDelay(name) }
    suspend fun getRules() = runCatching { api.getRules() }
    suspend fun getConnections() = runCatching { api.getConnections() }
    suspend fun closeAllConnections() = runCatching { api.closeAllConnections() }
    suspend fun closeConnection(id: String) = runCatching { api.closeConnection(id) }
    suspend fun getProviders() = runCatching { api.getProviders() }
    suspend fun updateProvider(name: String) = runCatching { api.updateProvider(name) }
    suspend fun healthCheckProvider(name: String) = runCatching { api.healthCheckProvider(name) }

    fun trafficFlow(): Flow<TrafficData> = flow {
        val wsClient = OkHttpClient.Builder()
            .readTimeout(0, TimeUnit.SECONDS)
            .apply {
                if (config.secret.isNotBlank()) {
                    addInterceptor { chain ->
                        val request = chain.request().newBuilder()
                            .addHeader("Authorization", "Bearer ${config.secret}")
                            .build()
                        chain.proceed(request)
                    }
                }
            }
            .build()

        val request = Request.Builder()
            .url("${config.baseUrl}/traffic")
            .build()

        try {
            val response: Response = wsClient.newCall(request).execute()
            val source = response.body?.source() ?: return@flow
            while (!source.exhausted()) {
                val line = source.readUtf8Line() ?: break
                try {
                    val data = gson.fromJson(line, TrafficData::class.java)
                    emit(data)
                } catch (_: Exception) {}
            }
        } catch (_: Exception) {}
    }.flowOn(Dispatchers.IO)

    fun logsFlow(level: String = "info"): Flow<LogEntry> = flow {
        val wsClient = OkHttpClient.Builder()
            .readTimeout(0, TimeUnit.SECONDS)
            .apply {
                if (config.secret.isNotBlank()) {
                    addInterceptor { chain ->
                        val request = chain.request().newBuilder()
                            .addHeader("Authorization", "Bearer ${config.secret}")
                            .build()
                        chain.proceed(request)
                    }
                }
            }
            .build()

        val request = Request.Builder()
            .url("${config.baseUrl}/logs?level=$level")
            .build()

        try {
            val response: Response = wsClient.newCall(request).execute()
            val source = response.body?.source() ?: return@flow
            while (!source.exhausted()) {
                val line = source.readUtf8Line() ?: break
                try {
                    val entry = gson.fromJson(line, LogEntry::class.java)
                    emit(entry)
                } catch (_: Exception) {}
            }
        } catch (_: Exception) {}
    }.flowOn(Dispatchers.IO)

    fun connectionsFlow(): Flow<ConnectionsResponse> = flow {
        while (true) {
            getConnections().onSuccess { emit(it) }
            delay(1000)
        }
    }.flowOn(Dispatchers.IO)
}
