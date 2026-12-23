package com.motov.app


import android.app.Application
import com.motov.app.data.local.TokenStore
import com.motov.app.data.remote.ApiClient

class MotovApp : Application() {
    val tokenStore by lazy { TokenStore(this) }
    val api by lazy { ApiClient(tokenStore).api }
}