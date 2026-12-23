package com.motov.app.data.local


import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.motov.app.data.model.TokenResponse
import kotlinx.coroutines.flow.first

private val Context.dataStore by preferencesDataStore("auth")

class TokenStore(private val context: Context) {
    private val access = stringPreferencesKey("access_token")
    private val refresh = stringPreferencesKey("refresh_token")
    private val role = stringPreferencesKey("role")

    suspend fun get(): TokenResponse? {
        val p = context.dataStore.data.first()
        return TokenResponse(p[access] ?: return null, p[refresh] ?: return null, p[role] ?: return null)
    }

    suspend fun save(token: TokenResponse) {
        context.dataStore.edit {
            it[access] = token.access_token
            it[refresh] = token.refresh_token
            it[role] = token.role
        }
    }

    suspend fun clear() {
        context.dataStore.edit { it.clear() }
    }
}