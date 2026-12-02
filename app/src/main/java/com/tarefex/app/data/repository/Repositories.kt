package com.tarefex.app.data.repository

import com.tarefex.app.data.model.*

interface AuthRepository {
    suspend fun login(email: String, senha: String): Result<Usuario>
    suspend fun cadastrar(nome: String, email: String, senha: String): Result<Usuario>
    fun logout()
    fun estaLogado(): Boolean
    fun ehAdmin(): Boolean
    fun usuarioId(): String?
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
interface CursosRepository {
    suspend fun listar(): Result<List<Curso>>
    suspend fun buscar(id: String): Result<Curso>
    suspend fun iniciarCheckout(id: String, precoCentavos: Int?, moeda: String): Result<CheckoutCursoLocal>
    suspend fun consultarCompra(id: String): Result<CompraCurso>
}
interface RecompensasRepository {
    suspend fun listar(): Result<List<Recompensa>>
    suspend fun resgatar(id: String): Result<Unit>
}
interface RecuperacaoSenhaRepository {
    suspend fun solicitar(nome: String, email: String, perfil: String): Result<Unit>
    suspend fun listarPendentes(): Result<List<com.tarefex.app.data.remote.ApiSolicitacaoRecuperacaoSenhaResponse>>
    suspend fun marcarAtendida(id: Long, novaSenha: String): Result<Unit>
}
