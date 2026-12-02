package com.tarefex.app.data.remote

import com.tarefex.app.data.model.*
import com.tarefex.app.data.repository.AdminRepository

class RemoteAdminRepository(
    private val api: TarefexApi,
    private val fallback: AdminRepository
) : AdminRepository {
    override suspend fun dashboard() = fallback.dashboard()

    override suspend fun usuarios() = request {
        val usuarios = api.usuarios()
        val aprendizes = api.aprendizes().associateBy { it.id }
        val gestores = api.gestores().associateBy { it.id }
        usuarios.map { it.paraUsuarioAdm(aprendizes[it.id], gestores[it.id]) }
    }

    override suspend fun usuario(id: String) = request {
        val conta = api.usuario(id.toLong())
        val aprendiz = runCatching { api.aprendizes().firstOrNull { it.id == conta.id } }.getOrNull()
        val gestor = runCatching { api.gestores().firstOrNull { it.id == conta.id } }.getOrNull()
        conta.paraUsuarioAdm(aprendiz, gestor)
    }

    override suspend fun atualizarUsuario(id: String, nome: String, email: String) = request {
        api.atualizarUsuario(id.toLong(), AtualizarUsuarioApiRequest(nome.trim(), email.trim()))
        Unit
    }

    override suspend fun criarUsuario(novo: NovoUsuario) = request {
        if (novo.tipo.equals("Administrador", true) || novo.tipo.equals("Gestor", true)) {
            api.criarGestor(
                CriarGestorApiRequest(
                    nome = novo.nome,
                    email = novo.email,
                    senha = novo.senha,
                    cargo = novo.cargo.ifBlank { "Gestor" },
                    departamento = novo.departamento.ifBlank { "Geral" },
                    nivelAcesso = novo.nivelAcesso.ifBlank { "GESTOR" }
                )
            )
        } else {
            api.criarAprendiz(CriarAprendizApiRequest(
                nome = novo.nome,
                email = novo.email,
                senha = novo.senha,
                cargoAtual = novo.cargo.ifBlank { novo.tipo }
            ))
        }
        Unit
    }

    override suspend fun cursos() = request { api.cursos().map(ApiCursoResponse::paraCursoAdm) }
    override suspend fun criarCurso(form: CursoAdmForm) = request { api.criarCurso(form).paraCursoAdm() }
    override suspend fun atualizarCurso(id: String, form: CursoAdmForm) = request {
        api.atualizarCurso(id.toLong(), form).paraCursoAdm()
    }
    override suspend fun excluirCurso(id: String) = request { api.excluirCurso(id.toLong()) }

    // A API ainda não publica rotas de tarefas, dashboard de gestão ou relatórios.
    override suspend fun tarefas() = fallback.tarefas()
    override suspend fun notificacoes() = fallback.notificacoes()
    override suspend fun relatorio(dias: Int) = fallback.relatorio(dias)
}
