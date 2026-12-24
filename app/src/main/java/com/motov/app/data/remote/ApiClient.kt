package com.motov.app.data.remote

import com.motov.app.BuildConfig
import com.motov.app.data.local.TokenStore
import com.motov.app.data.model.RefreshRequest
import kotlinx.coroutines.runBlocking
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class ApiClient(private val store: TokenStore) {
    private val logging = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    private fun build(client: OkHttpClient) = Retrofit.Builder()
        .baseUrl(BuildConfig.BASE_URL)
        .client(client.newBuilder().addInterceptor(logging).build())
        .addConverterFactory(GsonConverterFactory.create())
        .build()
        .create(ApiService::class.java)

    private val refreshApi = build(OkHttpClient())

    val api: ApiService = build(
        OkHttpClient.Builder()
            .addInterceptor { chain ->
                val token = runBlocking { store.get() }?.access_token
                val request = if (token == null) chain.request() else chain.request().withToken(token)
                chain.proceed(request)
            }
            .authenticator { _, response -> renew(response) }
            .build()
    )

    private fun Request.withToken(token: String) =
        newBuilder().header("Authorization", "Bearer $token").build()

    // Dipanggil saat server membalas 401
    private fun renew(response: Response): Request? {
        val path = response.request.url.encodedPath
        if (path.endsWith("/login") || response.priorResponse != null) return null

        synchronized(this) {
            val session = runBlocking { store.get() } ?: return null
            // Token sudah diperbarui oleh permintaan lain
            if (response.request.header("Authorization") != "Bearer ${session.access_token}") {
                return response.request.withToken(session.access_token)
            }
            val result = refreshApi.refresh(RefreshRequest(session.refresh_token)).execute()
            val token = result.body()
            if (token == null) {
                if (result.code() == 401) runBlocking { store.clear() }
                return null
            }
            runBlocking { store.save(token) }
            return response.request.withToken(token.access_token)
        }
    }
}
