package com.tarefex.app.data.repository

import com.tarefex.app.data.model.*

interface AdminRepository {
    suspend fun dashboard(): Result<AdminDashboard>
    suspend fun usuarios(): Result<List<UsuarioAdm>>
    suspend fun usuario(id: String): Result<UsuarioAdm>
    suspend fun criarUsuario(novo: NovoUsuario): Result<Unit>
    suspend fun cursos(): Result<List<CursoAdm>>
    suspend fun criarCurso(novo: NovoCurso): Result<Unit>
    suspend fun tarefas(): Result<List<TarefaAdm>>
    suspend fun notificacoes(): Result<List<NotificacaoAdm>>
    suspend fun relatorio(dias: Int): Result<Relatorio>
}
