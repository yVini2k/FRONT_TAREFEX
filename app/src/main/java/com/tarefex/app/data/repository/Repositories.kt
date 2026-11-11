package com.tarefex.app.data.repository

import com.tarefex.app.data.model.*

interface AuthRepository {
    suspend fun login(email: String, senha: String): Result<Usuario>
    suspend fun cadastrar(nome: String, email: String, senha: String): Result<Usuario>
    fun logout()
    fun estaLogado(): Boolean
    fun ehAdmin(): Boolean
}
interface UsuarioRepository {
    suspend fun dashboard(): Result<DashboardData>
    suspend fun perfil(): Result<Usuario>
    suspend fun progresso(): Result<Progresso>
}
interface TarefasRepository {
    suspend fun listar(): Result<List<Tarefa>>
    suspend fun concluir(id: String): Result<Unit>
}
interface CursosRepository { suspend fun listar(): Result<List<Curso>> }
interface RecompensasRepository {
    suspend fun listar(): Result<List<Recompensa>>
    suspend fun resgatar(id: String): Result<Unit>
}
