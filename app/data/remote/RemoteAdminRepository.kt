package com.tarefex.app.data.remote

import com.tarefex.app.data.model.*
import com.tarefex.app.data.repository.AdminRepository

class RemoteAdminRepository(private val api: TarefexApi) : AdminRepository {
    override suspend fun dashboard() = runCatching { api.admDashboard() }
    override suspend fun usuarios() = runCatching { api.admUsuarios() }
    override suspend fun usuario(id: String) = runCatching { api.admUsuario(id) }
    override suspend fun criarUsuario(novo: NovoUsuario) = runCatching { api.admCriarUsuario(novo) }
    override suspend fun cursos() = runCatching { api.admCursos() }
    override suspend fun criarCurso(novo: NovoCurso) = runCatching { api.admCriarCurso(novo) }
    override suspend fun tarefas() = runCatching { api.admTarefas() }
    override suspend fun notificacoes() = runCatching { api.admNotificacoes() }
    override suspend fun relatorio(dias: Int) = runCatching { api.admRelatorio(dias) }
}
