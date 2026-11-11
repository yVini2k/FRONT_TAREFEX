package com.tarefex.app.data.remote

import com.tarefex.app.data.model.*
import com.tarefex.app.data.repository.*

class RemoteAuthRepository(private val api: TarefexApi, private val tokens: TokenStore) : AuthRepository {
    override suspend fun login(email: String, senha: String) = runCatching {
        api.login(LoginRequest(email, senha)).also { tokens.token = it.token; tokens.papel = it.usuario.papel }.usuario
    }
    override suspend fun cadastrar(nome: String, email: String, senha: String) = runCatching {
        api.register(RegisterRequest(nome, email, senha)).also { tokens.token = it.token }.usuario
    }
    override fun logout() { tokens.token = null; tokens.papel = null }
    override fun estaLogado() = tokens.token != null
    override fun ehAdmin() = tokens.papel == "admin"
}

class RemoteUsuarioRepository(private val api: TarefexApi) : UsuarioRepository {
    override suspend fun dashboard() = runCatching { api.dashboard() }
    override suspend fun perfil() = runCatching { api.perfil() }
    override suspend fun progresso() = runCatching { api.progresso() }
}

class RemoteTarefasRepository(private val api: TarefexApi) : TarefasRepository {
    override suspend fun listar() = runCatching { api.tarefas() }
    override suspend fun concluir(id: String) = runCatching { api.concluirTarefa(id) }
}

class RemoteCursosRepository(private val api: TarefexApi) : CursosRepository {
    override suspend fun listar() = runCatching { api.cursos() }
}

class RemoteRecompensasRepository(private val api: TarefexApi) : RecompensasRepository {
    override suspend fun listar() = runCatching { api.recompensas() }
    override suspend fun resgatar(id: String) = runCatching { api.resgatar(id) }
}
