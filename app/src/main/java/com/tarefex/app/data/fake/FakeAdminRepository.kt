package com.tarefex.app.data.fake

import com.tarefex.app.data.model.*
import com.tarefex.app.data.repository.AdminRepository
import kotlinx.coroutines.delay

class FakeAdminRepository : AdminRepository {

    private val listaCursos = mutableListOf(
        CursoAdm("1", "Excel do Básico ao Avançado", "Ferramentas", 88, "Aprenda Excel do básico ao avançado.", true, thumbnail = null, categoria = "Ferramentas"),
        CursoAdm("2", "Comunicação e Oratória", "Soft skills", 38, "Desenvolva a comunicação profissional.", true, thumbnail = null, categoria = "Soft skills"),
        CursoAdm("3", "Gestão do Tempo", "Produtividade", 0, "Organização e produtividade.", false, 4990, categoria = "Produtividade"),
        CursoAdm("4", "TESTE - Fundamentos de Banco de Dados", "Banco de Dados", 0, "Curso pago utilizado para validar o sistema de compras.", false, 4990, categoria = "Banco de Dados")
    )

    private val usuarios = mutableListOf(
        u("1", "Ana Clara Souza", "ana.souza@empresa.com", "Estagiário", "Desenvolvimento", 5, 1250, 450, 68),
        u("2", "Bruno Lima", "bruno.lima@empresa.com", "Aprendiz", "Administrativo", 4, 980, 320, 55),
        u("3", "Carla Mendes", "carla.mendes@empresa.com", "Estagiário", "Marketing", 6, 1640, 510, 81),
        u("4", "Daniel Fonseca", "daniel.fonseca@empresa.com", "Aprendiz", "Financeiro", 3, 720, 240, 42),
        u("5", "Eduardo Alves", "eduardo.alves@empresa.com", "Estagiário", "Análise", 4, 1010, 330, 60),
        u("6", "Felipe Rocha", "felipe.rocha@empresa.com", "Aprendiz", "Logística", 2, 540, 180, 35)
    )

    private fun u(id: String, nome: String, email: String, tipo: String, area: String,
                  nivel: Int, xp: Int, pontos: Int, prog: Int) = UsuarioAdm(
        id, nome, email, tipo, area, "Ativo", nivel, xp, pontos, prog,
        "3 de 5", "15 de 20", 94, 7,
        listOf("Curso concluído: Comunicação e Oratória", "Concluiu a tarefa: Enviar relatório diário")
    )

    override suspend fun dashboard(): Result<AdminDashboard> {
        delay(400)
        return Result.success(AdminDashboard(
            "ESPRO", 120, 7, 12, 92,
            listOf(
                Pendencia("Aprovar novo cadastro", "Perfil aguardando liberação", "Hoje"),
                Pendencia("Revisar tarefa e relatórios", "Envios aguardando revisão", "5"),
                Pendencia("Validar recompensas", "Solicitações de resgate", "3")
            ),
            listOf(
                AtividadeAdm("Beatriz concluiu Excel", "Curso concluído", "16:42"),
                AtividadeAdm("Pedro enviou relatório", "Nova tarefa", "08:15")
            ),
            listOf(62, 58, 70, 66, 74, 71, 80, 78, 85, 83, 90, 92),
            144, StatusContagem(128, 9, 7)
        ))
    }
    override suspend fun usuarios(): Result<List<UsuarioAdm>> { delay(300); return Result.success(usuarios.toList()) }
    override suspend fun usuario(id: String): Result<UsuarioAdm> {
        delay(300)
        return usuarios.firstOrNull { it.id == id }?.let { Result.success(it) }
            ?: Result.failure(Exception("Usuário não encontrado"))
    }
    override suspend fun atualizarUsuario(id: String, nome: String, email: String): Result<Unit> {
        val indice = usuarios.indexOfFirst { it.id == id }
        if (indice < 0) return Result.failure(NoSuchElementException("Usuário não encontrado."))
        usuarios[indice] = usuarios[indice].copy(nome = nome.trim(), email = email.trim())
        return Result.success(Unit)
    }
    override suspend fun criarUsuario(novo: NovoUsuario): Result<Unit> {
        delay(600)
        usuarios.add(u((usuarios.size + 1).toString(), novo.nome, novo.email, novo.tipo, "Geral", 1, 0, 0, 0))
        return Result.success(Unit)
    }
    override suspend fun cursos(): Result<List<CursoAdm>> {
        delay(300)
        return Result.success(listaCursos.toList())
    }
    override suspend fun criarCurso(form: CursoAdmForm): Result<CursoAdm> {
        delay(250)
        val novo = cursoDemo((listaCursos.maxOfOrNull { it.id.toIntOrNull() ?: 0 } ?: 0) + 1, form)
        listaCursos.add(novo)
        return Result.success(novo)
    }
    override suspend fun atualizarCurso(id: String, form: CursoAdmForm): Result<CursoAdm> {
        delay(250)
        val indice = listaCursos.indexOfFirst { it.id == id }
        if (indice < 0) return Result.failure(NoSuchElementException("Curso não encontrado."))
        val atualizado = cursoDemo(id.toIntOrNull() ?: 0, form, listaCursos[indice].progresso)
        listaCursos[indice] = atualizado
        return Result.success(atualizado)
    }
    override suspend fun excluirCurso(id: String): Result<Unit> {
        delay(200)
        val removido = listaCursos.removeAll { it.id == id }
        return if (removido) Result.success(Unit) else Result.failure(NoSuchElementException("Curso não encontrado."))
    }

