package com.tarefex.app.data.fake

import android.content.Context
import com.google.gson.Gson
import com.tarefex.app.data.model.*
import com.tarefex.app.data.repository.OrdemServicoRepository
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class FakeOrdemServicoRepository(
    context: Context,
    private val contaAtual: () -> String?,
    private val ehGestor: () -> Boolean,
    private val contas: FakeAdminRepository
) : OrdemServicoRepository {
    private val preferences = context.getSharedPreferences("tarefex_ordens_demo", Context.MODE_PRIVATE)
    private val gson = Gson()
    private val ordens = carregarOrdens()
    private val movimentacoes = carregarMovimentacoes()

    private val listaDepartamentos = listOf(
        DepartamentoOpcao(1, "Administração"),
        DepartamentoOpcao(2, "Desenvolvimento"),
        DepartamentoOpcao(3, "Recursos Humanos"),
        DepartamentoOpcao(4, "Marketing"),
        DepartamentoOpcao(5, "Financeiro")
    )
    private val listaSkills = listOf(
        SkillOpcao(1, "Comunicação"),
        SkillOpcao(2, "Trabalho em Equipe"),
        SkillOpcao(3, "Organização")
    )

    private fun carregarOrdens(): MutableList<OrdemServico> {
        val json = preferences.getString(CHAVE_ORDENS, null) ?: return mutableListOf()
        return runCatching { gson.fromJson(json, Array<OrdemServico>::class.java)?.toMutableList() }
            .getOrNull() ?: mutableListOf()
    }

    private fun carregarMovimentacoes(): MutableList<MovimentacaoPontos> {
        val json = preferences.getString(CHAVE_MOVIMENTACOES, null) ?: return mutableListOf()
        return runCatching { gson.fromJson(json, Array<MovimentacaoPontos>::class.java)?.toMutableList() }
            .getOrNull() ?: mutableListOf()
    }

    private fun salvar() {
        preferences.edit()
            .putString(CHAVE_ORDENS, gson.toJson(ordens))
            .putString(CHAVE_MOVIMENTACOES, gson.toJson(movimentacoes))
            .apply()
    }

    override suspend fun listarMinhas(): Result<List<OrdemServico>> {
        delay(250)
        val id = contaAtual()?.toIntOrNull()
            ?: return Result.failure(IllegalStateException("Entre novamente para consultar suas OS."))
        return Result.success(ordens.filter { it.aprendizId == id }.sortedByDescending { it.id })
    }

    override suspend fun listarFilaGestor(): Result<List<OrdemServico>> {
        delay(250)
        if (!ehGestor()) return Result.failure(IllegalStateException("Você não tem permissão para acessar a fila."))
        return Result.success(ordens.sortedByDescending { it.id })
    }

    override suspend fun buscar(id: Int): Result<OrdemServico> {
        delay(150)
        val ordem = ordens.firstOrNull { it.id == id }
            ?: return Result.failure(NoSuchElementException("OS não encontrada."))
        val usuarioId = contaAtual()?.toIntOrNull()
        if (!ehGestor() && ordem.aprendizId != usuarioId) {
            return Result.failure(SecurityException("Você não tem permissão para acessar esta OS."))
        }
        return Result.success(ordem)
    }

    override suspend fun departamentos(): Result<List<DepartamentoOpcao>> {
        delay(100)
        return Result.success(listaDepartamentos)
    }

    override suspend fun skills(): Result<List<SkillOpcao>> {
        delay(100)
        return Result.success(listaSkills)
    }

    override suspend fun criar(nova: NovaOrdemServico): Result<OrdemServico> {
        delay(350)
        if (ehGestor()) return Result.failure(SecurityException("Somente aprendizes podem cadastrar OS."))
        val aprendizId = contaAtual()?.toIntOrNull()
            ?: return Result.failure(IllegalStateException("Entre novamente para cadastrar uma OS."))
        val departamento = listaDepartamentos.firstOrNull { it.id == nova.departamentoId }
            ?: return Result.failure(IllegalArgumentException("Selecione um departamento válido."))
        val skill = listaSkills.firstOrNull { it.id == nova.skillId }
            ?: return Result.failure(IllegalArgumentException("Selecione uma skill válida."))
        val nome = contas.usuario(aprendizId.toString()).getOrNull()?.nome
        val ordem = OrdemServico(
            id = (ordens.maxOfOrNull { it.id } ?: 0) + 1,
            aprendizId = aprendizId,
            departamentoId = nova.departamentoId,
            skillId = nova.skillId,
            titulo = nova.titulo,
            dataAtividade = nova.dataAtividade,
            horaInicio = nova.horaInicio,
            horaFim = nova.horaFim,
            descricao = nova.descricao,
            status = "PENDENTE",
            aprendizNome = nome,
            departamentoNome = departamento.nome,
            skillNome = skill.nome
        )
        ordens.add(ordem)
        salvar()
        return Result.success(ordem)
    }

    override suspend fun assumir(id: Int): Result<OrdemServico> {
        delay(300)
        if (!ehGestor()) return Result.failure(SecurityException("Você não tem permissão para assumir esta OS."))
        val indice = ordens.indexOfFirst { it.id == id }
        if (indice == -1) return Result.failure(NoSuchElementException("OS não encontrada."))
        val ordem = ordens[indice]
        if (ordem.status != "PENDENTE" || ordem.gestorId != null) {
            return Result.failure(IllegalStateException("Esta OS já foi assumida ou decidida. Atualize a lista."))
        }
        val gestorId = contaAtual()?.toIntOrNull()
            ?: return Result.failure(IllegalStateException("Entre novamente para assumir a análise."))
        val nomeGestor = contas.usuario(gestorId.toString()).getOrNull()?.nome ?: "Gestor"
        val atualizada = ordem.copy(status = "EM_ANALISE", gestorId = gestorId, gestorNome = nomeGestor)
        ordens[indice] = atualizada
        salvar()
        return Result.success(atualizada)
    }

    override suspend fun decidir(id: Int, decisao: DecisaoOrdemServicoRequest): Result<OrdemServico> {
        delay(300)
        if (!ehGestor()) return Result.failure(SecurityException("Você não tem permissão para decidir esta OS."))
        val indice = ordens.indexOfFirst { it.id == id }
        if (indice == -1) return Result.failure(NoSuchElementException("OS não encontrada."))
        val ordem = ordens[indice]
        val gestorId = contaAtual()?.toIntOrNull()
        if (ordem.status != "EM_ANALISE") {
            return Result.failure(IllegalStateException("Esta OS não está mais em análise. Atualize a lista."))
        }
        if (gestorId == null || ordem.gestorId != gestorId) {
            return Result.failure(SecurityException("Somente o gestor responsável pode decidir esta OS."))
        }
        val atualizada = when (decisao.decisao) {
            "APROVADA" -> {
                val xp = decisao.xpRecompensa ?: return Result.failure(IllegalArgumentException("Informe o XP."))
                val pontos = decisao.pontosRecompensa ?: return Result.failure(IllegalArgumentException("Informe os pontos."))
                if (xp < 0 || pontos < 0) return Result.failure(IllegalArgumentException("XP e pontos não podem ser negativos."))
                // O repositório falso de usuários não mantém saldo editável; a OS
                // registra a concessão e a movimentação para a demonstração.
                if (pontos > 0) {
                    movimentacoes.add(
                        MovimentacaoPontos(
                            id = (movimentacoes.maxOfOrNull { it.id } ?: 0) + 1,
                            aprendizId = ordem.aprendizId,
                            ordemServicoId = ordem.id,
                            tipo = "CREDITO",
                            quantidade = pontos,
                            descricao = "Crédito pela aprovação da OS ${ordem.id}",
                            dataMovimentacao = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.ROOT).format(Date())
                        )
                    )
                }
                ordem.copy(status = "APROVADA", xpRecompensa = xp, pontosRecompensa = pontos, comentarioGestor = decisao.comentarioGestor)
            }
            "REJEITADA" -> {
                val motivo = decisao.comentarioGestor?.trim().orEmpty()
                if (motivo.isBlank()) return Result.failure(IllegalArgumentException("Informe o motivo da rejeição."))
                if ((decisao.xpRecompensa ?: 0) != 0 || (decisao.pontosRecompensa ?: 0) != 0) {
                    return Result.failure(IllegalArgumentException("Uma OS rejeitada não pode conceder XP ou pontos."))
                }
                ordem.copy(status = "REJEITADA", xpRecompensa = 0, pontosRecompensa = 0, comentarioGestor = motivo)
            }
            else -> return Result.failure(IllegalArgumentException("Decisão inválida."))
        }
        ordens[indice] = atualizada
        salvar()
        return Result.success(atualizada)
    }

    suspend fun listarMovimentacoes(): Result<List<MovimentacaoPontos>> {
        val usuarioId = contaAtual()?.toIntOrNull()
            ?: return Result.failure(IllegalStateException("Entre novamente para consultar sua carteira."))
        return Result.success(movimentacoes.filter { it.aprendizId == usuarioId }.sortedByDescending { it.id })
    }

    private companion object {
        const val CHAVE_ORDENS = "ordens"
        const val CHAVE_MOVIMENTACOES = "movimentacoes"
    }
}
