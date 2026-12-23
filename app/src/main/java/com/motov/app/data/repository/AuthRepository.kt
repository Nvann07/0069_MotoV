package com.motov.app.data.repository



import com.motov.app.data.local.TokenStore
import com.motov.app.data.model.LoginRequest
import com.motov.app.data.model.RefreshRequest
import com.motov.app.data.model.RegisterRequest
import com.motov.app.data.remote.ApiService

class AuthRepository(private val api: ApiService, private val store: TokenStore) {
    suspend fun role(): String? = store.get()?.role

    suspend fun login(email: String, password: String): String {
        val token = api.login(LoginRequest(email, password))
        store.save(token)
        return token.role
    }

    suspend fun register(data: RegisterRequest): String {
        api.register(data)
        return login(data.email, data.password)
    }

    suspend fun logout() {
        try {
            store.get()?.let { api.logout(RefreshRequest(it.refresh_token)) }
        } finally {
            store.clear()
        }
    }
}