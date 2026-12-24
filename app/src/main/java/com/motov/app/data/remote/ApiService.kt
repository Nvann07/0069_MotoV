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

    @PUT("api/auth/me")
    suspend fun ubahProfil(@Body body: ProfilEditRequest): User

    @PUT("api/auth/me/password")
    suspend fun ubahPassword(@Body body: GantiPasswordRequest): Response<Unit>

    @POST("api/auth/logout")
    suspend fun logout(@Body body: RefreshRequest): Response<Unit>

    // Dipakai oleh authenticator, jadi tidak suspend
    @POST("api/auth/refresh")
    fun refresh(@Body body: RefreshRequest): Call<TokenResponse>

    @GET("api/motor")
    suspend fun motor(
        @Query("cari") cari: String? = null,
        @Query("merek") merek: String? = null,
        @Query("tipe") tipe: String? = null,
        @Query("status") status: String? = null,
        @Query("harga_min") hargaMin: Int? = null,
        @Query("harga_max") hargaMax: Int? = null,
        @Query("urut") urut: String? = "terbaru",
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 20
    ): MotorPage

    @GET("api/admin/dashboard")
    suspend fun dashboard(): Dashboard

    @GET("api/motor/{id}")
    suspend fun detailMotor(@Path("id") id: Int): MotorDetail

    @POST("api/pesanan")
    suspend fun buatPesanan(@Body body: PesananRequest): Pesanan

    @POST("api/pesanan/{id}/kirim")
    suspend fun kirimPesanan(@Path("id") id: Int): KirimResponse

    @GET("api/pesanan")
    suspend fun daftarPesanan(
        @Query("cari") cari: String? = null,
        @Query("status") status: String? = null,
        @Query("dari") dari: String? = null,
        @Query("sampai") sampai: String? = null
    ): List<PesananItem>

    @GET("api/pesanan/{id}")
    suspend fun detailPesanan(@Path("id") id: Int): PesananItem

    @PUT("api/pesanan/{id}")
    suspend fun ubahPesanan(@Path("id") id: Int, @Body body: PesananRequest): Pesanan

    @DELETE("api/pesanan/{id}")
    suspend fun hapusPesanan(@Path("id") id: Int): Response<Unit>

    // Endpoint Favorit
    @GET("api/favorit")
    suspend fun favorit(@Query("cari") cari: String? = null): List<FavoritItem>

    @POST("api/favorit")
    suspend fun tambahFavorit(@Body body: FavoritRequest): FavoritItem

    @PUT("api/favorit/{id}")
    suspend fun ubahFavorit(@Path("id") id: Int, @Body body: FavoritEditRequest): FavoritItem

    @DELETE("api/favorit/{id}")
    suspend fun hapusFavorit(@Path("id") id: Int): Response<Unit>

    // Endpoint Ulasan
    @GET("api/ulasan")
    suspend fun ulasan(
        @Query("motor_id") motorId: Int? = null,
        @Query("rating") rating: Int? = null,
        @Query("cari") cari: String? = null
    ): List<UlasanItem>

    @POST("api/ulasan")
    suspend fun tambahUlasan(@Body body: UlasanRequest): UlasanItem

    @PUT("api/ulasan/{id}")
    suspend fun ubahUlasan(@Path("id") id: Int, @Body body: UlasanEditRequest): UlasanItem

    @DELETE("api/ulasan/{id}")
    suspend fun hapusUlasan(@Path("id") id: Int): Response<Unit>

    // Admin Pemilik Endpoints
    @GET("api/admin/pemilik")
    suspend fun daftarPemilik(): List<Pemilik>

    @POST("api/admin/pemilik")
    suspend fun tambahPemilik(@Body body: PemilikRequest): Pemilik

    @PUT("api/admin/pemilik/{id}")
    suspend fun ubahPemilik(@Path("id") id: Int, @Body body: PemilikRequest): Pemilik

    @DELETE("api/admin/pemilik/{id}")
    suspend fun hapusPemilik(@Path("id") id: Int): Response<Unit>

    // Admin Motor Endpoints
    @GET("api/admin/motor")
    suspend fun daftarMotorAdmin(
        @Query("cari") cari: String? = null,
        @Query("status") status: String? = null,
        @Query("pemilik_id") pemilikId: Int? = null
    ): List<MotorAdminItem>

    @POST("api/admin/motor")
    suspend fun tambahMotorAdmin(@Body body: MotorRequest): MotorAdminItem

    @PUT("api/admin/motor/{id}")
    suspend fun ubahMotorAdmin(@Path("id") id: Int, @Body body: MotorRequest): MotorAdminItem

    @DELETE("api/admin/motor/{id}")
    suspend fun hapusMotorAdmin(@Path("id") id: Int): Response<Unit>

    // Admin Pengguna Endpoints
    @GET("api/admin/pengguna")
    suspend fun daftarPengguna(@Query("cari") cari: String? = null): List<User>

    @PATCH("api/admin/pengguna/{id}")
    suspend fun ubahStatusPengguna(@Path("id") id: Int, @Body body: UbahStatusPenggunaRequest): User

    @DELETE("api/admin/pengguna/{id}")
    suspend fun hapusPengguna(@Path("id") id: Int): Response<Unit>

    // Admin Pesanan Endpoint
    @GET("api/admin/pesanan")
    suspend fun daftarPesananAdmin(
        @Query("penyewa") penyewa: String? = null,
        @Query("motor") motor: String? = null,
        @Query("status") status: String? = null
    ): List<PesananItem>
}
