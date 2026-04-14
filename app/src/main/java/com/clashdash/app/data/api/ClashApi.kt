package com.clashdash.app.data.api

import com.clashdash.app.data.model.*
import retrofit2.Response
import retrofit2.http.*

interface ClashApi {

    @GET("version")
    suspend fun getVersion(): ClashVersion

    @GET("configs")
    suspend fun getConfigs(): ClashConfig

    @PATCH("configs")
    suspend fun patchConfigs(@Body config: ConfigPatch): Response<Unit>

    @GET("proxies")
    suspend fun getProxies(): ProxiesResponse

    @GET("proxies/{name}")
    suspend fun getProxy(@Path("name") name: String): ProxyGroup

    @PUT("proxies/{name}")
    suspend fun selectProxy(
        @Path("name") group: String,
        @Body body: Map<String, String>
    ): Response<Unit>

    @GET("proxies/{name}/delay")
    suspend fun getProxyDelay(
        @Path("name") name: String,
        @Query("timeout") timeout: Int = 5000,
        @Query("url") url: String = "https://www.gstatic.com/generate_204"
    ): DelayResult

    @GET("rules")
    suspend fun getRules(): RulesResponse

    @GET("connections")
    suspend fun getConnections(): ConnectionsResponse

    @DELETE("connections")
    suspend fun closeAllConnections(): Response<Unit>

    @DELETE("connections/{id}")
    suspend fun closeConnection(@Path("id") id: String): Response<Unit>

    @GET("providers/proxies")
    suspend fun getProviders(): ProvidersResponse

    @PUT("providers/proxies/{name}")
    suspend fun updateProvider(@Path("name") name: String): Response<Unit>

    @GET("providers/proxies/{name}/healthcheck")
    suspend fun healthCheckProvider(@Path("name") name: String): Response<Unit>
}
