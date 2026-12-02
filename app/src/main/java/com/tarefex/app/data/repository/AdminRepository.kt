package com.tarefex.app.data.repository

import com.tarefex.app.data.model.*

interface AdminRepository {
    suspend fun dashboard(): Result<AdminDashboard>
    suspend fun usuarios(): Result<List<UsuarioAdm>>
    suspend fun usuario(id: String): Result<UsuarioAdm>
    suspend fun atualizarUsuario(id: String, nome: String, email: String): Result<Unit>
    suspend fun criarUsuario(novo: NovoUsuario): Result<Unit>
    suspend fun cursos(): Result<List<CursoAdm>>
    suspend fun criarCurso(form: CursoAdmForm): Result<CursoAdm>
    suspend fun atualizarCurso(id: String, form: CursoAdmForm): Result<CursoAdm>
    suspend fun excluirCurso(id: String): Result<Unit>
    suspend fun tarefas(): Result<List<TarefaAdm>>
    suspend fun notificacoes(): Result<List<NotificacaoAdm>>
    suspend fun relatorio(dias: Int): Result<Relatorio>
}
