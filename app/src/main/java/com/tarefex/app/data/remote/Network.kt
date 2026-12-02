package com.tarefex.app.data.remote

import okhttp3.Credentials
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object AppConfig {
    /** Os módulos sem rota publicada continuam usando seus repositórios locais. */
    const val USAR_DADOS_FALSOS = false
    const val BASE_URL = "https://tarefex-api.onrender.com/"
}

class BasicAuthStore {
    @Volatile private var email: String? = null
    @Volatile private var senha: String? = null
    @Volatile var papel: String? = null
        private set
    @Volatile var usuarioId: String? = null
        private set

    fun salvarCredenciais(email: String, senha: String, papel: String, usuarioId: String) {
        this.email = email
        this.senha = senha
        this.papel = papel
        this.usuarioId = usuarioId
    }

    fun credenciais(): Pair<String, String>? {
        val emailAtual = email ?: return null
        val senhaAtual = senha ?: return null
        return emailAtual to senhaAtual
    }

    fun limpar() {
        email = null
        senha = null
        papel = null
        usuarioId = null
    }
}

object Network {
    fun criarApi(tokens: BasicAuthStore): TarefexApi {
        val client = OkHttpClient.Builder()
            .addInterceptor { chain ->
                val credenciais = tokens.credenciais()
                val req = if (credenciais != null) {
                    chain.request().newBuilder()
                        .header("Authorization", Credentials.basic(credenciais.first, credenciais.second))
                        .build()
                } else chain.request()
                chain.proceed(req)
            }
            // BODY pode registrar dados pessoais e respostas do app; BASIC mostra apenas o status.
            .addInterceptor(HttpLoggingInterceptor().apply { level = HttpLoggingInterceptor.Level.BASIC })
            .build()
        return Retrofit.Builder()
            .baseUrl(AppConfig.BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(TarefexApi::class.java)
    }
}
