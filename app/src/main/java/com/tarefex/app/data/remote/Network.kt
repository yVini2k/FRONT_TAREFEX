package com.tarefex.app.data.remote

import android.content.Context
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object AppConfig {
    /** true = dados falsos (sem API). Mude para false quando a API estiver pronta. */
    const val USAR_DADOS_FALSOS = true
    /** 10.0.2.2 = localhost da máquina quando rodando no emulador. */
    const val BASE_URL = "http://10.0.2.2:8000/api/"
}

class TokenStore(context: Context) {
    private val prefs = context.getSharedPreferences("tarefex", Context.MODE_PRIVATE)
    var token: String?
        get() = prefs.getString("token", null)
        set(v) { prefs.edit().putString("token", v).apply() }
    var papel: String?
        get() = prefs.getString("papel", null)
        set(v) { prefs.edit().putString("papel", v).apply() }
}

object Network {
    fun criarApi(tokens: TokenStore): TarefexApi {
        val client = OkHttpClient.Builder()
            .addInterceptor { chain ->
                val t = tokens.token
                val req = if (t != null)
                    chain.request().newBuilder().addHeader("Authorization", "Bearer $t").build()
                else chain.request()
                chain.proceed(req)
            }
            .addInterceptor(HttpLoggingInterceptor().apply { level = HttpLoggingInterceptor.Level.BODY })
            .build()
        return Retrofit.Builder()
            .baseUrl(AppConfig.BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(TarefexApi::class.java)
    }
}