    private fun cursoDemo(id: Int, form: CursoAdmForm, progresso: Int = 0) = CursoAdm(
        id.toString(), form.titulo, form.categoria, progresso,
        form.descricao, form.gratuito, form.precoCentavos, form.moeda, form.url, form.ativo,
        form.thumbnail, form.tipo, form.xpRecompensa, form.categoria, form.status
    )
    override suspend fun tarefas(): Result<List<TarefaAdm>> {
        delay(300)
        return Result.success(listOf(
            TarefaAdm("1", "Preencher relatório semanal", "Administrativo", 10, "Hoje · 17:00", false),
            TarefaAdm("2", "Reunir com a equipe", "Gestão", 15, "Amanhã", false),
            TarefaAdm("3", "Estudar módulo de Comunicação", "Treinamento", 20, "Sex · 12:00", false),
            TarefaAdm("4", "Atualizar indicadores", "Dados", 15, "Seg", false),
            TarefaAdm("5", "Responder e-mails", "Administrativo", 5, "Ontem", true),
            TarefaAdm("6", "Organizar documentos", "Administrativo", 10, "Ontem", true)
        ))
    }
    override suspend fun notificacoes(): Result<List<NotificacaoAdm>> {
        delay(300)
        return Result.success(listOf(
            NotificacaoAdm("1", "Novo usuário cadastrado", "Carla Mendes aguarda liberação", "há 5 min", "usuario"),
            NotificacaoAdm("2", "Tarefa em atraso", "Relatório semanal está atrasado", "há 1 h", "sistema"),
            NotificacaoAdm("3", "Curso concluído", "Beatriz concluiu Excel", "há 2 h", "usuario"),
            NotificacaoAdm("4", "Resgate de recompensa", "Pedro solicitou Dia de folga", "há 3 h", "usuario"),
            NotificacaoAdm("5", "Backup concluído", "Backup diário realizado com sucesso", "ontem", "sistema"),
            NotificacaoAdm("6", "Meta da equipe atingida", "A equipe alcançou 90% de frequência", "ontem", "sistema")
        ))
    }
    override suspend fun relatorio(dias: Int): Result<Relatorio> {
        delay(400)
        val f = when (dias) { 7 -> 1; 30 -> 4; else -> 12 }
        return Result.success(Relatorio(
            248, 1482 * f / 4 + 100, 326 * f / 4 + 20, 12580 * f / 4,
            listOf(10, 14, 12, 18, 16, 22, 25).map { it * f / 2 + 5 },
            listOf(RankItem("Ana Clara Souza", 1250), RankItem("Bruno Lima", 1180), RankItem("Carla Mendes", 1040))
        ))
    }
}
