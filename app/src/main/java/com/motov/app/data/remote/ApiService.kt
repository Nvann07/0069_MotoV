package com.motov.app.data.remote

import com.motov.app.data.model.*
import retrofit2.Call
import retrofit2.Response
import retrofit2.http.*

interface ApiService {
    @POST("api/auth/login")
    suspend fun login(@Body body: LoginRequest): TokenResponse

    @POST("api/auth/register")
    suspend fun register(@Body body: RegisterRequest): User

    @GET("api/auth/me")
    suspend fun me(): User

    @POST("api/auth/logout")
    suspend fun logout(@Body body: RefreshRequest): Response<Unit>

    // Dipakai oleh authenticator, jadi tidak suspend
    @POST("api/auth/refresh")
    fun refresh(@Body body: RefreshRequest): Call<TokenResponse>
}package com.motov.app.data.remote

import com.motov.app.data.model.*
import retrofit2.Call
import retrofit2.Response
import retrofit2.http.*

interface ApiService {
    @POST("api/auth/login")
    suspend fun login(@Body body: LoginRequest): TokenResponse

    @POST("api/auth/register")
    suspend fun register(@Body body: RegisterRequest): User

    @GET("api/auth/me")
    suspend fun me(): User

    @POST("api/auth/logout")
    suspend fun logout(@Body body: RefreshRequest): Response<Unit>

    // Dipakai oleh authenticator, jadi tidak suspend
    @POST("api/auth/refresh")
    fun refresh(@Body body: RefreshRequest): Call<TokenResponse>
}